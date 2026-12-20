package dev.aisentinel.autoconfigure.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards Jackson 3 internals and the existing Spring Data Redis architecture.
 */
class StarterJacksonAndRedisArchTest {

    private static JavaClasses starterProductionClasses;

    @BeforeAll
    static void importStarterClasses() {
        starterProductionClasses = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS)
            .importPackages("dev.aisentinel.autoconfigure");
    }

    @Test
    void productionCodeDoesNotUseSpringDataJackson2RedisSerializers() {
        ArchRule rule = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName(
                "org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer")
            .orShould().dependOnClassesThat().haveFullyQualifiedName(
                "org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer")
            .orShould().dependOnClassesThat().haveFullyQualifiedName(
                "org.springframework.data.redis.serializer.JacksonJsonRedisSerializer")
            .orShould().dependOnClassesThat().haveFullyQualifiedName(
                "org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer");
        rule.check(starterProductionClasses);
    }

    @Test
    void productionCodeDoesNotUseJedisOrDirectLettuceClients() {
        ArchRule rule = noClasses()
            .should().dependOnClassesThat().resideInAnyPackage("redis.clients.jedis..")
            .andShould().dependOnClassesThat().haveFullyQualifiedName("io.lettuce.core.RedisClient")
            .andShould().dependOnClassesThat().haveFullyQualifiedName("io.lettuce.core.api.StatefulRedisConnection");
        rule.check(starterProductionClasses);
    }

    @Test
    void defaultJsonPathUsesJackson3OutsidePublishedCompatibilityTypes() {
        ArchRule rule = noClasses()
            .that().resideOutsideOfPackages("dev.aisentinel.autoconfigure.json..")
            .and().doNotHaveFullyQualifiedName("dev.aisentinel.autoconfigure.evaluation.RemoteEvaluationClient")
            .and().doNotHaveFullyQualifiedName("dev.aisentinel.autoconfigure.model.FilesystemModelRegistry")
            .and().doNotHaveFullyQualifiedName(
                "dev.aisentinel.autoconfigure.distributed.training.LoggingTrainingCandidateTransport")
            .and().doNotHaveFullyQualifiedName(
                "dev.aisentinel.autoconfigure.distributed.training.KafkaTrainingCandidateTransport")
            .and().doNotHaveFullyQualifiedName("dev.aisentinel.autoconfigure.config.SentinelAutoConfiguration")
            .and().doNotHaveFullyQualifiedName("dev.aisentinel.autoconfigure.evaluation.EvaluationAutoConfiguration")
            .and().doNotHaveFullyQualifiedName("dev.aisentinel.autoconfigure.model.ModelRegistryAutoConfiguration")
            .and().doNotHaveFullyQualifiedName(
                "dev.aisentinel.autoconfigure.distributed.training.KafkaTrainingTransportAutoConfiguration")
            .and().doNotHaveFullyQualifiedName(
                "dev.aisentinel.autoconfigure.distributed.training.TrainingPublishFailureKind")
            .should().dependOnClassesThat().resideInAPackage("com.fasterxml.jackson.databind..");
        rule.check(starterProductionClasses);
    }

    @Test
    void importedStarterClassesAreNotEmpty() {
        assertThat(starterProductionClasses.size()).isGreaterThan(20);
    }
}
