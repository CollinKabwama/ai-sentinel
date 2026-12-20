package dev.aisentinel.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aisentinel.autoconfigure.config.SentinelProperties;
import dev.aisentinel.autoconfigure.distributed.training.AsyncTrainingCandidatePublisher;
import dev.aisentinel.autoconfigure.distributed.training.KafkaTrainingCandidateTransport;
import dev.aisentinel.autoconfigure.distributed.training.TrainingPublishStatus;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
import dev.aisentinel.core.enforcement.EnforcementScope;
import dev.aisentinel.core.metrics.SentinelMetrics;
import dev.aisentinel.core.model.RequestFeatures;
import dev.aisentinel.core.policy.EnforcementAction;
import dev.aisentinel.distributed.training.TrainingCandidatePublishRequest;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.kafka.KafkaContainer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class KafkaPublisherValidationTest {
    @Test
    void publishesSchemaThreeAndRecoversOnTheSameProducer() throws Exception {
        DockerTestSupport.assumeDockerAvailable("Kafka publication");
        try (var broker = new KafkaContainer("apache/kafka:4.1.1")) {
            broker.start();
            String servers = broker.getBootstrapServers();
            var factory = new DefaultKafkaProducerFactory<String, String>(Map.of(
                "bootstrap.servers", servers, "max.block.ms", 10000,
                "request.timeout.ms", 3000, "delivery.timeout.ms", 6000),
                new StringSerializer(), new StringSerializer());
            var template = new KafkaTemplate<>(factory);
            var props = new SentinelProperties();
            props.getDistributed().setTrainingPublishEnabled(true);
            props.getDistributed().setTrainingPublishSampleRate(1);
            var status = new TrainingPublishStatus();
            String topic = "candidate-validation";
            var transport = KafkaTrainingCandidateTransport.withJsonMapper(template, topic,
                SentinelJsonMappers.defaults(), 2000);
            var publisher = new AsyncTrainingCandidatePublisher(props, SentinelMetrics.NOOP, status, transport);
            try (var consumer = new KafkaConsumer<String, String>(Map.of(
                "bootstrap.servers", servers, "auto.offset.reset", "earliest", "enable.auto.commit", false),
                new StringDeserializer(), new StringDeserializer())) {
                template.partitionsFor(topic);
                consumer.assign(List.of(new TopicPartition(topic, 0)));
                publishAndVerify(publisher, consumer, 0.123456789012345);
                broker.getDockerClient().pauseContainerCmd(broker.getContainerId()).exec();
                try {
                    publisher.publish(candidate(0.2));
                    await().atMost(Duration.ofSeconds(10)).until(status::isDegraded);
                } finally {
                    broker.getDockerClient().unpauseContainerCmd(broker.getContainerId()).exec();
                }
                publishAndVerify(publisher, consumer, 0.35);
                await().atMost(Duration.ofSeconds(5)).until(() -> !status.isDegraded());
            } finally {
                publisher.destroy();
                template.destroy();
                factory.destroy();
            }
        }
    }

    private static void publishAndVerify(AsyncTrainingCandidatePublisher publisher,
                                         KafkaConsumer<String, String> consumer, double score) throws Exception {
        long start = System.currentTimeMillis();
        publisher.publish(candidate(score));
        ObjectMapper legacy = new ObjectMapper();
        long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        while (System.nanoTime() < deadline) {
            for (var record : consumer.poll(Duration.ofMillis(500))) {
                var event = legacy.readTree(record.value());
                if (event.required("compositeScore").asDouble() != score) {
                    continue;
                }
                assertThat(record.key()).isEqualTo("test-id");
                assertThat(event.required("schemaVersion").asInt()).isEqualTo(3);
                assertThat(event.required("observedAtEpochMillis").asLong()).isBetween(start, System.currentTimeMillis());
                assertThat(event.required("trustScore").asDouble()).isEqualTo(0.85);
                assertThat(event.required("policyAction").asText()).isEqualTo("MONITOR");
                assertThat(event.required("isolationForestFeatures").size()).isEqualTo(5);
                assertThat(event.required("statisticalFeatures").size()).isEqualTo(7);
                assertThat(event.has("endpoint")).isFalse();
                return;
            }
        }
        throw new AssertionError("Missing training event for score " + score);
    }

    private static TrainingCandidatePublishRequest candidate(double score) {
        var features = RequestFeatures.builder().identityHash("test-id").endpoint("/fixture")
            .timestampMillis(1700000000123L).requestsPerWindow(1).endpointEntropy(0.5)
            .tokenAgeSeconds(1).parameterCount(2).payloadSizeBytes(3).headerFingerprintHash(4).ipBucket(5).build();
        return new TrainingCandidatePublishRequest(features, EnforcementAction.MONITOR, score, 0.1, 0.2,
            EnforcementScope.IDENTITY_ENDPOINT, "test", "node", "MONITOR", true, false, 0.85, 0.4);
    }
}
