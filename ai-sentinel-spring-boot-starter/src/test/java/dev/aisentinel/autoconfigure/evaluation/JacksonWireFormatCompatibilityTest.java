package dev.aisentinel.autoconfigure.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aisentinel.core.contract.EvaluationRequest;
import dev.aisentinel.core.contract.EvaluationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Shared remote-evaluation JSON must remain readable and semantically equivalent
 * across the Jackson 2 public client mapper and the Jackson 3 mapper used by
 * Spring Boot 4 MVC.
 */
class JacksonWireFormatCompatibilityTest {

    private static final ObjectMapper JACKSON2 = new ObjectMapper()
        .findAndRegisterModules()
        .configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(
            JacksonAutoConfiguration.class,
            org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration.class,
            dev.aisentinel.autoconfigure.config.SentinelAutoConfiguration.class,
            EvaluationAutoConfiguration.class));

    @ParameterizedTest
    @ValueSource(strings = {"anonymous.json", "authenticated-principal.json"})
    void requestFixturesRoundTripThroughJackson2AndBootJackson3(String fileName) throws Exception {
        String json = Files.readString(fixture("requests", fileName));
        EvaluationRequest jackson2 = JACKSON2.readValue(json, EvaluationRequest.class);

        runner.run(context -> {
            JsonMapper jackson3 = context.getBean(JsonMapper.class);
            EvaluationRequest bootParsed = jackson3.readValue(json, EvaluationRequest.class);
            assertThat(bootParsed).isEqualTo(jackson2);

            String jackson2Json = JACKSON2.writeValueAsString(jackson2);
            String jackson3Json = jackson3.writeValueAsString(bootParsed);
            assertThat(tree(jackson3Json)).isEqualTo(tree(jackson2Json));
            assertThat(jackson3.readValue(jackson2Json, EvaluationRequest.class)).isEqualTo(jackson2);
            assertThat(JACKSON2.readValue(jackson3Json, EvaluationRequest.class)).isEqualTo(jackson2);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "allow.json",
        "allow-minimal.json",
        "monitor.json",
        "throttle.json",
        "block.json",
        "quarantine.json",
        "remote-failure.json",
        "with-factors-advice.json",
        "allow-additive-unknown.json"
    })
    void responseFixturesRoundTripThroughJackson2AndBootJackson3(String fileName) throws Exception {
        String json = Files.readString(fixture("responses", fileName));
        EvaluationResponse jackson2 = JACKSON2.readValue(json, EvaluationResponse.class);

        runner.run(context -> {
            JsonMapper jackson3 = context.getBean(JsonMapper.class);
            EvaluationResponse bootParsed = jackson3.readValue(json, EvaluationResponse.class);
            assertThat(bootParsed).isEqualTo(jackson2);

            String jackson2Json = JACKSON2.writeValueAsString(jackson2);
            String jackson3Json = jackson3.writeValueAsString(bootParsed);
            assertThat(tree(jackson3Json)).isEqualTo(tree(jackson2Json));
            assertThat(jackson3.readValue(jackson2Json, EvaluationResponse.class)).isEqualTo(jackson2);
            assertThat(JACKSON2.readValue(jackson3Json, EvaluationResponse.class)).isEqualTo(jackson2);
        });
    }

    @Test
    void bootJackson3IgnoresUnknownAdditiveResponseProperties() {
        runner.run(context -> {
            JsonMapper jackson3 = context.getBean(JsonMapper.class);
            String json = Files.readString(fixture("responses", "allow-additive-unknown.json"));
            EvaluationResponse parsed = jackson3.readValue(json, EvaluationResponse.class);
            assertThat(parsed.correlationId()).isEqualTo("fixture-allow-additive");
            assertThat(parsed.proceed()).isTrue();
        });
    }

    @Test
    void starterStillProvidesJackson2ObjectMapperForPublicClient() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                JacksonAutoConfiguration.class,
                org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration.class,
                dev.aisentinel.autoconfigure.config.SentinelAutoConfiguration.class,
                EvaluationAutoConfiguration.class))
            .run(context -> {
                assertThat(context).hasSingleBean(ObjectMapper.class);
                assertThat(context.getBean(ObjectMapper.class)).isInstanceOf(ObjectMapper.class);
                assertThat(context).hasSingleBean(JsonMapper.class);
            });
    }

    private record HostPayload(boolean enabled) {}

    @Test
    void hostPrimitiveNullPolicyIsNotRelaxed() {
        runner.run(context -> {
            JsonMapper mapper = context.getBean(JsonMapper.class);
            org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                mapper.readValue("{\"enabled\":null}", HostPayload.class))
                .isInstanceOf(tools.jackson.databind.exc.MismatchedInputException.class);
            EvaluationRequest request = mapper.readValue(
                Files.readString(fixture("requests", "anonymous.json"))
                    .replace("\"sessionNew\": false,", "\"futureField\": true,"),
                EvaluationRequest.class);
            assertThat(request.sessionNew()).isFalse();
        });
    }

    private static JsonNode tree(String json) throws Exception {
        return JACKSON2.readTree(json);
    }

    private static Path fixture(String kind, String fileName) {
        Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (dir != null) {
            Path candidate = dir.resolve("dotnet/fixtures").resolve(kind).resolve(fileName);
            if (Files.exists(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Could not locate fixture " + kind + "/" + fileName);
    }
}
