# v0.6.0 acceptance and release evidence ledger

**0.6.0 published on 2026-12-21.** Tag [`v0.6.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0). Maven Central coordinates: `dev.aisentinel:ai-sentinel:0.6.0`, `dev.aisentinel:ai-sentinel-core:0.6.0`, `dev.aisentinel:ai-sentinel-spring-boot-starter:0.6.0`. Historical gate records below are retained.

Scope: [PLAN.md](PLAN.md). Existing execution procedures: [testing](../../testing.md), [evaluation workflows](../../evaluation/RUNNING_EVALUATIONS.md), [performance](../../performance/BENCHMARKING.md), [publishing](../../../RELEASING.md).

**Precedence:** this ledger is the historical 0.6.0 acceptance record. Later-release planning windows are not used by the current [roadmap](../../ROADMAP.md).

## Evidence rules

- Record candidate version/SHA, clean-tree state, environment/toolchains, exact command/configuration, exit, actual counts and report/artifact location for every run.
- Distinguish PASS, FAIL, BLOCKED and NOT RUN. A zero-test suite, infrastructure abort or missing prerequisite is not a pass. Identify skipped cases individually; required Docker suites must execute nonzero tests successfully.
- Test counts are observations, not fixed acceptance targets. Explain additions/removals relative to 0.5.0; do not use historical 1,472/108 counts as acceptance assertions.
- Keep current execution identity outside immutable historical reference metadata. Compare against references without rewriting them or relabeling 0.3.0 evidence as current performance.
- Retain evidence at a durable maintainer-approved location with checksums; local temporary paths alone are insufficient for release handoff. Do not upload secrets or operational datasets.
- No mandatory gate may be silently waived. API incompatibilities require explicit approved migration documentation and review. Other acceptance changes require a maintainer-approved roadmap/plan amendment before publication.

## Mandatory gates

| Gate | Assignment | Acceptance evidence | Status |
|---|---|---|---|
| G01 Platform support | R1–R3 | Exact supported versions, vendor references/dates, Java 21 compatibility and Boot 3 consumer decision | PASS — Boot 4.2.1 / Framework 7.1.1 / Security 7.2.1 / Java 21 / .NET 10; Boot 3 remains on 0.5.0 |
| G02 Clean Java builds | R3/R5 | Two clean `mvn clean verify` runs on supported JDK 21; zero failures/errors, reconciled skips/aborts | PASS — Final platform candidate 1527 tests (core 1086, starter 354, trainer 18, demo 4, benchmark 65); 0 failures/errors/skips. |
| G03 .NET regression | R2/R5 | Full supported .NET 10 suite; actual counts and dependency/SDK identity | PASS — SDK 10.0.405; default suite 77 passed / 3 live skipped when unconfigured |
| G04 Redis and Docker | R4 | Required suites execute nonzero cases; multi-client sharing, lifecycle/TTL, timeout/fallback/recovery/cleanup evidence | PASS — quarantine 5, multi-client 8, stored-state including recovery 4, Redis 8 probe 1 and live Kafka 1 executed, 0 skipped. Independent consumers A–E recorded. |
| G05 Live interoperability | R2/R5 | Actual .NET client against Java candidate; binding, response semantics, authentication and timeout/failure behavior, no retries introduced | PASS — live suite 3/3, 0 skipped |
| G06 Public API | R5 | Published libraries compared against actual released 0.5.0 artifacts; accurate classpaths; compatible result or approved migration | PASS — japicmp old archives are published 0.5.0; core PATCH, starter MINOR (additive Jackson 3 and optional Redis-absent identity bean) |
| G07 Behavior and wire | R1/R2/R5 | Statistical/IF, extraction, normalization, thresholds, learning/expiry, MONITOR/ENFORCE and remote-contract regressions | PASS — detection baseline MATCH; Jackson wire regression tests; no scoring/policy source changes |
| G08 Historical evaluation | R5 | Contract checks, reference match, Level-1 reproduction and applicable comparison/BYO workflows; historical bytes unchanged | PASS — 108 contracts; detection MATCH; Level-1 PASS after packaging identity update; historical trees unchanged |
| G09 Targeted performance | R5 | Matched workload/environment/config before-after checks; predefined tolerance and reviewer disposition; no unsupported throughput claims | PASS WITH LIMITATIONS — local JMH/deployment comparison completed; SampleTime means tail-sensitive; not an SLA |
| G10 Packages and reproducibility | R3/R5 | Version-consistent library/parent contents, sources/Javadoc/signing readiness, clean-build reproducibility, correct exclusions | PASS — 0.6.0 library jars, sources, javadoc; reproducible MATCH. Official artifacts signed and published |
| G11 Documentation | R6 | README, support/migration, SECURITY, CONTRIBUTING, examples, release runbook, changelog and website reviewed against completed work | PASS for repository docs. External website updates listed for the maintainer |
| G12 Independent audit | R6 | Candidate identity and all evidence reviewed; blockers resolved; documented limitations and nonblocking dispositions | Local review complete; see the external verification ledger for the tested SHA |
| G13 Publication approval | R7 | Explicit maintainer approval of exact candidate, artifacts and final release notes; rollback/withdrawal procedure reviewed | PASS — published 2026-12-21 as `v0.6.0` |

## API comparison caution

The 0.5.0 repository compared against 0.4.0. The 0.6.0 release retargets `aisentinel.api.compatibility.oldVersion` to **0.5.0**. japicmp reports recorded old archives `ai-sentinel-core:0.5.0` and `ai-sentinel-spring-boot-starter:0.5.0` against new `0.6.0` files. Core is PATCH. The starter MINOR label is the comparison tool's recommendation for additive Jackson 3 factories and the optional Redis-absent identity-trust bean, not a claim of identical API surface. Boot 3 applications must stay on the previous starter until migration.

## Infrastructure and performance cautions

Redis timeout bounds caller waiting, not underlying Lettuce I/O. Late completion and divergence from per-node fallback state remain possible; recovery does not imply reconciliation or HA.

Local comparisons use matched workloads in both execution orders; repeat an adverse change above 20% before drawing conclusions. A short JMH smoke is not the full representative baseline planned for v0.7.0. Keep throughput, latency distribution and detection-quality claims separate.

## Documentation and publication checklist

- [x] All R1–R6 work records identify completed changes and independent review.
- [x] Migration guide states real breaking changes, supported platforms and upgrade/rollback steps.
- [x] No 0.6.0 target is described as installed/supported without evidence.
- [x] Changelog and release notes describe merged changes only; deferred scope is explicit.
- [ ] Website matches the final supported matrix and evidence limitations.
- [x] Candidate POMs/packages and .NET references use approved versions; library publishing excludes demo/trainer/benchmark.
- [x] Source/Javadoc/package verification is complete; signing and publishing credentials are handled only by the authorized operator.
- [x] G01–G12 pass (or approved API migration is recorded); G13 publication approval recorded.
- [x] R7 operator records published artifact/tag identity and verification; immutable published versions are never overwritten.

## Independent review and handoff

Final review base: `6bea70b`. Record the exact integrated SHA, two clean builds, consumer tests and final-version rehearsal in the external acceptance package. Revalidate any subsequent release commit. Kit and Northgate corpus origins remain 0.5.0.

Spring Boot 4 native completion notes: exclusive Boot 4.2.1 starter; no Boot 3 starter or dual implementation; configuration metadata packaged; independent consumers A–G executed locally. Publication completed on 2026-12-21.

Release validation does not close `PILOT_EVIDENCE_REQUIRED`, prove detection efficacy or authorize production ENFORCE. External evidence remains a separate track.
