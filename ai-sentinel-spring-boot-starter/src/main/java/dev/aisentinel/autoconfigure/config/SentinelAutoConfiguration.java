package dev.aisentinel.autoconfigure.config;

import dev.aisentinel.core.SentinelPipeline;
import dev.aisentinel.core.baseline.BaselineLifecycle;
import dev.aisentinel.core.baseline.ConfigurableBaselineUpdatePolicy;
import dev.aisentinel.core.decision.LastDecisionExplanation;
import dev.aisentinel.core.fusion.DeterministicRequestRiskFusion;
import dev.aisentinel.core.fusion.NoopRequestRiskFusion;
import dev.aisentinel.core.fusion.RequestRiskFusion;
import dev.aisentinel.core.identity.spi.IdentityContextResolver;
import dev.aisentinel.core.identity.spi.IdentityResponseHook;
import dev.aisentinel.core.identity.spi.NoopIdentityContextResolver;
import dev.aisentinel.core.identity.spi.NoopIdentityResponseHook;
import dev.aisentinel.core.identity.spi.NoopTrustEvaluator;
import dev.aisentinel.core.identity.spi.TrustEvaluator;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineStatus;
import dev.aisentinel.core.enforcement.CompositeEnforcementHandler;
import dev.aisentinel.core.enforcement.EnforcementHandler;
import dev.aisentinel.core.enforcement.MonitorOnlyEnforcementHandler;
import dev.aisentinel.distributed.enforcement.ClusterAwareEnforcementHandler;
import dev.aisentinel.autoconfigure.distributed.OnDistributedQuarantineStatusNeededCondition;
import dev.aisentinel.autoconfigure.distributed.DistributedThrottleStatus;
import dev.aisentinel.autoconfigure.distributed.OnDistributedClusterThrottleEnabledCondition;
import dev.aisentinel.distributed.quarantine.ClusterQuarantineReader;
import dev.aisentinel.distributed.quarantine.ClusterQuarantineWriter;
import dev.aisentinel.distributed.quarantine.NoopClusterQuarantineReader;
import dev.aisentinel.distributed.quarantine.NoopClusterQuarantineWriter;
import dev.aisentinel.distributed.throttle.ClusterThrottleStore;
import dev.aisentinel.distributed.throttle.NoopClusterThrottleStore;
import dev.aisentinel.core.feature.DefaultFeatureExtractor;
import dev.aisentinel.core.feature.FeatureExtractor;
import dev.aisentinel.core.policy.DefaultTrustPolicyAdjuster;
import dev.aisentinel.core.policy.NoopTrustPolicyAdjuster;
import dev.aisentinel.core.policy.PolicyEngine;
import dev.aisentinel.core.policy.ThresholdPolicyEngine;
import dev.aisentinel.core.policy.TrustPolicyAdjuster;
import dev.aisentinel.core.policy.TrustPolicyConfig;
import dev.aisentinel.core.scoring.BoundedTrainingBuffer;
import dev.aisentinel.core.scoring.CompositeScorer;
import dev.aisentinel.core.scoring.IsolationForestConfig;
import dev.aisentinel.core.scoring.IsolationForestScorer;
import dev.aisentinel.core.scoring.StatisticalScorer;
import dev.aisentinel.core.scoring.shadow.ShadowScoringExecutor;
import dev.aisentinel.core.store.BaselineStore;
import dev.aisentinel.core.metrics.SentinelMetrics;
import dev.aisentinel.core.telemetry.DefaultTelemetryEmitter;
import dev.aisentinel.core.runtime.StartupGrace;
import dev.aisentinel.core.telemetry.TelemetryConfig;
import dev.aisentinel.core.telemetry.TelemetryEmitter;
import dev.aisentinel.autoconfigure.distributed.training.AsyncTrainingCandidatePublisher;
import dev.aisentinel.autoconfigure.distributed.training.LoggingTrainingCandidateTransport;
import dev.aisentinel.autoconfigure.distributed.training.TrainingCandidateTransport;
import dev.aisentinel.autoconfigure.distributed.training.TrainingPublishStatus;
import dev.aisentinel.autoconfigure.metrics.MicrometerSentinelMetrics;
import dev.aisentinel.autoconfigure.pilot.PilotEvidenceConfiguration;
import dev.aisentinel.autoconfigure.web.SentinelFilter;
import dev.aisentinel.core.pilot.NoopPilotObservationRecorder;
import dev.aisentinel.core.pilot.PilotObservationRecorder;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import dev.aisentinel.distributed.training.NoopTrainingCandidatePublisher;
import dev.aisentinel.distributed.training.TrainingCandidatePublisher;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Conditional;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Primary Spring Boot auto-configuration for AI-Sentinel: pipeline beans, servlet filter registration, optional Isolation Forest and
 * distributed features. Most beans use {@link ConditionalOnMissingBean} so applications can override extension points
 * ({@link dev.aisentinel.core.feature.FeatureExtractor}, {@link dev.aisentinel.core.policy.PolicyEngine}, etc.).
 * <p>
 * Model registry refresh is registered separately in {@link dev.aisentinel.autoconfigure.model.ModelRegistryAutoConfiguration}.
 */
