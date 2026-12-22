# AI-Sentinel 0.6.0 — draft release notes

**Release candidate — not published.** These notes describe verified candidate work on `0.6.0-SNAPSHOT`. Official publication still requires maintainer approval. Do not treat this draft as a GitHub Release announcement.

## Release theme

Platform Upgrades and Maintenance: supported Java/Spring and .NET integrations, related dependency/build maintenance, Redis/Docker verification and compatibility evidence. The agreed roadmap incorporates the formerly proposed v0.5.1 maintenance work into this release.

## Platform upgrades

- Java **21** retained.
- Spring Boot **3.2.5 → 4.2.1**, with Boot-managed Spring Framework **7.1.1** and Spring Security **7.2.1**.
- Spring MVC uses Boot 4 `spring-boot-starter-webmvc`. Jackson 3 is the Boot 4 JSON stack and the internal AI-Sentinel JSON implementation; Jackson 2 remains explicitly present for the public 0.5.0 `RemoteEvaluationClient` constructor and other published `ObjectMapper` constructors.
- Redis integration stays Spring Data Redis over Lettuce. Connection settings remain `spring.data.redis.*`. Test images are pinned to `redis:7.4.11-alpine`; Redis 8.4 is compatibility-tested. Existing 0.5.0 Redis trust JSON remains readable. Redis stays optional, including identity trust without Redis classes on the consumer classpath.
- ASP.NET Core reference client **.NET 8 → .NET 10** (`net10.0`, SDK `10.0.405`).
- CI uses current checkout/setup-java/setup-dotnet/upload-artifact action majors.

Spring Boot 3 applications cannot consume the 0.6.0 starter. Stay on published **0.5.0** until the host application can move to Spring Boot 4.2.x. No second Boot 3 starter is shipped.

## Compatibility

- Default statistical scoring, features, learning policy, thresholds, risk-to-action mapping, MONITOR default and ENFORCE opt-in are unchanged.
- japicmp against published Maven Central **0.5.0** reported PATCH for `ai-sentinel-core` and MINOR for `ai-sentinel-spring-boot-starter`. The starter result is additive Jackson 3 factories and the optional in-memory identity-trust bean used when Spring Data Redis is absent.
- Remote JSON fixtures, including omitted booleans and additive unknown fields, remain accepted. Jackson 3 compatibility is scoped to the evaluation DTOs, not unrelated application payloads.
- `ai-sentinel-core` remains free of Spring runtime dependencies.
- The starter JAR includes Spring Boot configuration metadata for `ai.sentinel.*`.
- Spring Boot 3 is not a supported integration target for v0.6.0. This release ships one Boot 4 starter.

## Reliability improvements

- CI requires Redis/Docker suites to execute nonzero tests. A skipped or empty infrastructure suite is not a pass.
- Live Java/.NET interoperability tests must actually run against a local Java service. Missing service URL skips are rejected in CI.
- Redis caller timeout still returns promptly; underlying Lettuce I/O is not cancelled, matching the existing documented contract.

## Maintenance fixes

- Restored the public `SentinelMetrics` auto-configuration return type after the Boot 4 metrics package move.
- Ordered Sentinel auto-configuration after Boot 4 Micrometer auto-configuration so a `MeterRegistry` is available.
- Migrated demo MVC tests to `RestTestClient` after Boot 4 removed the previous `TestRestTemplate` path.
- Kit and Level-1 references retain 0.5.0 bytes. Current reports use the Maven build version; verification checks that field separately before comparing frozen digests. Detection `evaluation.json` bytes and historical 0.3.0 baseline evidence remain unchanged.

## Build and CI improvements

- API compatibility now compares published 0.5.0 artifacts rather than 0.4.0 or same-version reactor jars.
- Testcontainers 2 artifact names and JaCoCo 0.8.16.

## Testing and verification

Local verification results; see the [acceptance ledger](READINESS.md).

- Java reactor `mvn clean verify` on JDK 21, twice: core 1086, starter 354, trainer 18, demo 4, benchmark 65; 1,527 tests, 0 failures/errors/skips with Docker available. Redis quarantine 5, multi-client 8, stored-state compatibility and recovery 4, Redis 8 probe 1 and live Kafka 1 executed.
- Evaluation Kit contract validation: 108 checks passed.
- Historical detection reference baseline: MATCH, zero drift entries. Historical counts remain 136 events / 84 evaluable / TP35 TN26 FP0 FN23 on that frozen corpus. These are restricted reference-corpus results, not operational efficacy.
- Level-1 reproduction: PASS against frozen digests with current packaging identity validated separately.
- Level-3 comparison, labelled/unlabelled BYO evaluation and Northgate representative corpora completed on the candidate.
- .NET 10 restore/build passed. Default `dotnet test` passed 77 tests and skipped 3 live tests when E2E variables were unset. Live interoperability against a local Java demo passed 3/3 with zero skips.
- Targeted performance comparison against a v0.5.0 worktree on the same host: in-process feature extraction stayed within a few percent; decision-engine and pipeline SampleTime means were tail-sensitive, while p50 values remained comparable after reruns. Loopback remote/Redis smoke and longer remote/Redis profiles completed with zero failures. These are local host measurements, not production SLAs. Full new performance baseline expansion remains v0.7.0 work.

## Migration requirements

See [`docs/migration.md`](../../migration.md).

Required consumer actions:

1. Spring Boot 3 users remain on 0.5.0.
2. Spring Boot 4.2.x users adopt the 0.6.0 starter after publication, or build this candidate from source.
3. .NET client users move to the .NET 10 SDK.
4. Do not rewrite frozen historical evaluation or performance evidence.

## Known limitations

- 0.6.0 is unpublished. Maven Central still serves 0.5.0.
- Redis Cluster, HA and rolling-deployment support are not claimed.
- Full new performance baseline expansion remains scheduled for v0.7.0. Targeted local JMH comparisons are not production SLAs.
- The demo application YAML still defaults to `ENFORCE` for demonstration; library default and operator guidance remain `MONITOR`.
- `PILOT_EVIDENCE_REQUIRED` remains open. Repository tests and synthetic evaluations do not establish production detection efficacy or ENFORCE readiness.

## Out of scope

No new ML models, dataset adapters, research-derived scoring defaults, feature-schema version change or enforcement capability. MONITOR remains the operational starting point.

Publication date, final release tag, release URL and maintainer approval: **pending**.
