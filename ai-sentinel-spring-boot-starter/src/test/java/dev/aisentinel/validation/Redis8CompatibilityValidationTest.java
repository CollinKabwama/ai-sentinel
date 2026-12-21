package dev.aisentinel.validation;

import dev.aisentinel.autoconfigure.config.SentinelProperties;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineKeyBuilder;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineStatus;
import dev.aisentinel.autoconfigure.distributed.DistributedThrottleStatus;
import dev.aisentinel.autoconfigure.distributed.quarantine.RedisClusterQuarantineReader;
import dev.aisentinel.autoconfigure.distributed.quarantine.RedisClusterQuarantineWriter;
import dev.aisentinel.autoconfigure.distributed.throttle.RedisClusterThrottleStore;
import dev.aisentinel.autoconfigure.identity.trust.RedisFailOpenBehavioralBaselineStore;
import dev.aisentinel.core.identity.trust.BehavioralBaselineEntry;
import dev.aisentinel.core.identity.trust.IdentityBehavioralBaselineStore;
import dev.aisentinel.core.metrics.SentinelMetrics;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compatibility probe against Redis 8.x. This does not raise the supported
 * Redis server baseline; 7.4.11 remains the pinned test/runtime image.
 */
class Redis8CompatibilityValidationTest {

    private static final String IMAGE = "redis:8.4.10-alpine";
    private static GenericContainer<?> redis;
    private static LettuceConnectionFactory factory;
    private static StringRedisTemplate template;

    @BeforeAll
    static void startRedis() {
        DockerTestSupport.assumeDockerAvailable("Redis 8 compatibility");
        try {
            redis = new GenericContainer<>(DockerImageName.parse(IMAGE)).withExposedPorts(6379);
            redis.start();
            RedisStandaloneConfiguration cfg = new RedisStandaloneConfiguration(redis.getHost(), redis.getMappedPort(6379));
            LettuceClientConfiguration client = LettuceClientConfiguration.builder()
                .commandTimeout(Duration.ofSeconds(3))
                .build();
            factory = new LettuceConnectionFactory(cfg, client);
            factory.afterPropertiesSet();
            template = new StringRedisTemplate();
            template.setConnectionFactory(factory);
            template.afterPropertiesSet();
        } catch (Exception e) {
            DockerTestSupport.failOrSkip("Docker Redis unavailable (" + IMAGE + ")", e);
        }
    }

    @AfterAll
    static void stopRedis() {
        if (factory != null) {
            factory.destroy();
        }
        if (redis != null) {
            redis.stop();
        }
    }

    @Test
    void trustQuarantineAndThrottleWorkOnRedis8() throws Exception {
        SentinelProperties trustProps = new SentinelProperties();
        trustProps.getIdentity().getTrust().getDistributed().setEnabled(true);
        trustProps.getIdentity().getTrust().getDistributed().setKeyPrefix("r8:trust:");
        trustProps.getIdentity().getTrust().getDistributed().setCommandTimeout(Duration.ofSeconds(2));
        RedisFailOpenBehavioralBaselineStore store = new RedisFailOpenBehavioralBaselineStore(
            template,
            new IdentityBehavioralBaselineStore(Duration.ofHours(1), 100),
            trustProps,
            SentinelMetrics.NOOP);
        try {
            assertThat(store.updateAndGetPrevious("p:r8", "/a", 1L, 2, 10L)).isNull();
            BehavioralBaselineEntry second = store.updateAndGetPrevious("p:r8", "/b", 3L, 4, 11L);
            assertThat(second).isNotNull();
            assertThat(second.observationCount).isEqualTo(1L);
            assertThat(second.lastEndpoint).isEqualTo("/a");
        } finally {
            store.destroy();
        }

        SentinelProperties quarantineProps = new SentinelProperties();
        quarantineProps.getDistributed().setEnabled(true);
        quarantineProps.getDistributed().setClusterQuarantineReadEnabled(true);
        quarantineProps.getDistributed().setClusterQuarantineWriteEnabled(true);
        quarantineProps.getDistributed().getRedis().setEnabled(true);
        quarantineProps.getDistributed().getRedis().setLookupTimeout(Duration.ofSeconds(2));
        quarantineProps.getDistributed().getCache().setEnabled(false);
        RedisClusterQuarantineWriter writer = new RedisClusterQuarantineWriter(
            template, quarantineProps, SentinelMetrics.NOOP, new DistributedQuarantineStatus());
        RedisClusterQuarantineReader reader = new RedisClusterQuarantineReader(
            template, quarantineProps, SentinelMetrics.NOOP, new DistributedQuarantineStatus());
        try {
            long until = System.currentTimeMillis() + 60_000L;
            writer.publishQuarantine("r8-tenant", "id|/e", until);
            long deadline = System.currentTimeMillis() + 5_000L;
            String key = DistributedQuarantineKeyBuilder.redisKey("aisentinel", "r8-tenant", "id|/e");
            while (template.opsForValue().get(key) == null && System.currentTimeMillis() < deadline) {
                Thread.sleep(50);
            }
            assertThat(reader.quarantineUntil("r8-tenant", "id|/e")).hasValue(until);
        } finally {
            writer.destroy();
            reader.destroy();
        }

        SentinelProperties throttleProps = new SentinelProperties();
        throttleProps.getDistributed().setEnabled(true);
        throttleProps.getDistributed().setClusterThrottleEnabled(true);
        throttleProps.getDistributed().setClusterThrottleWindow(Duration.ofSeconds(30));
        throttleProps.getDistributed().setClusterThrottleMaxRequestsPerWindow(1);
        throttleProps.getDistributed().setClusterThrottleTimeout(Duration.ofSeconds(2));
        throttleProps.getDistributed().getRedis().setEnabled(true);
        RedisClusterThrottleStore throttle = new RedisClusterThrottleStore(
            template, throttleProps, SentinelMetrics.NOOP, new DistributedThrottleStatus());
        try {
            assertThat(throttle.tryAcquire("r8-tenant", "id|/e")).isTrue();
            assertThat(throttle.tryAcquire("r8-tenant", "id|/e")).isFalse();
        } finally {
            throttle.destroy();
        }
    }
}