@Slf4j
@AutoConfiguration(afterName = {
    "org.springframework.boot.micrometer.metrics.autoconfigure.MetricsAutoConfiguration",
    "org.springframework.boot.micrometer.metrics.autoconfigure.CompositeMeterRegistryAutoConfiguration",
    "org.springframework.boot.micrometer.metrics.autoconfigure.export.simple.SimpleMetricsExportAutoConfiguration"
})
@ConditionalOnWebApplication
@ConditionalOnProperty(name = "ai.sentinel.enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(SentinelProperties.class)
@org.springframework.context.annotation.Import(PilotEvidenceConfiguration.class)
public class SentinelAutoConfiguration {

    @Bean
    @ConditionalOnBean(MeterRegistry.class)
    public SentinelMetrics sentinelMetrics(MeterRegistry registry) {
        return new MicrometerSentinelMetrics(registry);
    }

    @Bean
    @ConditionalOnMissingBean(SentinelMetrics.class)
    public SentinelMetrics noopSentinelMetrics() {
        return SentinelMetrics.NOOP;
    }

    @Bean
    @ConditionalOnMissingBean
    public BaselineStore baselineStore(SentinelProperties props) {
        log.debug("Creating BaselineStore with ttl={}, maxKeys={}", props.getBaselineTtl(), props.getBaselineMaxKeys());
        return new BaselineStore(props.getBaselineTtl(), props.getBaselineMaxKeys());
    }

    @Bean
    @ConditionalOnMissingBean
    public FeatureExtractor featureExtractor(BaselineStore store, SentinelProperties props) {
        int maxKeys = props.getInternalMapMaxKeys() > 0 ? props.getInternalMapMaxKeys() : 100_000;
        long ttlMs = props.getInternalMapTtl() != null ? props.getInternalMapTtl().toMillis() : 300_000L;
        return new DefaultFeatureExtractor(store, maxKeys, ttlMs);
    }

    @Bean
    @ConditionalOnMissingBean
    public StatisticalScorer statisticalScorer(SentinelProperties props, SentinelMetrics sentinelMetrics) {
        // Align statistical Welford lifetime with BaselineStore (ai.sentinel.baseline-ttl / baseline-max-keys).
        int maxKeys = props.getBaselineMaxKeys() > 0 ? props.getBaselineMaxKeys() : 100_000;
        long ttlMs = props.getBaselineTtl() != null ? props.getBaselineTtl().toMillis() : 300_000L;
        int warmupMin = props.getWarmupMinSamples() >= 0 ? props.getWarmupMinSamples() : 2;
        double warmupScore = props.getWarmupScore() < 0 ? 0.4 : Math.min(1.0, props.getWarmupScore());
        return new StatisticalScorer(maxKeys, ttlMs, warmupMin, warmupScore, sentinelMetrics);
    }

    @Bean
    @ConditionalOnMissingBean
    public BaselineLifecycle baselineLifecycle(StatisticalScorer statisticalScorer,
                                               SentinelProperties props,
                                               SentinelMetrics sentinelMetrics) {
        var statistical = props.getStatistical();
        return new BaselineLifecycle(
            statisticalScorer,
            statistical.getRelearnMode(),
            sentinelMetrics);
    }

    @Bean
    @ConditionalOnMissingBean
    public BoundedTrainingBuffer isolationForestTrainingBuffer(SentinelProperties props) {
        int size = props.getIsolationForest().getTrainingBufferSize();
        size = size <= 0 ? 10_000 : size;
        return new BoundedTrainingBuffer(size);
    }

    @Bean
    @ConditionalOnMissingBean
    public IsolationForestConfig isolationForestConfig(SentinelProperties props) {
        var ifProps = props.getIsolationForest();
        double fallback = ifProps.getFallbackScore() >= 0 ? Math.min(1.0, ifProps.getFallbackScore()) : 0.5;
        int numTrees = ifProps.getNumTrees() > 0 ? ifProps.getNumTrees() : 100;
        int maxDepth = ifProps.getMaxDepth() > 0 ? ifProps.getMaxDepth() : 10;
        double rej = ifProps.getTrainingRejectionScoreThreshold();
        if (rej < 0 || Double.isNaN(rej)) rej = 0.7;
        rej = Math.min(1.0, rej);
        return new IsolationForestConfig(
            fallback,
            Math.max(1, ifProps.getMinTrainingSamples()),
            numTrees,
            maxDepth,
            ifProps.getRandomSeed(),
            ifProps.getSampleRate() < 0 ? 0.1 : Math.min(1.0, ifProps.getSampleRate()),
            rej
        );
    }

    @Bean
    @ConditionalOnMissingBean
    public StartupGrace sentinelStartupGrace(SentinelProperties props) {
        return new SentinelStartupGrace(props.getStartupGracePeriod());
    }

    @Bean
    @ConditionalOnMissingBean
    public IsolationForestScorer isolationForestScorer(BoundedTrainingBuffer isolationForestTrainingBuffer,
                                                      IsolationForestConfig isolationForestConfig,
                                                      SentinelMetrics sentinelMetrics) {
        return new IsolationForestScorer(isolationForestTrainingBuffer, isolationForestConfig, sentinelMetrics);
    }

    @Bean
    @ConditionalOnBean(MeterRegistry.class)
    public MeterBinder aisentinelSystemAndTrainingGauges(StatisticalScorer statisticalScorer,
                                                         FeatureExtractor featureExtractor,
                                                         CompositeEnforcementHandler enforcementHandlerImpl,
                                                         IsolationForestScorer isolationForestScorer) {
        return registry -> {
            registry.gauge("aisentinel.training.samples.accepted", isolationForestScorer,
                s -> (double) s.getAcceptedTrainingSampleCount());
            registry.gauge("aisentinel.training.samples.rejected", isolationForestScorer,
                s -> (double) s.getRejectedTrainingSampleCount());
            registry.gauge("aisentinel.cache.state.size", statisticalScorer,
                s -> (double) s.metricsStateEntryCount());
            registry.gauge("aisentinel.cache.endpointHistory.size", featureExtractor,
                f -> (double) f.metricsEndpointHistoryEntryCount());
            registry.gauge("aisentinel.cache.throttle.size", enforcementHandlerImpl,
                h -> (double) h.getThrottleCount());
            registry.gauge("aisentinel.cache.quarantine.size", enforcementHandlerImpl,
                h -> (double) h.getQuarantineCount());
            registry.gauge("aisentinel.isolation_forest.model.source", isolationForestScorer,
                s -> (double) s.getActiveModelSource().ordinal());
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public CompositeScorer compositeScorer(StatisticalScorer statisticalScorer,
                                           IsolationForestScorer isolationForestScorer,
                                           SentinelProperties props,
                                           SentinelMetrics sentinelMetrics) {
        var composite = new CompositeScorer(sentinelMetrics);
        composite.addScorer(statisticalScorer, 1.0);
        if (props.getIsolationForest().isEnabled()) {
            double weight = props.getIsolationForest().getScoreWeight();
            if (weight <= 0) weight = 0.5;
            log.debug("Adding IsolationForestScorer with weight {}", weight);
            composite.addScorer(isolationForestScorer, weight);
        }
        return composite;
    }

    @Bean
    @ConditionalOnProperty(name = "ai.sentinel.isolation-forest.enabled", havingValue = "true")
    @Conditional(OnIsolationForestLocalRetrainCondition.class)
    @ConditionalOnBean(IsolationForestScorer.class)
    public IsolationForestRetrainScheduler isolationForestRetrainScheduler(IsolationForestScorer isolationForestScorer,
                                                                          SentinelProperties props) {
        return new IsolationForestRetrainScheduler(isolationForestScorer, props);
    }

    @Bean
    @ConditionalOnMissingBean
    public PolicyEngine policyEngine(SentinelProperties props) {
        return new ThresholdPolicyEngine(
            props.getThresholdModerate(),
            props.getThresholdElevated(),
            props.getThresholdHigh(),
            props.getThresholdCritical()
        );
    }

    @Bean
    @ConditionalOnMissingBean
    public TelemetryEmitter telemetryEmitter(ObjectProvider<MeterRegistry> registryProvider,
                                             SentinelProperties props) {
        var t = props.getTelemetry();
        var verbosity = switch (t.getLogVerbosity().toUpperCase()) {
            case "FULL" -> TelemetryConfig.LogVerbosity.FULL;
            case "ANOMALY_ONLY" -> TelemetryConfig.LogVerbosity.ANOMALY_ONLY;
            case "SAMPLED" -> TelemetryConfig.LogVerbosity.SAMPLED;
            case "NONE" -> TelemetryConfig.LogVerbosity.NONE;
            default -> TelemetryConfig.LogVerbosity.ANOMALY_ONLY;
        };
        var telemetryConfig = new TelemetryConfig(verbosity, t.getLogScoreThreshold(), t.getLogSampleRate());
        log.debug("Creating TelemetryEmitter with verbosity={}", verbosity);
        return new DefaultTelemetryEmitter(registryProvider.getIfAvailable(), telemetryConfig);
    }

    @Bean
    @ConditionalOnMissingBean(name = "enforcementHandlerImpl")
    public CompositeEnforcementHandler enforcementHandlerImpl(TelemetryEmitter telemetry, SentinelProperties props,
                                                               ObjectProvider<ClusterQuarantineWriter> clusterQuarantineWriterProvider,
                                                               ObjectProvider<ClusterThrottleStore> clusterThrottleStoreProvider,
                                                               SentinelMetrics sentinelMetrics) {
        int maxKeys = props.getInternalMapMaxKeys() > 0 ? props.getInternalMapMaxKeys() : 100_000;
        long throttleTtlMs = props.getInternalMapTtl() != null ? props.getInternalMapTtl().toMillis() : 300_000L;
        ClusterQuarantineWriter writer = clusterQuarantineWriterProvider.getIfAvailable();
        if (writer == null) {
            writer = NoopClusterQuarantineWriter.INSTANCE;
        }
        ClusterThrottleStore throttleStore = clusterThrottleStoreProvider.getIfAvailable();
        if (throttleStore == null) {
            throttleStore = NoopClusterThrottleStore.INSTANCE;
        }
        return new CompositeEnforcementHandler(
            props.getBlockStatusCode(),
            props.getQuarantineDurationMs(),
            props.getThrottleRequestsPerSecond(),
            telemetry,
            maxKeys,
            throttleTtlMs,
            props.getEnforcementScope(),
            writer,
            throttleStore,
            props.getDistributed().getTenantId(),
            sentinelMetrics
        );
    }

    @Bean
    @ConditionalOnMissingBean(ClusterThrottleStore.class)
    public ClusterThrottleStore clusterThrottleStoreNoop() {
        return NoopClusterThrottleStore.INSTANCE;
    }

    @Bean
    @ConditionalOnProperty(name = "ai.sentinel.distributed.cluster-quarantine-read-enabled", havingValue = "true")
    @ConditionalOnMissingBean(ClusterQuarantineReader.class)
    public ClusterQuarantineReader noopClusterQuarantineReader() {
        return NoopClusterQuarantineReader.INSTANCE;
    }

    /**
     * Runs after the context is ready so distributed quarantine reader/writer beans are resolved.
     */
    @Bean
    @Conditional(OnDistributedQuarantineStatusNeededCondition.class)
    public ApplicationRunner distributedQuarantineStartupRunner(SentinelProperties props,
                                                                ObjectProvider<ClusterQuarantineReader> readerProvider,
                                                                ObjectProvider<ClusterQuarantineWriter> writerProvider) {
        return args -> {
            var d = props.getDistributed();
            String tenant = d.getTenantId() != null && !d.getTenantId().isBlank() ? d.getTenantId() : "default";
            if (d.isClusterQuarantineReadEnabled()) {
                var reader = readerProvider.getIfAvailable();
                String readerKind = reader == null
                    ? "none"
                    : (reader == NoopClusterQuarantineReader.INSTANCE ? "noop" : reader.getClass().getSimpleName());
                log.info(
                    "AI-Sentinel distributed quarantine read: distributed.enabled={}, clusterQuarantineRead=true, "
                        + "redis.enabled={}, reader={}, cache.enabled={}, tenantId={}",
                    d.isEnabled(),
                    d.getRedis().isEnabled(),
                    readerKind,
                    d.getCache().isEnabled(),
                    tenant);
            }
            if (d.isClusterQuarantineWriteEnabled()) {
                var w = writerProvider.getIfAvailable();
                String writerKind = w == null
                    ? "none"
                    : (w == NoopClusterQuarantineWriter.INSTANCE ? "noop" : w.getClass().getSimpleName());
                log.info(
                    "AI-Sentinel distributed quarantine write: distributed.enabled={}, clusterQuarantineWrite=true, "
                        + "redis.enabled={}, writer={}, tenantId={}",
                    d.isEnabled(),
                    d.getRedis().isEnabled(),
                    writerKind,
                    tenant);
            }
        };
    }

    @Bean
    @ConditionalOnBean({DistributedQuarantineStatus.class, MeterRegistry.class})
    public MeterBinder distributedQuarantineReaderDegradedGauge(DistributedQuarantineStatus status) {
        return registry -> registry.gauge("aisentinel.distributed.quarantine.degraded", status,
            s -> s.isRedisReaderDegraded() ? 1.0 : 0.0);
    }

    @Bean
    @ConditionalOnBean({DistributedQuarantineStatus.class, MeterRegistry.class})
    public MeterBinder distributedQuarantineWriterDegradedGauge(DistributedQuarantineStatus status) {
        return registry -> registry.gauge("aisentinel.distributed.quarantine.writer.degraded", status,
            s -> s.isRedisWriterDegraded() ? 1.0 : 0.0);
    }

    @Bean
    @ConditionalOnBean({DistributedThrottleStatus.class, MeterRegistry.class})
    public MeterBinder distributedThrottleDegradedGauge(DistributedThrottleStatus status) {
        return registry -> registry.gauge("aisentinel.distributed.throttle.degraded", status,
            s -> s.isRedisThrottleDegraded() ? 1.0 : 0.0);
    }

    @Bean
    @ConditionalOnProperty(name = "ai.sentinel.distributed.training-publish-enabled", havingValue = "true")
    public TrainingPublishStatus trainingPublishStatus() {
        return new TrainingPublishStatus();
    }

    /**
     * Jackson 2 mapper retained so published 0.5.0 {@link dev.aisentinel.autoconfigure.evaluation.RemoteEvaluationClient} constructors
     * and host applications that still inject {@link ObjectMapper} continue to resolve.
     * Internal AI-Sentinel JSON processing uses Jackson 3.
     */
    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper aiSentinelObjectMapper() {
        return new ObjectMapper()
            .findAndRegisterModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    private interface WireDefaults {
        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean sessionPresent();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean sessionNew();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean startupGraceActive();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean proceed();

        @com.fasterxml.jackson.annotation.JsonSetter(nulls = com.fasterxml.jackson.annotation.Nulls.AS_EMPTY)
        boolean humanReviewRecommended();
    }

    @Bean
    public JsonMapperBuilderCustomizer aiSentinelJackson3ContractCustomizer() {
        return builder -> builder
            .addMixIn(dev.aisentinel.core.contract.EvaluationRequest.class, WireDefaults.class)
            .addMixIn(dev.aisentinel.core.contract.EvaluationResponse.class, WireDefaults.class)
            .addMixIn(dev.aisentinel.core.contract.ContractRiskFactor.class, WireDefaults.class)
            .addMixIn(dev.aisentinel.core.contract.ContractSecurityAdvice.class, WireDefaults.class);
    }

    @Bean
    @ConditionalOnMissingBean(TrainingCandidateTransport.class)
    public TrainingCandidateTransport loggingTrainingCandidateTransport(ObjectProvider<ObjectMapper> objectMapperProvider) {
        // Signature retained for 0.5.0 compatibility; default export uses Jackson 3.
        return LoggingTrainingCandidateTransport.withJsonMapper(
            dev.aisentinel.autoconfigure.json.SentinelJsonMappers.defaults());
    }

    @Bean
    @ConditionalOnMissingBean(TrainingCandidatePublisher.class)
    public TrainingCandidatePublisher trainingCandidatePublisher(SentinelProperties props,
                                                                   SentinelMetrics sentinelMetrics,
                                                                   ObjectProvider<TrainingPublishStatus> trainingPublishStatusProvider,
                                                                   ObjectProvider<TrainingCandidateTransport> trainingCandidateTransportProvider) {
        if (!props.getDistributed().isTrainingPublishEnabled()) {
            return NoopTrainingCandidatePublisher.INSTANCE;
        }
        TrainingPublishStatus status = trainingPublishStatusProvider.getIfAvailable();
        if (status == null) {
            status = new TrainingPublishStatus();
        }
        TrainingCandidateTransport transport = trainingCandidateTransportProvider.getIfAvailable();
        if (transport == null) {
            transport = LoggingTrainingCandidateTransport.withJsonMapper(
                dev.aisentinel.autoconfigure.json.SentinelJsonMappers.defaults());
        }
        return new AsyncTrainingCandidatePublisher(props, sentinelMetrics, status, transport);
    }

    @Bean
    @ConditionalOnBean({TrainingPublishStatus.class, MeterRegistry.class})
    public MeterBinder trainingPublishDegradedGauge(TrainingPublishStatus status) {
        return registry -> registry.gauge("aisentinel.distributed.training.publish.degraded", status,
            s -> s.isDegraded() ? 1.0 : 0.0);
    }

    @Bean
    @Conditional(OnDistributedClusterThrottleEnabledCondition.class)
    public ApplicationRunner distributedClusterThrottleStartupRunner(SentinelProperties props,
                                                                     ObjectProvider<ClusterThrottleStore> throttleProvider) {
        return args -> {
            var t = throttleProvider.getIfAvailable();
            String kind = t == null
                ? "none"
                : (t == NoopClusterThrottleStore.INSTANCE ? "noop" : t.getClass().getSimpleName());
            log.info(
                "AI-Sentinel distributed cluster throttle: store={}, window={}, maxRequestsPerWindow={}, tenantId={}, lookupTimeout={}",
                kind,
                props.getDistributed().getClusterThrottleWindow(),
                props.getDistributed().getClusterThrottleMaxRequestsPerWindow(),
                props.getDistributed().getTenantId(),
                props.getDistributed().getRedis().getLookupTimeout());
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public EnforcementHandler enforcementHandler(CompositeEnforcementHandler enforcementHandlerImpl,
                                                 ObjectProvider<ClusterQuarantineReader> clusterQuarantineReaderProvider,
                                                 TelemetryEmitter telemetry,
                                                 SentinelProperties props) {
        EnforcementHandler delegate = enforcementHandlerImpl;
        if (props.getDistributed().isClusterQuarantineReadEnabled()) {
            ClusterQuarantineReader reader = clusterQuarantineReaderProvider.getIfAvailable();
            if (reader == null) {
                reader = NoopClusterQuarantineReader.INSTANCE;
            }
            delegate = new ClusterAwareEnforcementHandler(
                enforcementHandlerImpl,
                reader,
                props.getDistributed().getTenantId(),
                props.getEnforcementScope());
        }
        if (props.getMode() == SentinelProperties.Mode.MONITOR) {
            log.info("Sentinel running in MONITOR mode - no requests will be blocked");
            return new MonitorOnlyEnforcementHandler(delegate, telemetry);
        }
        return delegate;
    }

    @Bean
    @ConditionalOnMissingBean(TrustPolicyAdjuster.class)
    public TrustPolicyAdjuster trustPolicyAdjuster(SentinelProperties props) {
        SentinelProperties.TrustAwarePolicy tap = props.getIdentity().getTrustAwarePolicy();
        if (tap == null || !tap.isEnabled()) {
            return NoopTrustPolicyAdjuster.INSTANCE;
        }
        if (!props.getIdentity().isEnabled()) {
            log.warn(
                "ai.sentinel.identity.trust-aware-policy.enabled=true but ai.sentinel.identity.enabled=false; "
                    + "trust-aware policy has no effect until identity is enabled (no IdentityContext on requests).");
        }
        Set<String> methodUpper = Set.of();
        if (tap.getHttpMethods() != null && !tap.getHttpMethods().isEmpty()) {
            methodUpper = new HashSet<>();
            for (String m : tap.getHttpMethods()) {
                if (m != null && !m.isBlank()) {
                    methodUpper.add(m.trim().toUpperCase(Locale.ROOT));
                }
            }
        }
        TrustPolicyConfig cfg = new TrustPolicyConfig(
            true,
            tap.isAuthenticatedOnly(),
            tap.getProtectedEndpointPatterns() != null ? tap.getProtectedEndpointPatterns() : List.of(),
            methodUpper,
            tap.getTrustNoEffectMinimum(),
            tap.getTrustMediumBandMinimum(),
            tap.getTrustLowBandMinimum(),
            tap.isDenyOnCriticalTrustEnabled(),
            tap.isRequireMinRiskForTrustDeny(),
            tap.getMinRiskScoreForTrustDeny()
        );
        return new DefaultTrustPolicyAdjuster(cfg);
    }

    @Bean
    @ConditionalOnMissingBean
    public RequestRiskFusion requestRiskFusion(SentinelProperties props) {
        var fusion = props.getIdentity().getFusion();
        if (fusion.isEnabled() && !props.getIdentity().isEnabled()) {
            log.warn(
                "ai.sentinel.identity.fusion.enabled=true but ai.sentinel.identity.enabled=false; "
                    + "fusion has no effect until identity is enabled (no IdentityContext on requests).");
        }
        if (!fusion.isEnabled()) {
            return NoopRequestRiskFusion.INSTANCE;
        }
        return new DeterministicRequestRiskFusion(fusion.getStrength());
    }

    @Bean
    @ConditionalOnMissingBean
    public LastDecisionExplanation lastDecisionExplanation() {
        return new LastDecisionExplanation();
    }

    @Bean
    @ConditionalOnMissingBean
    public SentinelPipeline sentinelPipeline(FeatureExtractor featureExtractor,
                                             CompositeScorer compositeScorer,
                                             PolicyEngine policyEngine,
                                             EnforcementHandler enforcementHandler,
                                             TelemetryEmitter telemetry,
                                             StartupGrace sentinelStartupGrace,
                                             SentinelMetrics sentinelMetrics,
                                             TrainingCandidatePublisher trainingCandidatePublisher,
                                             SentinelProperties props,
                                             BaselineLifecycle baselineLifecycle,
                                             LastDecisionExplanation lastDecisionExplanation,
                                             ObjectProvider<IdentityContextResolver> identityContextResolverProvider,
                                             ObjectProvider<TrustEvaluator> trustEvaluatorProvider,
                                             ObjectProvider<TrustPolicyAdjuster> trustPolicyAdjusterProvider,
                                             ObjectProvider<IdentityResponseHook> identityResponseHookProvider,
                                             RequestRiskFusion requestRiskFusion,
                                             ObjectProvider<PilotObservationRecorder> pilotObservationRecorderProvider) {
        log.info("Sentinel pipeline configured (mode={})", props.getMode());
        String nodeId = props.getDistributed().getTrainingPublisherNodeId();
        if (nodeId == null) {
            nodeId = "";
        }
        IdentityContextResolver identityContextResolver = identityContextResolverProvider.getIfAvailable();
        if (identityContextResolver == null) {
            identityContextResolver = NoopIdentityContextResolver.INSTANCE;
        }
        TrustEvaluator trustEvaluator = trustEvaluatorProvider.getIfAvailable();
        if (trustEvaluator == null) {
            trustEvaluator = NoopTrustEvaluator.INSTANCE;
        }
        TrustPolicyAdjuster trustPolicyAdjuster = trustPolicyAdjusterProvider.getIfAvailable();
        if (trustPolicyAdjuster == null) {
            trustPolicyAdjuster = NoopTrustPolicyAdjuster.INSTANCE;
        }
        IdentityResponseHook identityResponseHook = identityResponseHookProvider.getIfAvailable();
        if (identityResponseHook == null) {
            identityResponseHook = NoopIdentityResponseHook.INSTANCE;
        }
        PilotObservationRecorder pilotRecorder = pilotObservationRecorderProvider.getIfAvailable();
        if (pilotRecorder == null) {
            pilotRecorder = NoopPilotObservationRecorder.INSTANCE;
        }
        return new SentinelPipeline(
            featureExtractor,
            compositeScorer,
            compositeScorer,
            policyEngine,
            enforcementHandler,
            telemetry,
            sentinelStartupGrace,
            sentinelMetrics,
            trainingCandidatePublisher,
            props.getEnforcementScope(),
            props.getDistributed().getTenantId(),
            nodeId,
            props.getMode().name(),
            identityContextResolver,
            trustEvaluator,
            trustPolicyAdjuster,
            identityResponseHook,
            requestRiskFusion,
            props.getWarmupAction(),
            new ConfigurableBaselineUpdatePolicy(
                props.getStatistical().getBaselineUpdatePolicy(),
                props.getStatistical().getBaselineUpdateScoreThreshold()),
            baselineLifecycle,
            lastDecisionExplanation,
            ShadowScoringExecutor.disabled(),
            pilotRecorder
        );
    }

    /**
     * Source/binary compatibility overload for callers compiled against the
     * pre-pilot auto-configuration method signature. Spring Boot uses the
     * {@code @Bean} overload above; this method always supplies the no-op pilot
     * recorder and does not create a second bean definition.
     */
    public SentinelPipeline sentinelPipeline(FeatureExtractor featureExtractor,
                                             CompositeScorer compositeScorer,
                                             PolicyEngine policyEngine,
                                             EnforcementHandler enforcementHandler,
                                             TelemetryEmitter telemetry,
                                             StartupGrace sentinelStartupGrace,
                                             SentinelMetrics sentinelMetrics,
                                             TrainingCandidatePublisher trainingCandidatePublisher,
                                             SentinelProperties props,
                                             BaselineLifecycle baselineLifecycle,
                                             LastDecisionExplanation lastDecisionExplanation,
                                             ObjectProvider<IdentityContextResolver> identityContextResolverProvider,
                                             ObjectProvider<TrustEvaluator> trustEvaluatorProvider,
                                             ObjectProvider<TrustPolicyAdjuster> trustPolicyAdjusterProvider,
                                             ObjectProvider<IdentityResponseHook> identityResponseHookProvider,
                                             RequestRiskFusion requestRiskFusion) {
        log.info("Sentinel pipeline configured (mode={})", props.getMode());
        String nodeId = props.getDistributed().getTrainingPublisherNodeId();
        if (nodeId == null) {
            nodeId = "";
        }
        IdentityContextResolver identityContextResolver = identityContextResolverProvider.getIfAvailable();
        if (identityContextResolver == null) {
            identityContextResolver = NoopIdentityContextResolver.INSTANCE;
        }
        TrustEvaluator trustEvaluator = trustEvaluatorProvider.getIfAvailable();
        if (trustEvaluator == null) {
            trustEvaluator = NoopTrustEvaluator.INSTANCE;
        }
        TrustPolicyAdjuster trustPolicyAdjuster = trustPolicyAdjusterProvider.getIfAvailable();
        if (trustPolicyAdjuster == null) {
            trustPolicyAdjuster = NoopTrustPolicyAdjuster.INSTANCE;
        }
        IdentityResponseHook identityResponseHook = identityResponseHookProvider.getIfAvailable();
        if (identityResponseHook == null) {
            identityResponseHook = NoopIdentityResponseHook.INSTANCE;
        }
        return new SentinelPipeline(
            featureExtractor,
            compositeScorer,
            compositeScorer,
            policyEngine,
            enforcementHandler,
            telemetry,
            sentinelStartupGrace,
            sentinelMetrics,
            trainingCandidatePublisher,
            props.getEnforcementScope(),
            props.getDistributed().getTenantId(),
            nodeId,
            props.getMode().name(),
            identityContextResolver,
            trustEvaluator,
            trustPolicyAdjuster,
            identityResponseHook,
            requestRiskFusion,
            props.getWarmupAction(),
            new ConfigurableBaselineUpdatePolicy(
                props.getStatistical().getBaselineUpdatePolicy(),
                props.getStatistical().getBaselineUpdateScoreThreshold()),
            baselineLifecycle,
            lastDecisionExplanation,
            ShadowScoringExecutor.disabled(),
            NoopPilotObservationRecorder.INSTANCE
        );
    }

    @Bean
    @ConditionalOnMissingBean(name = "sentinelFilterRegistration")
    public FilterRegistrationBean<SentinelFilter> sentinelFilterRegistration(SentinelPipeline pipeline,
                                                                             SentinelProperties props,
                                                                             SentinelMetrics sentinelMetrics) {
        FilterRegistrationBean<SentinelFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SentinelFilter(pipeline, props, sentinelMetrics));
        registration.setOrder(props.getFilterOrder());
        registration.setName("aiSentinelFilter");
        registration.addUrlPatterns("/*");
        return registration;
    }
}
