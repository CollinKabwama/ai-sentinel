package dev.aisentinel.autoconfigure.distributed.training;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
import dev.aisentinel.distributed.training.TrainingCandidateRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Publishes JSON candidates to Kafka. Intended for optional {@code spring-kafka} on the classpath.
 * The completion wait is bounded; synchronous producer submission uses the host producer’s max.block.ms.
 */
public final class KafkaTrainingCandidateTransport implements TrainingCandidateTransport {

    /** Upper bound for the future wait after producer submission (telemetry path). */
    public static final long MAX_SEND_TIMEOUT_MILLIS = 10_000L;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;
    private final JsonWriter jsonWriter;
    private final long sendTimeoutMillis;

    public static KafkaTrainingCandidateTransport withJsonMapper(KafkaTemplate<String, String> kafkaTemplate,
                                                                String topic, JsonMapper jsonMapper, long sendTimeoutMillis) {
        return new KafkaTrainingCandidateTransport(kafkaTemplate, topic, jsonMapper, sendTimeoutMillis);
    }

    private KafkaTrainingCandidateTransport(KafkaTemplate<String, String> kafkaTemplate,
                                           String topic,
                                           JsonMapper jsonMapper,
                                           long sendTimeoutMillis) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic != null && !topic.isBlank() ? topic : "aisentinel.training.candidates";
        JsonMapper mapper = jsonMapper != null ? jsonMapper : SentinelJsonMappers.defaults();
        this.jsonWriter = mapper::writeValueAsString;
        this.sendTimeoutMillis = clampSendTimeoutMillis(sendTimeoutMillis);
    }

    /**
     * Published 0.5.0 constructor retained for binary compatibility.
     *
     * @deprecated Use {@link #withJsonMapper(KafkaTemplate, String, JsonMapper, long)}.
     */
    @Deprecated
    public KafkaTrainingCandidateTransport(KafkaTemplate<String, String> kafkaTemplate,
                                           String topic,
                                           ObjectMapper objectMapper,
                                           long sendTimeoutMillis) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic != null && !topic.isBlank() ? topic : "aisentinel.training.candidates";
        if (objectMapper == null) {
            JsonMapper mapper = SentinelJsonMappers.defaults();
            this.jsonWriter = mapper::writeValueAsString;
        } else {
            this.jsonWriter = objectMapper::writeValueAsString;
        }
        this.sendTimeoutMillis = clampSendTimeoutMillis(sendTimeoutMillis);
    }

    /**
     * Clamps configured timeout to {@code [1, MAX_SEND_TIMEOUT_MILLIS]}.
     */
    public static long clampSendTimeoutMillis(long configuredMillis) {
        long c = Math.max(1L, configuredMillis);
        return Math.min(c, MAX_SEND_TIMEOUT_MILLIS);
    }

    @Override
    public void send(TrainingCandidateRecord record) throws Exception {
        String json = jsonWriter.write(TrainingCandidateJson.toMap(record));
        String key = record.identityHash() != null && !record.identityHash().isBlank()
            ? record.identityHash()
            : record.tenantId();
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, json);
        future.get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
    }

    @FunctionalInterface
    private interface JsonWriter {
        String write(Object value) throws Exception;
    }
}
