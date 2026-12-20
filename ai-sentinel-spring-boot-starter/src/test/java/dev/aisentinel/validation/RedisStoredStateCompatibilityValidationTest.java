package dev.aisentinel.validation;

import dev.aisentinel.autoconfigure.config.SentinelProperties;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineKeyBuilder;
import dev.aisentinel.autoconfigure.distributed.DistributedQuarantineStatus;
import dev.aisentinel.autoconfigure.distributed.quarantine.RedisClusterQuarantineReader;
import dev.aisentinel.autoconfigure.identity.trust.RedisFailOpenBehavioralBaselineStore;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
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
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.awaitility.Awaitility.await;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Disposable-container proof that 0.5.0 Redis records remain readable and updatable
 * by the 0.6.0 Jackson 3 / Spring Data Redis stack. Uses synthetic fixtures only.
 */
class RedisStoredStateCompatibilityValidationTest {

    private static final String IMAGE = "redis:7.4.11-alpine";
    private static GenericContainer<?> redis;
    private static LettuceConnectionFactory factory;
    private static StringRedisTemplate template;

    @BeforeAll
    static void startRedis() {
        DockerTestSupport.assumeDockerAvailable("stored-state compatibility");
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
    void jackson3ReadsAndUpdatesV050TrustBaselineJson() {
        SentinelProperties props = trustProps();
        String logical = "p:v050";
        String rkey = trustRedisKey(
            props.getIdentity().getTrust().getDistributed().getKeyPrefix(), logical);
        template.opsForValue().set(rkey,
            "{\"lastSeenMs\":1700000000123,\"observationCount\":7,\"lastEndpoint\":\"/api/pay\","
                + "\"lastHeaderFingerprintHash\":99,\"lastIpBucket\":42}",
            Duration.ofMinutes(15));

        RedisFailOpenBehavioralBaselineStore store = new RedisFailOpenBehavioralBaselineStore(
            template,
            new IdentityBehavioralBaselineStore(Duration.ofHours(1), 100),
            props,
            SentinelMetrics.NOOP);
        try {
            BehavioralBaselineEntry previous =
                store.updateAndGetPrevious(logical, "/api/next", 11L, 3, 1_700_000_000_777L);
            assertThat(previous).isNotNull();
            assertThat(previous.lastSeenMs).isEqualTo(1_700_000_000_123L);
            assertThat(previous.observationCount).isEqualTo(7L);
            assertThat(previous.lastEndpoint).isEqualTo("/api/pay");
            assertThat(previous.lastHeaderFingerprintHash).isEqualTo(99L);
            assertThat(previous.lastIpBucket).isEqualTo(42);

            JsonNode updated = SentinelJsonMappers.nonNull().readTree(template.opsForValue().get(rkey));
            assertThat(updated.get("observationCount").asLong()).isEqualTo(8L);
            assertThat(updated.get("lastEndpoint").asText()).isEqualTo("/api/next");
            assertThat(updated.get("lastSeenMs").asLong()).isEqualTo(1_700_000_000_777L);
            Long ttl = template.getExpire(rkey, TimeUnit.MILLISECONDS);
            assertThat(ttl).isNotNull().isPositive();
        } finally {
            store.destroy();
        }
    }

    @Test
    void quarantineUntilDecimalStringRemainsReadable() {
        SentinelProperties props = new SentinelProperties();
        props.getDistributed().setEnabled(true);
        props.getDistributed().setClusterQuarantineReadEnabled(true);
        props.getDistributed().getRedis().setEnabled(true);
        props.getDistributed().getRedis().setLookupTimeout(Duration.ofSeconds(2));
        props.getDistributed().getCache().setEnabled(false);
        String key = DistributedQuarantineKeyBuilder.redisKey("aisentinel", "compat-tenant", "id|/x");
        long until = System.currentTimeMillis() + 120_000L;
        template.opsForValue().set(key, Long.toString(until), Duration.ofMinutes(2));

        RedisClusterQuarantineReader reader = new RedisClusterQuarantineReader(
            template, props, SentinelMetrics.NOOP, new DistributedQuarantineStatus());
        try {
            assertThat(reader.quarantineUntil("compat-tenant", "id|/x")).hasValue(until);
        } finally {
            reader.destroy();
        }
    }

    @Test
    void missingOptionalTrustFieldsRemainReadable() {
        SentinelProperties props = trustProps();
        String logical = "p:sparse";
        String rkey = trustRedisKey(
            props.getIdentity().getTrust().getDistributed().getKeyPrefix(), logical);
        template.opsForValue().set(rkey, "{\"lastSeenMs\":50,\"observationCount\":1}", Duration.ofMinutes(5));

        RedisFailOpenBehavioralBaselineStore store = new RedisFailOpenBehavioralBaselineStore(
            template,
            new IdentityBehavioralBaselineStore(Duration.ofHours(1), 100),
            props,
            SentinelMetrics.NOOP);
        try {
            BehavioralBaselineEntry previous = store.updateAndGetPrevious(logical, "/x", 1L, 2, 60L);
            assertThat(previous).isNotNull();
            assertThat(previous.observationCount).isEqualTo(1L);
            assertThat(previous.lastEndpoint).isEqualTo("");
            assertThat(previous.lastIpBucket).isEqualTo(Integer.MIN_VALUE);
        } finally {
            store.destroy();
        }
    }

    @Test
    void sameStoreResumesSharedWritesAfterRedisPause() {
        SentinelProperties props = trustProps();
        props.getIdentity().getTrust().getDistributed().setCommandTimeout(Duration.ofMillis(500));
        AtomicInteger fallbacks = new AtomicInteger();
        var metrics = new SentinelMetrics() {
            @Override
            public void recordTrustBaselineRedisFallback() {
                fallbacks.incrementAndGet();
            }
        };
        var store = new RedisFailOpenBehavioralBaselineStore(template,
            new IdentityBehavioralBaselineStore(Duration.ofMinutes(5), 100), props, metrics);
        var docker = redis.getDockerClient();
        String key = trustRedisKey("compat:trust:", "recovery");
        try {
            store.updateAndGetPrevious("recovery", "/before", Integer.MIN_VALUE, 1, 1700000000000L);
            assertThat(template.opsForValue().get(key)).contains("/before");
            docker.pauseContainerCmd(redis.getContainerId()).exec();
            try {
                store.updateAndGetPrevious("outage", "/first", 1, 1, 1700000000001L);
                var local = store.updateAndGetPrevious("outage", "/second", 1, 1, 1700000000002L);
                assertThat(local.lastEndpoint).isEqualTo("/first");
                assertThat(fallbacks.get()).isEqualTo(2);
            } finally {
                docker.unpauseContainerCmd(redis.getContainerId()).exec();
            }
            var prior = store.updateAndGetPrevious("recovery", "/after", 1, 1, 1700000000003L);
            assertThat(prior.lastHeaderFingerprintHash).isEqualTo(Integer.MIN_VALUE);
            assertThat(prior.lastEndpoint).isEqualTo("/before");
            await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(template.opsForValue().get(key)).contains("/after"));
            assertThat(fallbacks.get()).isEqualTo(2);
        } finally {
            store.destroy();
        }
    }

    private static SentinelProperties trustProps() {
        SentinelProperties props = new SentinelProperties();
        props.getIdentity().getTrust().getDistributed().setEnabled(true);
        props.getIdentity().getTrust().getDistributed().setKeyPrefix("compat:trust:");
        props.getIdentity().getTrust().getDistributed().setCommandTimeout(Duration.ofSeconds(2));
        return props;
    }

    private static String trustRedisKey(String prefix, String logicalKey) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(logicalKey.getBytes(StandardCharsets.UTF_8));
            return prefix + HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
