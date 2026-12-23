# AI-Sentinel v0.6.0 — Platform Upgrades and Maintenance

Published 2026-12-21. Tag [`v0.6.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0). GitHub Release: [AI-Sentinel v0.6.0 — Platform Upgrades and Maintenance](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0).

## Release overview

AI-Sentinel 0.6.0 modernises the supported application platform and strengthens integration reliability without changing detection methodology or runtime decision semantics. The release covers Java 21, Spring Boot 4, Jackson 3, optional Redis and Kafka integrations, and the .NET 10 reference client.

## Major platform upgrades

- Java **21** retained.
- Spring Boot **3.2.5 → 4.2.1**, with Boot-managed Spring Framework **7.1.1** and Spring Security **7.2.1**.
- Spring MVC uses Boot 4 `spring-boot-starter-webmvc`.
- Jackson **3.1.9** is the Boot 4 JSON stack and the internal AI-Sentinel JSON implementation. Jackson 2 remains present for the published 0.5.0 `RemoteEvaluationClient` constructor and other published `ObjectMapper` constructors.
- Redis integration stays Spring Data Redis over Lettuce. Connection settings remain `spring.data.redis.*`. Test images are pinned to `redis:7.4.11-alpine`; Redis 8.4 is compatibility-tested. Existing 0.5.0 Redis trust JSON remains readable. Redis stays optional, including identity trust without Redis classes on the consumer classpath.
- Kafka training export remains optional. Event serialization uses Jackson 3 while preserving the existing schema.
- ASP.NET Core reference client **.NET 8 → .NET 10** (`net10.0`, SDK `10.0.405`).

Spring Boot 3 applications cannot consume the 0.6.0 starter. Stay on published **0.5.0** until the host application can move to Spring Boot 4.2.x. No second Boot 3 starter is shipped.

## Spring Boot 4 migration

The 0.6.0 starter is Boot 4 native. Auto-configuration, servlet filter registration, configuration metadata, Actuator and Micrometer integration were updated for Framework 7. Library default mode remains `MONITOR`. The demo application still uses `ENFORCE` for demonstration only.

## Jackson 3 migration

Internal JSON processing in the starter, trainer and benchmark uses Jackson 3. Remote evaluation wire compatibility is preserved for the evaluation DTOs, including omitted booleans and additive unknown fields. Host application mapper configuration remains isolated from AI-Sentinel defaults.

## Redis integration and reliability

Redis remains optional. Applications without Redis keep in-memory quarantine, throttle and identity-trust state. Existing 0.5.0 stored state remains readable. Caller-side Redis timeouts bound waiting, not underlying Lettuce I/O. Redis Cluster, HA and rolling-upgrade guarantees are not claimed.

## Kafka compatibility

Live broker tests cover publication, independent consumption and same-producer recovery. Broker unavailability degrades training export rather than changing scoring or enforcement. Exactly-once delivery is not claimed.

## .NET 10 migration

The ASP.NET Core reference client targets `net10.0`. The remote evaluation JSON contract is unchanged. Live interoperability covers successful evaluation, unavailable evaluator handling and read-timeout behaviour.

## Build and testing improvements

- CI requires Redis and Kafka Docker suites to execute nonzero tests.
- API compatibility compares published 0.5.0 artifacts.
- Evaluation Kit contracts, historical detection baseline and Level-1 reproduction remain release gates.
- Library JARs remain byte-reproducible under the documented JDK 21 toolchain when `project.build.outputTimestamp` is unchanged.

## Compatibility implications

- Default statistical scoring, features, learning policy, thresholds, risk-to-action mapping, MONITOR default and ENFORCE opt-in are unchanged.
- japicmp against published Maven Central **0.5.0** reported PATCH for `ai-sentinel-core` and MINOR for `ai-sentinel-spring-boot-starter`. The starter result is additive Jackson 3 factories and the optional in-memory identity-trust bean used when Spring Data Redis is absent.
- Java API compatibility does not extend Spring Boot 3 runtime support to 0.6.0.
- `ai-sentinel-core` remains free of Spring runtime dependencies.

## Upgrade instructions

See [`docs/migration.md`](../../migration.md).

1. Spring Boot 3 users remain on 0.5.0.
2. Spring Boot 4.2.x users adopt the published 0.6.0 starter and Java 21.
3. .NET client users move to the .NET 10 SDK.
4. Start with `MONITOR`.
5. Do not rewrite frozen historical evaluation or performance evidence.

Maven coordinates:

```xml
<dependency>
    <groupId>dev.aisentinel</groupId>
    <artifactId>ai-sentinel-spring-boot-starter</artifactId>
    <version>0.6.0</version>
</dependency>
```

## Verification summary

Release packaging verification is recorded in the [acceptance ledger](READINESS.md). Historical detection counts remain restricted reference-corpus results, not operational efficacy.

Library verification on this release line included clean Java reactor tests, .NET 10 tests, live Java/.NET interoperability, Redis 7 and Redis 8 checks, live Kafka publication, japicmp against 0.5.0, 108 evaluation contract checks, detection baseline MATCH and Level-1 reproduction.

**Precedence:** these notes record the published 0.6.0 release. References to later work remain historically accurate for performance-baseline expansion, which is still allocated to v0.7.0. Current later-release themes are governed by [`docs/ROADMAP.md`](../../ROADMAP.md).

## Known limitations

- Redis Cluster, HA and rolling-deployment support are not claimed.
- Full new performance baseline expansion remains scheduled for v0.7.0. Targeted local comparisons are not production SLAs.
- The demo application YAML still defaults to `ENFORCE` for demonstration; library default and operator guidance remain `MONITOR`.
- Repository tests and synthetic evaluations do not establish production detection efficacy or ENFORCE readiness.

## Documentation

- [README](../../../README.md)
- [Migration guide](../../migration.md)
- [Configuration](../../configuration.md)
- [Deployment](../../deployment.md)
- [Changelog](../../../CHANGELOG.md)
- [Release procedure](../../../RELEASING.md)
- [Maven Central starter](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.6.0)
- [GitHub Release](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0)

## Out of scope

No new ML models, dataset adapters, research-derived scoring defaults, feature-schema version change or enforcement capability. MONITOR remains the operational starting point.
