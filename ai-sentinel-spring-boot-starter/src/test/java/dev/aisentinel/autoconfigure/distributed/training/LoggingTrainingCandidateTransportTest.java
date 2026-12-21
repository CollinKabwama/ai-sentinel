package dev.aisentinel.autoconfigure.distributed.training;

import tools.jackson.databind.json.JsonMapper;
import dev.aisentinel.distributed.training.TrainingCandidateRecord;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class LoggingTrainingCandidateTransportTest {

    @Test
    void sendSerializesWithoutThrowing() {
        String z = "0".repeat(64);
        TrainingCandidateRecord record = new TrainingCandidateRecord(
            TrainingCandidateRecord.CURRENT_SCHEMA_VERSION,
            "evt-1",
            "tenant",
            "node",
            "identityhash12",
            z,
            z,
            1L,
            new double[5],
            new double[7],
            0.1,
            null,
            0.2,
            null,
            null,
            "MONITOR",
            "ENFORCE",
            true,
            false);
        LoggingTrainingCandidateTransport transport = LoggingTrainingCandidateTransport.withJsonMapper(JsonMapper.builder().build());

        assertThatCode(() -> transport.send(record)).doesNotThrowAnyException();
    }
}
