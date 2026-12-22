# ai-sentinel-spring-boot-starter

Spring Boot integration for AI-Sentinel: **`SentinelFilter`**, **`SentinelAutoConfiguration`**,
**`SentinelProperties`** (`ai.sentinel.*`), servlet adapters (`ServletHttpRequestView`, `ServletEnforcementResponse`),
actuator **`/actuator/sentinel`**, Micrometer metrics, and optional Redis / Kafka / filesystem model-registry beans.

Depends on **`ai-sentinel-core`**. Custom beans replace defaults via `@ConditionalOnMissingBean`.

**Release packaging:** `0.6.0` for Java 21 and Spring Boot 4.2.x. This version is not yet published to Maven Central. Run `mvn clean install` from the repository root before using the [starter dependency](../README.md#quick-start). Spring Boot 3 users should remain on published **0.5.0** until [migration](../docs/migration.md). Default `ai.sentinel.mode` is **`MONITOR`**; set **`ENFORCE`** only after operator validation — see [`docs/deployment.md`](../docs/deployment.md).

Candidate scorer validation/loading/evaluation/shadow/lifecycle types live in **`ai-sentinel-core`** and are packaged from **0.4.0** onward (**0.5.0** includes them plus the Evaluation Kit). Ordinary starter usage does **not** require configuring a candidate scorer, shadow scoring, or lifecycle governance. Lifecycle promotion does not rewire the starter's authoritative scorer (`PROMOTED != PRODUCTION DEPLOYED`).

Kafka export is opt-in. Supply Spring Kafka and a host `KafkaTemplate<String, String>` using string serializers; without a template the default transport logs instead. Jackson 3 encodes the event before submission. The completion timeout does not bound synchronous producer metadata or buffer waits; configure `max.block.ms` on the host producer. An interrupted or timed-out send may still deliver. No replay or exactly-once guarantee is provided.

**Next:** [Root README](../README.md) · [Configuration](../docs/configuration.md) · [Migration](../docs/migration.md) · [Architecture](../ARCHITECTURE.md) · [Candidate contracts](../docs/contracts/SCORER_ARTIFACT.md)
