package dev.aisentinel.autoconfigure.identity.trust;

import dev.aisentinel.autoconfigure.config.SentinelProperties;
import dev.aisentinel.autoconfigure.json.SentinelJsonMappers;
import dev.aisentinel.core.identity.trust.BehavioralBaselineEntry;
import dev.aisentinel.core.identity.trust.IdentityBehavioralBaselineStore;
import dev.aisentinel.core.metrics.SentinelMetrics;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stored-state compatibility for identity trust baseline JSON written by 0.5.0
 * (Jackson 2 / Redis {@code cjson}) and read by the 0.6.0 Jackson 3 reader.
 */
class RedisBehavioralBaselineJsonCompatibilityTest {

    @Test
    void jackson2NonNullPayloadRemainsReadable() {
        assertReadable(
            "{\"lastSeenMs\":1700000000123,\"observationCount\":7,\"lastEndpoint\":\"/api/pay\","
                + "\"lastHeaderFingerprintHash\":-9223372036854775807,\"lastIpBucket\":42}",
            1_700_000_000_123L, 7L, "/api/pay", -9223372036854775807L, 42);
    }

    @Test
    void redisCjsonPayloadRemainsReadable() {
        assertReadable(
            "{\"observationCount\":3,\"lastSeenMs\":1700000000999,\"lastEndpoint\":\"/v1/x\","
                + "\"lastHeaderFingerprintHash\":99,\"lastIpBucket\":-2147483648}",
            1_700_000_000_999L, 3L, "/v1/x", 99L, Integer.MIN_VALUE);
    }

    @Test
    void missingOptionalFieldsKeepEstablishedDefaults() {
        assertReadable(
            "{\"lastSeenMs\":50,\"observationCount\":1}",
            50L, 1L, "", 0L, Integer.MIN_VALUE);
    }

    @Test
    void nullOptionalFieldsKeepJackson2PrimitiveDefaults() {
        assertReadable(
            "{\"lastSeenMs\":50,\"observationCount\":1,\"lastEndpoint\":null,"
                + "\"lastHeaderFingerprintHash\":null,\"lastIpBucket\":null}",
            50L, 1L, "", 0L, 0);
    }

    @Test
    void storeUpdatePreservesFieldNamesAndNumericPrecision() throws Exception {
        ConcurrentHashMap<String, String> backing = new ConcurrentHashMap<>();
        SentinelProperties props = new SentinelProperties();
        props.getIdentity().getTrust().getDistributed().setEnabled(true);
        props.getIdentity().getTrust().getDistributed().setKeyPrefix("compat:");
        String logical = "p:compat";
        String rkey = RedisFailOpenBehavioralBaselineStore.redisKey("compat:", logical);
        backing.put(rkey,
            "{\"lastSeenMs\":9007199254740991,\"observationCount\":4,\"lastEndpoint\":\"/old\","
                + "\"lastHeaderFingerprintHash\":1234567890123,\"lastIpBucket\":7}");

        StringRedisTemplate tpl = templateReturning(backing);
        RedisFailOpenBehavioralBaselineStore store = new RedisFailOpenBehavioralBaselineStore(
            tpl,
            new IdentityBehavioralBaselineStore(Duration.ofHours(1), 100),
            props,
            SentinelMetrics.NOOP);
        try {
            BehavioralBaselineEntry previous =
                store.updateAndGetPrevious(logical, "/new", 8L, 9, 1_700_000_000_555L);
            assertThat(previous).isNotNull();
            assertThat(previous.lastSeenMs).isEqualTo(9_007_199_254_740_991L);
            assertThat(previous.observationCount).isEqualTo(4L);
            assertThat(previous.lastEndpoint).isEqualTo("/old");
            assertThat(previous.lastHeaderFingerprintHash).isEqualTo(1_234_567_890_123L);
            assertThat(previous.lastIpBucket).isEqualTo(7);

            JsonNode updated = SentinelJsonMappers.nonNull().readTree(backing.get(rkey));
            assertThat(updated.get("lastSeenMs").asLong()).isEqualTo(1_700_000_000_555L);
            assertThat(updated.get("observationCount").asLong()).isEqualTo(5L);
            assertThat(updated.get("lastEndpoint").asText()).isEqualTo("/new");
            assertThat(updated.get("lastHeaderFingerprintHash").asLong()).isEqualTo(8L);
            assertThat(updated.get("lastIpBucket").asInt()).isEqualTo(9);
            assertThat(updated.propertyNames()).containsExactlyInAnyOrder(
                "lastSeenMs", "observationCount", "lastEndpoint",
                "lastHeaderFingerprintHash", "lastIpBucket");
        } finally {
            store.destroy();
        }
    }

    private static void assertReadable(String json, long lastSeenMs, long observationCount,
                                       String lastEndpoint, long fingerprint, int ipBucket) {
        ConcurrentHashMap<String, String> backing = new ConcurrentHashMap<>();
        SentinelProperties props = new SentinelProperties();
        props.getIdentity().getTrust().getDistributed().setEnabled(true);
        props.getIdentity().getTrust().getDistributed().setKeyPrefix("compat:");
        String logical = "p:fixture";
        backing.put(RedisFailOpenBehavioralBaselineStore.redisKey("compat:", logical), json);

        RedisFailOpenBehavioralBaselineStore store = new RedisFailOpenBehavioralBaselineStore(
            templateReturning(backing),
            new IdentityBehavioralBaselineStore(Duration.ofHours(1), 100),
            props,
            SentinelMetrics.NOOP);
        try {
            BehavioralBaselineEntry previous =
                store.updateAndGetPrevious(logical, "/next", 1L, 2, 99L);
            assertThat(previous).isNotNull();
            assertThat(previous.lastSeenMs).isEqualTo(lastSeenMs);
            assertThat(previous.observationCount).isEqualTo(observationCount);
            assertThat(previous.lastEndpoint).isEqualTo(lastEndpoint);
            assertThat(previous.lastHeaderFingerprintHash).isEqualTo(fingerprint);
            assertThat(previous.lastIpBucket).isEqualTo(ipBucket);
        } finally {
            store.destroy();
        }
    }

    private static StringRedisTemplate templateReturning(ConcurrentHashMap<String, String> backing) {
        return new StringRedisTemplate() {
            @Override
            public void afterPropertiesSet() {
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T> T execute(RedisScript<T> script, List<String> keys, Object... args) {
                String rkey = keys.get(0);
                String previous = backing.get(rkey);
                String json = "{"
                    + "\"lastSeenMs\":" + args[1] + ","
                    + "\"observationCount\":" + (previous == null ? 1 : SentinelJsonMappers.nonNull()
                        .readTree(previous).path("observationCount").asLong(0L) + 1) + ","
                    + "\"lastEndpoint\":\"" + args[2] + "\","
                    + "\"lastHeaderFingerprintHash\":" + args[3] + ","
                    + "\"lastIpBucket\":" + args[4]
                    + "}";
                backing.put(rkey, json);
                return (T) (previous == null ? "" : previous);
            }
        };
    }
}
