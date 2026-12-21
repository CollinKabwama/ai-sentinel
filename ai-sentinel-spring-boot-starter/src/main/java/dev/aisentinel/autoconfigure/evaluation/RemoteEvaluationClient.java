package dev.aisentinel.autoconfigure.evaluation;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
import dev.aisentinel.core.contract.EvaluationContractException;
import dev.aisentinel.core.contract.EvaluationFailureResponses;
import dev.aisentinel.core.contract.EvaluationRequest;
import dev.aisentinel.core.contract.EvaluationResponse;
import dev.aisentinel.core.contract.EvaluationResponseValidator;
import dev.aisentinel.core.metrics.FailOpenReason;
import dev.aisentinel.core.metrics.RemoteEvaluationOutcome;
import dev.aisentinel.core.metrics.SentinelMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Objects;

/**
 * Authenticated HTTP client for remote evaluation.
 * <p>
 * No automatic retries (evaluation may mutate server baseline/quarantine state).
 * Transport failures yield {@link EvaluationFailureResponses#remoteFailure(String)} — not fabricated risk.
 * Response JSON ignores unknown additive properties via an isolated reader so a caller-supplied
 * mapper with fail-on-unknown-properties enabled does not break forward-compatible responses.
 * The caller mapper itself is never mutated.
 * <p>
 * The Jackson 2 {@link ObjectMapper} constructor remains for published 0.5.0 binary compatibility.
 * New callers should use the Jackson 3 factory.
 */
public final class RemoteEvaluationClient {

    private static final Logger log = LoggerFactory.getLogger(RemoteEvaluationClient.class);

    private final RestClient restClient;
    private final RequestSerializer requestSerializer;
    private final ResponseDeserializer responseDeserializer;
    private final SentinelMetrics metrics;
    private final String apiKey;
    private final String evaluationPath;

    /**
     * Jackson 3 client using the isolated AI-Sentinel evaluation contract mapper.
     */
    public RemoteEvaluationClient(String baseUrl,
                                  String evaluationPath,
                                  String apiKey,
                                  Duration connectTimeout,
                                  Duration readTimeout,
                                  SentinelMetrics metrics) {
        this(baseUrl, evaluationPath, apiKey, connectTimeout, readTimeout,
            SentinelJsonMappers.evaluationContractMapper(), metrics);
    }

    /**
     * Preferred Jackson 3 factory. The supplied mapper is rebuilt for contract isolation
     * and is never mutated.
     */
    public static RemoteEvaluationClient withJsonMapper(String baseUrl, String evaluationPath, String apiKey,
                                                      Duration connectTimeout, Duration readTimeout,
                                                      JsonMapper jsonMapper, SentinelMetrics metrics) {
        return new RemoteEvaluationClient(baseUrl, evaluationPath, apiKey, connectTimeout, readTimeout, jsonMapper, metrics);
    }

    private RemoteEvaluationClient(String baseUrl,
                                  String evaluationPath,
                                  String apiKey,
                                  Duration connectTimeout,
                                  Duration readTimeout,
                                  JsonMapper jsonMapper,
                                  SentinelMetrics metrics) {
        this(baseUrl, evaluationPath, apiKey, connectTimeout, readTimeout, metrics,
            jackson3Serializer(jsonMapper), jackson3Deserializer(jsonMapper));
    }

    /**
     * Published 0.5.0 constructor retained for binary compatibility.
     *
     * @deprecated Use {@link #withJsonMapper(String, String, String, Duration, Duration, JsonMapper, SentinelMetrics)}.
     */
    @Deprecated
    public RemoteEvaluationClient(String baseUrl,
                                  String evaluationPath,
                                  String apiKey,
                                  Duration connectTimeout,
                                  Duration readTimeout,
                                  ObjectMapper objectMapper,
                                  SentinelMetrics metrics) {
        this(baseUrl, evaluationPath, apiKey, connectTimeout, readTimeout, metrics,
            jackson2Serializer(objectMapper), jackson2Deserializer(objectMapper));
    }

    private RemoteEvaluationClient(String baseUrl,
                                   String evaluationPath,
                                   String apiKey,
                                   Duration connectTimeout,
                                   Duration readTimeout,
                                   SentinelMetrics metrics,
                                   RequestSerializer requestSerializer,
                                   ResponseDeserializer responseDeserializer) {
        Objects.requireNonNull(baseUrl, "baseUrl");
        Objects.requireNonNull(apiKey, "apiKey");
        this.apiKey = apiKey;
        this.evaluationPath = normalizePath(evaluationPath);
        this.requestSerializer = requestSerializer;
        this.responseDeserializer = responseDeserializer;
        this.metrics = metrics != null ? metrics : SentinelMetrics.NOOP;

        Duration connect = connectTimeout != null ? connectTimeout : Duration.ofMillis(500);
        Duration read = readTimeout != null ? readTimeout : Duration.ofSeconds(2);
        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(connect)
            .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(read);

        String root = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.restClient = RestClient.builder()
            .baseUrl(root)
            .requestFactory(requestFactory)
            .build();
    }

