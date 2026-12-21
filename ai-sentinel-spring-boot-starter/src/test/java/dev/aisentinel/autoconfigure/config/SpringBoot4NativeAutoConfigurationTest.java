package dev.aisentinel.autoconfigure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aisentinel.autoconfigure.actuator.SentinelEndpointAutoConfiguration;
import dev.aisentinel.autoconfigure.distributed.training.KafkaTrainingTransportAutoConfiguration;
import dev.aisentinel.autoconfigure.distributed.training.TrainingCandidateTransport;
import dev.aisentinel.autoconfigure.evaluation.EvaluationAutoConfiguration;
import dev.aisentinel.autoconfigure.identity.IdentityAutoConfiguration;
import dev.aisentinel.autoconfigure.metrics.MicrometerSentinelMetrics;
import dev.aisentinel.core.SentinelPipeline;
import dev.aisentinel.core.contract.EvaluationRequest;
import dev.aisentinel.core.metrics.SentinelMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ClassUtils;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.beans.Introspector;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Spring Boot 4 native starter conditions required for independent consumer applications.
 */
class SpringBoot4NativeAutoConfigurationTest {

    private final WebApplicationContextRunner sentinelRunner = new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(
            IdentityAutoConfiguration.class,
            SentinelAutoConfiguration.class,
            EvaluationAutoConfiguration.class));

    private final WebApplicationContextRunner jacksonRunner = new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(
            JacksonAutoConfiguration.class,
            WebMvcAutoConfiguration.class,
            IdentityAutoConfiguration.class,
            SentinelAutoConfiguration.class,
            EvaluationAutoConfiguration.class));

    @Test
    void defaultInstallationCreatesMonitorPipelineWithoutExplicitProperties() {
        sentinelRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(SentinelPipeline.class);
            assertThat(context.getBean(SentinelProperties.class).getMode())
                .isEqualTo(SentinelProperties.Mode.MONITOR);
            assertThat(context.getBean(SentinelMetrics.class)).isSameAs(SentinelMetrics.NOOP);
        });
    }

    @Test
    void explicitlyEnabledConfigurationCreatesPipeline() {
        sentinelRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> assertThat(context).hasSingleBean(SentinelPipeline.class));
    }

    @Test
    void explicitlyDisabledConfigurationDoesNotRegisterSentinelBeans() {
        sentinelRunner
            .withPropertyValues("ai.sentinel.enabled=false")
            .run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context).doesNotHaveBean(SentinelPipeline.class);
                assertThat(context).doesNotHaveBean("sentinelFilterRegistration");
            });
    }

    @Test
    void meterRegistryEnablesMicrometerMetrics() {
        sentinelRunner
            .withUserConfiguration(MeterRegistryConfig.class)
            .run(context -> assertThat(context.getBean(SentinelMetrics.class))
                .isInstanceOf(MicrometerSentinelMetrics.class));
    }

    @Test
    void actuatorEndpointIsOptionalForPipelineStartup() {
        sentinelRunner.run(context -> {
            assertThat(context).hasSingleBean(SentinelPipeline.class);
            assertThat(context).doesNotHaveBean(
                dev.aisentinel.autoconfigure.actuator.SentinelActuatorEndpoint.class);
        });

        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                IdentityAutoConfiguration.class,
                SentinelAutoConfiguration.class,
                SentinelEndpointAutoConfiguration.class))
            .run(context -> assertThat(context).hasSingleBean(
                dev.aisentinel.autoconfigure.actuator.SentinelActuatorEndpoint.class));
    }

    @Test
    void userSuppliedObjectMapperIsRetained() {
        ObjectMapper custom = new ObjectMapper();
        jacksonRunner
            .withBean("hostObjectMapper", ObjectMapper.class, () -> custom)
            .run(context -> assertThat(context.getBean(ObjectMapper.class)).isSameAs(custom));
    }

    @Test
    void defaultTransportDoesNotResolveUnrelatedJackson2Beans() {
        sentinelRunner.withBean("firstMapper", ObjectMapper.class, ObjectMapper::new)
            .withBean("secondMapper", ObjectMapper.class, ObjectMapper::new)
            .run(context -> assertThat(context).hasSingleBean(TrainingCandidateTransport.class));
    }

    @Test
    void hostJsonMapperKeepsStrictUnknownPropertyHandling() {
        jacksonRunner
            .withBean(JsonMapperBuilderCustomizer.class, () -> builder ->
                builder.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES))
            .run(context -> {
                JsonMapper mapper = context.getBean(JsonMapper.class);
                assertThatThrownBy(() -> mapper.readValue("{\"enabled\":true,\"extra\":1}", HostPayload.class))
                    .isInstanceOf(tools.jackson.core.JacksonException.class);
                EvaluationRequest request = mapper.readValue(
                    """
                    {"contractVersion":1,"correlationId":"c","timestampEpochMillis":1,"method":"GET",\
                    "path":"/api","identityKey":"id","identityType":"HASH","sessionPresent":false,\
                    "sessionNew":false,"headers":{},"parameters":{},"attributes":{},"trustSignals":{},\
                    "futureField":true}
                    """,
                    EvaluationRequest.class);
                assertThat(request.correlationId()).isEqualTo("c");
            });
    }

    @Test
    void kafkaTransportStaysDisabledByDefault() {
        new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                KafkaTrainingTransportAutoConfiguration.class,
                SentinelAutoConfiguration.class))
            .run(context -> assertThat(context.getBeansOfType(TrainingCandidateTransport.class)).isEmpty());
    }

    @Test
    void generatedMetadataMatchesAllBindableSentinelProperties() throws Exception {
        var metadata = new ObjectMapper().readTree(
            Files.readString(Path.of("target/classes/META-INF/spring-configuration-metadata.json")));
        Map<String, String> actual = new HashMap<>();
        for (var property : metadata.required("properties")) {
            String name = property.required("name").asText();
            if (name.startsWith("ai.sentinel.")) {
                assertThat(actual.put(name, property.required("type").asText())).as(name).isNull();
            }
        }
        Map<String, String> expected = new HashMap<>();
        collectProperties(SentinelProperties.class, "ai.sentinel.", expected);
        assertThat(actual).isEqualTo(expected);
    }

    private static void collectProperties(Class<?> type, String prefix, Map<String, String> properties)
            throws Exception {
        for (var property : Introspector.getBeanInfo(type).getPropertyDescriptors()) {
            if (property.getWriteMethod() == null) {
                continue;
            }
            String name = prefix + property.getName().replaceAll("([A-Z])", "-$1").toLowerCase(java.util.Locale.ROOT);
            Class<?> valueType = property.getPropertyType();
            if (!valueType.isEnum() && valueType.getNestHost() == SentinelProperties.class) {
                collectProperties(valueType, name + ".", properties);
            } else {
                properties.put(name, valueType.isPrimitive()
                    ? ClassUtils.resolvePrimitiveIfNecessary(valueType).getName()
                    : property.getReadMethod().getGenericReturnType().getTypeName());
            }
        }
    }

    @Configuration
    static class MeterRegistryConfig {
        @Bean
        MeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }
    }

    private record HostPayload(boolean enabled) {}
}
