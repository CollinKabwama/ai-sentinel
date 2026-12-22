package dev.aisentinel.autoconfigure.config;

import tools.jackson.databind.json.JsonMapper;
import dev.aisentinel.autoconfigure.identity.IdentityAutoConfiguration;
import dev.aisentinel.autoconfigure.identity.ServletIdentityContextResolver;
import dev.aisentinel.autoconfigure.identity.trust.RedisFailOpenBehavioralBaselineStore;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineAutoConfiguration;
import dev.aisentinel.autoconfigure.model.ModelRefreshScheduler;
import dev.aisentinel.autoconfigure.model.ModelRegistryAutoConfiguration;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineStatusAutoConfiguration;
import dev.aisentinel.autoconfigure.distributed.DistributedThrottleStatusAutoConfiguration;
import dev.aisentinel.autoconfigure.distributed.quarantine.RedisClusterQuarantineReader;
import dev.aisentinel.autoconfigure.distributed.quarantine.RedisClusterQuarantineWriter;
import dev.aisentinel.autoconfigure.distributed.throttle.RedisClusterThrottleStore;
import dev.aisentinel.autoconfigure.web.SentinelFilter;
import dev.aisentinel.core.SentinelPipeline;
import dev.aisentinel.core.identity.spi.IdentityContextResolver;
import dev.aisentinel.core.identity.spi.NoopIdentityContextResolver;
import dev.aisentinel.core.identity.spi.NoopTrustEvaluator;
import dev.aisentinel.core.identity.spi.TrustEvaluator;
import dev.aisentinel.core.identity.trust.BehavioralBaselineStore;
import dev.aisentinel.core.policy.DefaultTrustPolicyAdjuster;
import dev.aisentinel.core.policy.NoopTrustPolicyAdjuster;
import dev.aisentinel.core.policy.TrustPolicyAdjuster;
import dev.aisentinel.core.identity.trust.BehavioralIdentityTrustEvaluator;
import dev.aisentinel.core.identity.trust.IdentityBehavioralBaselineStore;
import dev.aisentinel.core.metrics.SentinelMetrics;
import dev.aisentinel.core.model.RequestFeatures;
import dev.aisentinel.core.policy.EnforcementAction;
import dev.aisentinel.core.policy.PolicyEngine;
import dev.aisentinel.core.policy.ThresholdPolicyEngine;
import dev.aisentinel.distributed.quarantine.ClusterQuarantineReader;
import dev.aisentinel.distributed.quarantine.ClusterQuarantineWriter;
import dev.aisentinel.distributed.quarantine.NoopClusterQuarantineReader;
import dev.aisentinel.autoconfigure.distributed.training.AsyncTrainingCandidatePublisher;
import dev.aisentinel.autoconfigure.distributed.training.TrainingPublishStatus;
import dev.aisentinel.distributed.training.NoopTrainingCandidatePublisher;
import dev.aisentinel.distributed.training.TrainingCandidatePublisher;
import dev.aisentinel.distributed.throttle.ClusterThrottleStore;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class SentinelAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(IdentityAutoConfiguration.class, SentinelAutoConfiguration.class));

    private static RequestFeatures dummyFeatures() {
        return RequestFeatures.builder()
            .identityHash("id")
            .endpoint("/api")
            .timestampMillis(0)
            .requestsPerWindow(1)
            .endpointEntropy(0)
            .tokenAgeSeconds(-1)
            .parameterCount(0)
            .payloadSizeBytes(0)
            .headerFingerprintHash(0)
            .ipBucket(0)
            .build();
    }

    @Test
    void autoConfigurationCreatesSentinelBeansWhenEnabled() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> {
                assertThat(context).hasSingleBean(dev.aisentinel.core.SentinelPipeline.class);
                assertThat(context).doesNotHaveBean(SentinelFilter.class);
                FilterRegistrationBean<?> registration = context.getBean("sentinelFilterRegistration",
                    FilterRegistrationBean.class);
                assertThat(registration.getFilter()).isInstanceOf(SentinelFilter.class);
            });
    }

    @Test
    void sentinelFilterRegistrationUsesDefaultOrder() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> {
                FilterRegistrationBean<?> registration = context.getBean("sentinelFilterRegistration",
                    FilterRegistrationBean.class);
                assertThat(registration.getOrder()).isEqualTo(Ordered.LOWEST_PRECEDENCE - 100);
            });
    }

    @Test
    void sentinelFilterRegistrationUsesConfiguredOrder() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.filter-order=1234")
            .run(context -> {
                FilterRegistrationBean<?> registration = context.getBean("sentinelFilterRegistration",
                    FilterRegistrationBean.class);
                assertThat(registration.getOrder()).isEqualTo(1234);
            });
    }

    @Test
    void customSentinelFilterRegistrationBeanSuppressesDefault() {
        contextRunner
            .withUserConfiguration(CustomSentinelFilterRegistrationConfig.class)
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> {
                FilterRegistrationBean<?> registration = context.getBean("sentinelFilterRegistration",
                    FilterRegistrationBean.class);
                assertThat(registration.getOrder()).isEqualTo(42);
                assertThat(registration.getFilter()).isInstanceOf(SentinelFilter.class);
            });
    }

    @Configuration
    static class CustomSentinelFilterRegistrationConfig {
        @Bean(name = "sentinelFilterRegistration")
        FilterRegistrationBean<SentinelFilter> sentinelFilterRegistration(SentinelPipeline pipeline,
                                                                          SentinelProperties props,
                                                                          SentinelMetrics sentinelMetrics) {
            FilterRegistrationBean<SentinelFilter> reg = new FilterRegistrationBean<>();
            reg.setFilter(new SentinelFilter(pipeline, props, sentinelMetrics));
            reg.setOrder(42);
            reg.setName("customSentinelFilter");
            reg.addUrlPatterns("/*");
            return reg;
        }
    }

    @Test
    void identityFoundationUsesNoopResolverByDefault() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> {
                assertThat(context.getBean(IdentityContextResolver.class)).isSameAs(NoopIdentityContextResolver.INSTANCE);
            });
    }

    @Test
    void identityFoundationRegistersServletResolverWhenEnabled() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true", "ai.sentinel.identity.enabled=true")
            .run(context -> {
                assertThat(context.getBean(IdentityContextResolver.class)).isInstanceOf(ServletIdentityContextResolver.class);
                assertThat(context.getBean(TrustEvaluator.class)).isInstanceOf(BehavioralIdentityTrustEvaluator.class);
            });
    }

    @Test
    void behavioralBaselineStoreIsInMemoryWhenDistributedTrustDisabled() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true", "ai.sentinel.identity.enabled=true")
            .run(context -> {
                assertThat(context.getBean(BehavioralBaselineStore.class)).isInstanceOf(IdentityBehavioralBaselineStore.class);
            });
    }

    @Test
    void behavioralBaselineStoreIsRedisWhenDistributedTrustEnabledAndRedisTemplatePresent() {
        contextRunner
            .withUserConfiguration(TrustDistributedRedisTemplateConfig.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.identity.enabled=true",
                "ai.sentinel.identity.trust.distributed.enabled=true")
            .run(context ->
                assertThat(context.getBean(BehavioralBaselineStore.class)).isInstanceOf(RedisFailOpenBehavioralBaselineStore.class));
    }

    @Test
    void behavioralBaselineStoreIsInMemoryWhenDistributedEnabledWithoutRedisTemplateWarns(CapturedOutput output) {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.identity.enabled=true",
                "ai.sentinel.identity.trust.distributed.enabled=true")
            .run(context -> {
                assertThat(context.getBean(BehavioralBaselineStore.class)).isInstanceOf(IdentityBehavioralBaselineStore.class);
                assertThat(output.getAll()).contains("StringRedisTemplate");
            });
    }

    @Test
    void identityTrustStartsInMemoryWhenRedisClassesAreAbsent(CapturedOutput output) {
        contextRunner
            .withClassLoader(new FilteredClassLoader("org.springframework.data.redis", "io.lettuce"))
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.identity.enabled=true",
                "ai.sentinel.identity.trust.distributed.enabled=true")
            .run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context.getBean(BehavioralBaselineStore.class))
                    .isInstanceOf(IdentityBehavioralBaselineStore.class);
                assertThat(context.getBean(TrustEvaluator.class)).isInstanceOf(BehavioralIdentityTrustEvaluator.class);
                assertThat(output.getAll()).contains("Spring Data Redis is not on the classpath")
                    .doesNotContain("Failed to introspect meta-annotation @ConditionalOnClass");
            });
    }

    @Configuration
    static class TrustDistributedRedisTemplateConfig {
        @Bean
        StringRedisTemplate testStringRedisTemplate() {
            return new StringRedisTemplate() {
                @Override
                public void afterPropertiesSet() {
                }

                @Override
                @SuppressWarnings("unchecked")
                public <T> T execute(RedisScript<T> script, List<String> keys, Object... args) {
                    return (T) "";
                }
            };
        }
    }

    @Test
    void identityFoundationUsesNoopTrustEvaluatorWhenTrustEvaluationDisabled() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.identity.enabled=true",
                "ai.sentinel.identity.trust.trust-evaluation-enabled=false")
            .run(context -> {
                assertThat(context.getBean(IdentityContextResolver.class)).isInstanceOf(ServletIdentityContextResolver.class);
                assertThat(context.getBean(TrustEvaluator.class)).isSameAs(NoopTrustEvaluator.INSTANCE);
            });
    }

    @Test
    void trustAwarePolicyDisabledUsesNoopTrustPolicyAdjuster() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(context -> assertThat(context.getBean(TrustPolicyAdjuster.class)).isSameAs(NoopTrustPolicyAdjuster.INSTANCE));
    }

    @Test
    void trustAwarePolicyEnabledRegistersDefaultTrustPolicyAdjuster() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.identity.trust-aware-policy.enabled=true",
                "ai.sentinel.identity.trust-aware-policy.protected-endpoint-patterns=/api/sensitive/**")
            .run(context ->
                assertThat(context.getBean(TrustPolicyAdjuster.class)).isInstanceOf(DefaultTrustPolicyAdjuster.class));
    }

    @Test
    void trustAwarePolicyEnabledWithIdentityDisabledLogsConfigurationWarning() {
        Logger logger = (Logger) LoggerFactory.getLogger(SentinelAutoConfiguration.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.setContext(logger.getLoggerContext());
        appender.start();
        logger.addAppender(appender);
        logger.setLevel(Level.WARN);
        try {
            contextRunner
                .withPropertyValues(
                    "ai.sentinel.enabled=true",
                    "ai.sentinel.identity.enabled=false",
                    "ai.sentinel.identity.trust-aware-policy.enabled=true",
                    "ai.sentinel.identity.trust-aware-policy.protected-endpoint-patterns=/x/**")
                .run(context ->
                    assertThat(context.getBean(TrustPolicyAdjuster.class)).isInstanceOf(DefaultTrustPolicyAdjuster.class));
        } finally {
            logger.detachAppender(appender);
            logger.setLevel(null);
        }
        assertThat(appender.list.stream().map(ILoggingEvent::getFormattedMessage))
            .anyMatch(m -> m.contains("trust-aware policy has no effect"));
    }

    @Test
    void propertiesAreAvailable() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(SentinelProperties.class));
    }

    @Test
    void invalidPolicyThresholdOrderingFailsStartup() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.threshold-moderate=0.3",
                "ai.sentinel.threshold-elevated=0.2",
                "ai.sentinel.threshold-high=0.6",
                "ai.sentinel.threshold-critical=0.8")
            .run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    void customPolicyThresholdsBindAndDrivePolicyEngine() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.threshold-moderate=0.1",
                "ai.sentinel.threshold-elevated=0.3",
                "ai.sentinel.threshold-high=0.5",
                "ai.sentinel.threshold-critical=0.7")
            .run(ctx -> {
                assertThat(ctx).hasNotFailed();
                PolicyEngine policy = ctx.getBean(PolicyEngine.class);
                assertThat(policy).isInstanceOf(ThresholdPolicyEngine.class);
                var f = dummyFeatures();
                assertThat(policy.evaluate(0.05, f, "/api")).isEqualTo(EnforcementAction.ALLOW);
                assertThat(policy.evaluate(0.15, f, "/api")).isEqualTo(EnforcementAction.MONITOR);
                assertThat(policy.evaluate(0.35, f, "/api")).isEqualTo(EnforcementAction.THROTTLE);
                assertThat(policy.evaluate(0.55, f, "/api")).isEqualTo(EnforcementAction.BLOCK);
                assertThat(policy.evaluate(0.75, f, "/api")).isEqualTo(EnforcementAction.QUARANTINE);
            });
    }

    @Test
    void registersRedisClusterQuarantineReaderWhenDistributedRedisFlagsAndTemplate() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                DistributedQuarantineStatusAutoConfiguration.class,
                DistributedQuarantineAutoConfiguration.class,
                SentinelAutoConfiguration.class))
            .withUserConfiguration(RedisTemplateStub.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.enabled=true",
                "ai.sentinel.distributed.cluster-quarantine-read-enabled=true",
                "ai.sentinel.distributed.redis.enabled=true")
            .run(ctx -> {
                assertThat(ctx).hasSingleBean(ClusterQuarantineReader.class);
                assertThat(ctx.getBean(ClusterQuarantineReader.class)).isInstanceOf(RedisClusterQuarantineReader.class);
            });
    }

    @Test
    void noopClusterReaderWhenClusterReadButRedisDisabled() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DistributedQuarantineAutoConfiguration.class, SentinelAutoConfiguration.class))
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.enabled=true",
                "ai.sentinel.distributed.cluster-quarantine-read-enabled=true",
                "ai.sentinel.distributed.redis.enabled=false")
            .run(ctx -> assertThat(ctx.getBean(ClusterQuarantineReader.class)).isSameAs(NoopClusterQuarantineReader.INSTANCE));
    }

    @Test
    void noClusterReaderBeanWhenClusterReadDisabled() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true", "ai.sentinel.distributed.cluster-quarantine-read-enabled=false")
            .run(ctx -> assertThat(ctx.getBeansOfType(ClusterQuarantineReader.class)).isEmpty());
    }

    @Test
    void registersRedisClusterQuarantineWriterWhenWriteFlagsAndTemplate() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                DistributedQuarantineStatusAutoConfiguration.class,
                DistributedQuarantineAutoConfiguration.class,
                SentinelAutoConfiguration.class))
            .withUserConfiguration(RedisTemplateStub.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.enabled=true",
                "ai.sentinel.distributed.cluster-quarantine-read-enabled=false",
                "ai.sentinel.distributed.cluster-quarantine-write-enabled=true",
                "ai.sentinel.distributed.redis.enabled=true")
            .run(ctx -> {
                assertThat(ctx).hasSingleBean(ClusterQuarantineWriter.class);
                assertThat(ctx.getBean(ClusterQuarantineWriter.class)).isInstanceOf(RedisClusterQuarantineWriter.class);
            });
    }

    @Test
    void noClusterQuarantineWriterBeanWhenWriteDisabled() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.enabled=true",
                "ai.sentinel.distributed.cluster-quarantine-write-enabled=false",
                "ai.sentinel.distributed.redis.enabled=true")
            .run(ctx -> assertThat(ctx.getBeansOfType(ClusterQuarantineWriter.class)).isEmpty());
    }

    @Test
    void trainingPublishUsesNoopWhenDisabled() {
        contextRunner
            .withPropertyValues("ai.sentinel.enabled=true")
            .run(ctx -> assertThat(ctx.getBean(TrainingCandidatePublisher.class))
                .isSameAs(NoopTrainingCandidatePublisher.INSTANCE));
    }

    @Test
    void trainingPublishUsesAsyncPublisherWhenEnabled() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.training-publish-enabled=true")
            .run(ctx -> {
                assertThat(ctx.getBean(TrainingCandidatePublisher.class)).isInstanceOf(AsyncTrainingCandidatePublisher.class);
                assertThat(ctx).hasSingleBean(TrainingPublishStatus.class);
            });
    }

    @Test
    void isolationForestLocalRetrainNotRegisteredWhenRegistryRefreshWired(@TempDir Path registryRoot) {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SentinelAutoConfiguration.class, ModelRegistryAutoConfiguration.class))
            .withUserConfiguration(TestJsonMapper.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.isolation-forest.enabled=true",
                "ai.sentinel.model-registry.refresh-enabled=true",
                "ai.sentinel.model-registry.filesystem-root=" + registryRoot.toAbsolutePath())
            .run(ctx -> {
                assertThat(ctx).hasNotFailed();
                assertThat(ctx).doesNotHaveBean(IsolationForestRetrainScheduler.class);
                assertThat(ctx).hasSingleBean(ModelRefreshScheduler.class);
            });
    }

    @Test
    void isolationForestLocalRetrainStillRegisteredWhenRefreshEnabledButRootUnset() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SentinelAutoConfiguration.class, ModelRegistryAutoConfiguration.class))
            .withUserConfiguration(TestJsonMapper.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.isolation-forest.enabled=true",
                "ai.sentinel.model-registry.refresh-enabled=true",
                "ai.sentinel.model-registry.filesystem-root=")
            .run(ctx -> {
                assertThat(ctx).hasNotFailed();
                assertThat(ctx).hasSingleBean(IsolationForestRetrainScheduler.class);
                assertThat(ctx).doesNotHaveBean(ModelRefreshScheduler.class);
            });
    }

    @Test
    void isolationForestLocalRetrainDisabledByProperty() {
        contextRunner
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.isolation-forest.enabled=true",
                "ai.sentinel.isolation-forest.local-retrain-enabled=false",
                "ai.sentinel.model-registry.refresh-enabled=false")
            .run(ctx -> assertThat(ctx).doesNotHaveBean(IsolationForestRetrainScheduler.class));
    }

    @Configuration
    static class TestJsonMapper {
        @Bean
        JsonMapper objectMapper() {
            return JsonMapper.builder().build();
        }
    }

    @Test
    void registersRedisClusterThrottleStoreWhenThrottleOnlyAndTemplate() {
        new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                DistributedThrottleStatusAutoConfiguration.class,
                DistributedQuarantineAutoConfiguration.class,
                SentinelAutoConfiguration.class))
            .withUserConfiguration(ClusterThrottleRedisTemplateStub.class)
            .withPropertyValues(
                "ai.sentinel.enabled=true",
                "ai.sentinel.distributed.enabled=true",
                "ai.sentinel.distributed.cluster-quarantine-read-enabled=false",
                "ai.sentinel.distributed.cluster-quarantine-write-enabled=false",
                "ai.sentinel.distributed.cluster-throttle-enabled=true",
                "ai.sentinel.distributed.redis.enabled=true")
            .run(ctx -> {
                assertThat(ctx).hasSingleBean(ClusterThrottleStore.class);
                assertThat(ctx.getBean(ClusterThrottleStore.class)).isInstanceOf(RedisClusterThrottleStore.class);
            });
    }

    @Configuration
    static class RedisTemplateStub {
        @Bean
        StringRedisTemplate stringRedisTemplate() {
            @SuppressWarnings("unchecked")
            ValueOperations<String, String> ops = mock(ValueOperations.class);
            when(ops.get(anyString())).thenReturn(null);
            return new StringRedisTemplate() {
                @Override
                public void afterPropertiesSet() {
                    // Skip RedisConnectionFactory requirement in slice tests
                }

                @Override
                public ValueOperations<String, String> opsForValue() {
                    return ops;
                }
            };
        }
    }

    @Configuration
    static class ClusterThrottleRedisTemplateStub {
        @Bean
        StringRedisTemplate stringRedisTemplate() {
            return new StringRedisTemplate() {
                @Override
                public void afterPropertiesSet() {
                }

                @Override
                @SuppressWarnings("unchecked")
                public <T> T execute(RedisScript<T> script, List<String> keys, Object... args) {
                    return (T) Long.valueOf(1L);
                }
            };
        }
    }
}