    /**
     * POST EvaluationRequest once (no retry). On any transport/contract failure returns remote-failure response.
     */
    public EvaluationResponse evaluate(EvaluationRequest request) {
        Objects.requireNonNull(request, "request");
        metrics.recordRemoteEvaluationAttempt();
        long start = System.nanoTime();
        RemoteEvaluationOutcome outcome = RemoteEvaluationOutcome.UNEXPECTED;
        try {
            byte[] body = requestSerializer.write(request);
            String raw = restClient.post()
                .uri(evaluationPath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(RemoteEvaluationConstants.API_KEY_HEADER, apiKey)
                .body(body)
                .retrieve()
                .body(String.class);

            if (raw == null || raw.isBlank()) {
                outcome = RemoteEvaluationOutcome.MALFORMED_RESPONSE;
                return fail(request.correlationId(), outcome);
            }
            EvaluationResponse response;
            try {
                response = responseDeserializer.read(raw);
            } catch (Exception parseEx) {
                outcome = RemoteEvaluationOutcome.MALFORMED_RESPONSE;
                return fail(request.correlationId(), outcome);
            }
            try {
                EvaluationResponseValidator.validate(response, request.correlationId());
            } catch (EvaluationContractException vex) {
                String msg = vex.getMessage() != null ? vex.getMessage() : "";
                if (msg.contains("contractVersion")) {
                    outcome = RemoteEvaluationOutcome.VERSION_MISMATCH;
                } else if (msg.contains("correlationId")) {
                    outcome = RemoteEvaluationOutcome.CORRELATION_MISMATCH;
                } else {
                    outcome = RemoteEvaluationOutcome.MALFORMED_RESPONSE;
                }
                return fail(request.correlationId(), outcome);
            }
            outcome = RemoteEvaluationOutcome.SUCCESS;
            metrics.recordEvaluationStatuses(
                response.evaluationStatuses().stream()
                    .map(name -> {
                        try {
                            return dev.aisentinel.core.decision.EvaluationStatus.valueOf(name);
                        } catch (IllegalArgumentException ignored) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .toList());
            return response;
        } catch (RestClientResponseException httpEx) {
            int status = httpEx.getStatusCode().value();
            if (status == 401 || status == 403) {
                outcome = RemoteEvaluationOutcome.AUTH_REJECTED;
            } else {
                outcome = RemoteEvaluationOutcome.HTTP_ERROR;
            }
            return fail(request.correlationId(), outcome);
        } catch (RestClientException restEx) {
            String name = restEx.getClass().getSimpleName().toLowerCase();
            String msg = restEx.getMessage() != null ? restEx.getMessage().toLowerCase() : "";
            if (name.contains("timeout") || msg.contains("timed out") || msg.contains("timeout")) {
                outcome = RemoteEvaluationOutcome.TIMEOUT;
            } else {
                outcome = RemoteEvaluationOutcome.CONNECTION_FAILURE;
            }
            return fail(request.correlationId(), outcome);
        } catch (Exception ex) {
            String name = ex.getClass().getSimpleName().toLowerCase();
            if (name.contains("json") || name.contains("jackson")) {
                outcome = RemoteEvaluationOutcome.SERIALIZATION_FAILURE;
            } else {
                outcome = RemoteEvaluationOutcome.UNEXPECTED;
            }
            return fail(request.correlationId(), outcome);
        } finally {
            metrics.recordRemoteEvaluationLatencyNanos(System.nanoTime() - start);
            metrics.recordRemoteEvaluationOutcome(outcome.name());
        }
    }

    private EvaluationResponse fail(String correlationId, RemoteEvaluationOutcome outcome) {
        log.warn("Remote evaluation failed outcome={} correlationId={}", outcome, correlationId);
        metrics.recordFailOpen(FailOpenReason.REMOTE_EVALUATION_FAILURE);
        return EvaluationFailureResponses.remoteFailure(correlationId);
    }

    private static String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/ai-sentinel/v1/evaluation";
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    private static RequestSerializer jackson3Serializer(JsonMapper jsonMapper) {
        JsonMapper mapper = SentinelJsonMappers.evaluationContractMapper(jsonMapper);
        return mapper::writeValueAsBytes;
    }

    private static ResponseDeserializer jackson3Deserializer(JsonMapper jsonMapper) {
        tools.jackson.databind.ObjectReader reader = SentinelJsonMappers.evaluationContractMapper(jsonMapper)
            .readerFor(EvaluationResponse.class);
        return reader::readValue;
    }

    private static RequestSerializer jackson2Serializer(ObjectMapper objectMapper) {
        ObjectMapper mapper = Objects.requireNonNull(objectMapper, "objectMapper");
        return mapper::writeValueAsBytes;
    }

    private static ResponseDeserializer jackson2Deserializer(ObjectMapper objectMapper) {
        ObjectMapper mapper = Objects.requireNonNull(objectMapper, "objectMapper");
        ObjectMapper responseMapper = mapper.copy();
        responseMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        responseMapper.configure(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS, true);
        ObjectReader reader = responseMapper.readerFor(EvaluationResponse.class);
        return reader::readValue;
    }

    @FunctionalInterface
    private interface RequestSerializer {
        byte[] write(EvaluationRequest request) throws Exception;
    }

    @FunctionalInterface
    private interface ResponseDeserializer {
        EvaluationResponse read(String raw) throws Exception;
    }
}
