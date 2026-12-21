package dev.aisentinel.autoconfigure.distributed.training;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
import dev.aisentinel.distributed.training.TrainingCandidateRecord;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Development-oriented transport: one JSON line per candidate at INFO (bounded payload).
 * Identity hashes are masked in the log line (same truncation style as telemetry); the underlying record is unchanged.
 */
@Slf4j
public final class LoggingTrainingCandidateTransport implements TrainingCandidateTransport {

    private final JsonWriter jsonWriter;

    public LoggingTrainingCandidateTransport() {
        this(SentinelJsonMappers.defaults());
    }

    public static LoggingTrainingCandidateTransport withJsonMapper(JsonMapper jsonMapper) {
        return new LoggingTrainingCandidateTransport(jsonMapper);
    }

    private LoggingTrainingCandidateTransport(JsonMapper jsonMapper) {
        JsonMapper mapper = jsonMapper != null ? jsonMapper : SentinelJsonMappers.defaults();
        this.jsonWriter = mapper::writeValueAsString;
    }

    /**
     * Published 0.5.0 constructor retained for binary compatibility.
     *
     * @deprecated Use {@link #withJsonMapper(JsonMapper)}.
     */
    @Deprecated
    public LoggingTrainingCandidateTransport(ObjectMapper objectMapper) {
        if (objectMapper == null) {
            JsonMapper mapper = SentinelJsonMappers.defaults();
            this.jsonWriter = mapper::writeValueAsString;
        } else {
            this.jsonWriter = objectMapper::writeValueAsString;
        }
    }

    @Override
    public void send(TrainingCandidateRecord record) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>(TrainingCandidateJson.toMap(record));
        Object hash = payload.get("identityHash");
        if (hash instanceof String s) {
            payload.put("identityHash", maskHash(s));
        }
        log.info("aisentinel.training.candidate {}", jsonWriter.write(payload));
    }

    private static String maskHash(String h) {
        if (h == null || h.length() < 8) {
            return "***";
        }
        return h.substring(0, 4) + "***" + h.substring(h.length() - 4);
    }

    @FunctionalInterface
    private interface JsonWriter {
        String write(Object value) throws Exception;
    }
}
