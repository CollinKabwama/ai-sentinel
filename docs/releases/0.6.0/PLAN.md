# v0.6.0 — Platform Upgrades and Maintenance

**State: 0.6.0 PUBLISHED on 2026-12-21.** Planning text below is retained as historical release preparation. Official publication completed as tag [`v0.6.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0).

Authority: [agreed roadmap](../../ROADMAP.md). Acceptance: [READINESS.md](READINESS.md). Publication copy: [draft only](RELEASE_NOTES_DRAFT.md). The previously considered v0.5.1 maintenance work is included here; no separate v0.5.1 release is planned by this roadmap.

**Precedence:** this file is the historical v0.6.0 release record. Later-release names and any planning windows below describe the plan as prepared for 0.6.0. The current forward sequence, including later-release themes, is governed by [`docs/ROADMAP.md`](../../ROADMAP.md). Historical dates in this record are retained.

## Objective and baseline

Modernize supported integrations, address related maintenance debt and verify compatibility without changing detection methodology or runtime decision semantics.

Planning window: December 2026–January 2027. Estimated delivery: 1–2 weeks, conditional on migration findings; not a deadline or an acceptance waiver.

Repository inspected for documentation preparation: main at `68c44ece45e90f5e74c0783c3df115e22e4f8d55`, packaging 0.5.0, Spring Boot parent 3.2.5, .NET SDK configuration 8.0.424. The configured API comparison is still 0.4.0. These are source observations, not a fresh dependency-support audit.

The December assessment reported 1,472 Java tests, zero failures/errors and five skips; a separate Redis multi-client suite executed zero tests. It also reported 108 evaluation contract checks, Level-1 reproduction, Level-3 comparison and matching historical reference evidence. These are historical results, not v0.6.0 acceptance. Fresh counts and zero-execution suites must be reported independently. Historical precision 1.000 and recall 0.603 are restricted reference-corpus results, not operational efficacy claims.

## Scope and invariants

Included: supported platform migrations; related dependency/API/resource/build maintenance; Redis/Docker reliability verification; regression and compatibility evidence; CI, packaging and documentation alignment.

Preserve default statistical scoring, behavioral features, learning policy, thresholds, risk-to-action mapping, MONITOR default, ground-truth separation and supported wire semantics. Keep core framework-independent and retain one authoritative Java decision engine. A separately proved defect requires a narrow reviewed correction and explicit compatibility evidence, not a general redesign.

Excluded: new ML models, new default detection/learning methods, threshold changes, dataset adapters, research-derived scoring, feature-schema redesign, architectural overhaul and new enforcement capabilities. General ingestion/provenance infrastructure and full refreshed performance baselines belong to v0.7.0; v0.6.0 still requires execution identity for its release evidence and targeted performance regression checks.

## Target-selection record

Implementation date: 2026-12-19. Versions below are the candidate selections, verified by local builds. Publication completed on 2026-12-21.

| Component | Agreed proposed target | Selected version | Notes |
|---|---|---|---|
| Java | Retain 21 | 21 | Local toolchain Microsoft OpenJDK 21.0.10; CI Temurin 21 |
| Spring Boot | 4.2.x | 4.2.1 | Latest compatible 4.2 patch used by the parent BOM at implementation |
| Framework / Security | 7.x / 7.x | Framework 7.1.1 / Security 7.2.1 | Resolved from the Boot 4.2.1 BOM |
| Jackson | 3.x where applicable | Jackson 3 BOM 3.1.9; Jackson 2 retained | Boot 4 MVC uses Jackson 3. Public 0.5.0 `RemoteEvaluationClient` still requires Jackson 2 `ObjectMapper`. |
| .NET | 10 LTS | SDK 10.0.405 / `net10.0` / Microsoft.* 10.0.16 | `dotnet/global.json` pin |
| Redis / Kafka / tests / plugins / Actions / containers | Supported compatible versions | Lettuce 7.8.0, Kafka 4.4.0, Micrometer 1.18.1, JUnit 6.1.3, Testcontainers 2.0.5, JaCoCo 0.8.16 | Boot-managed unless already overridden for a documented reason |
| Spring Boot 3 consumers | Compatibility assessment required | Migration boundary | Boot 3 applications stay on published 0.5.0. No second starter. |

Intermediate 3.5.x / 4.0.x lines were treated as internal investigation checkpoints. The candidate ships 4.2.1. No intermediate AI-Sentinel release was produced.

## Assignment tracker

Owners are unassigned until the maintainer allocates work. Each assignment requires implementation evidence and independent review; an agent's completion claim alone is insufficient.

| ID | Deliverable and completion evidence | Dependencies | Status / owner |
|---|---|---|---|
| R1 | Supported Java integration: resolved platform matrix, migration sequence, binding/filter/Actuator/metrics/Redis/Kafka tests, demo verification, Boot 3 compatibility decision, core boundary tests | Target-selection decision | VERIFIED |
| R2 | .NET 10 reference implementation: SDK/NuGet updates, serialization and timeout/failure tests, live Java interoperability, updated installation guide | Can start alongside R1; live test uses R1 candidate | VERIFIED |
| R3 | Reliable builds/CI: compatible dependencies and tooling, warning/resource review, clean-checkout matrix, observable infrastructure skips/aborts, package automation | Selected R1/R2 targets; may overlap | VERIFIED |
| R4 | Redis/Docker evidence: nonzero multi-client executions, shared state, expiry, timeout/fallback/recovery/divergence and cleanup results | R1/R3 candidate infrastructure | VERIFIED |
| R5 | Full engineering acceptance evidence: Java/.NET, API against 0.5.0, behavior/wire regressions, historical reproduction, targeted performance, packages | R1–R4 integrated | VERIFIED |
| R6 | Release documentation and audit: migration/support/security/contributor/runbook/changelog/site consistency; findings closed or explicitly dispositioned | R5 evidence; docs may draft earlier | VERIFIED for repository docs; website update remains a maintainer action |
| R7 | Approved packaging/publication: exact version and source identity, reviewed packages, maintainer approval, publication verification and rollback guidance | R1–R6 and every mandatory gate | PARTIAL / local packages prepared; publication not authorized |

Use statuses NOT STARTED, IN PROGRESS, IMPLEMENTED, VERIFIED, PARTIAL, BLOCKED, DEFERRED WITH JUSTIFICATION. VERIFIED requires executed evidence, not only code changes. Same-agent review is labeled as such and is not organisationally independent validation. Publication remains unauthorized.

## Execution record — 2026-12-19

Integration branch: `release/0.6.0`. Baseline tag `v0.5.0` peels to `68c44ece45e90f5e74c0783c3df115e22e4f8d55`. `main` and `dev` were left unchanged. Evidence logs are local under `/tmp/ai-sentinel-0.6.0-evidence/`.

Verified on the integrated candidate:

- Two clean `mvn clean verify` runs on JDK 21: core 1086, starter 323, trainer 16, demo 4, benchmark 64; 0 failures/errors/skips. Redis quarantine 5 and multi-client 8 executed.
- .NET 10: default `dotnet test` passed 77 and skipped 3 live tests when E2E variables were unset. Live interop against a local Java service passed 3/3 with zero skips.
- japicmp old archives were published 0.5.0; core and starter reported PATCH.
- Kit contracts 108; detection baseline MATCH; Level-1 PASS; Level-3/BYO/Northgate completed; historical 0.3.0 evidence trees unchanged.
- Targeted JMH/deployment/resource comparison against a v0.5.0 worktree completed. SampleTime means were tail-sensitive; p50 values remained comparable. Not an SLA.
- Reproducible library JARs MATCH across two independent clean builds. Sources and Javadoc jars generated locally. Signing and Central publication were not run.

## Spring Boot 4 native completion — 2026-12-19

Starting candidate: `1e764255012682c7b3ed3493fd8ea8d92606237b` on `release/0.6.0`. Work branch: `fix/0.6.0-spring-boot4-native-completion`. Publication remains unauthorized.

Confirmed architecture on that candidate: parent Boot 4.2.1, Framework 7.1.1, Security 7.2.1 test-scoped, Jackson 3.1.9 for Boot MVC, Jackson 2.21.9 retained for the public `RemoteEvaluationClient` and remaining non-Boot JSON contracts. No Boot 3 runtime artifacts were present.

Completion corrections: generate Boot configuration metadata, add Boot 4 native auto-configuration regression coverage, and lead public installation docs with the Boot 4 starter. Evaluation trees remain identical to published v0.5.0.

## Work record template

For each R assignment, append or link: owner; start/status; source SHA; scope; changed paths; exact platform/dependency versions; commands and exits; report/artifact locations and checksums; actual test counts including skips/aborts/zero suites; findings/severity; dispositions; independent reviewer; completion decision. Do not include credentials, raw partner data or private research materials.

## Review and release sequence

1. Resolve and approve exact targets and compatibility strategy (R1–R3).
2. Integrate narrowly scoped migrations; prove unchanged semantic behavior (R1–R4).
3. Collect fresh evidence from the integrated candidate, not a mixture of unrelated commits (R5).
4. Reconcile the support matrix, migration notes and all public claims; independently audit (R6).
5. Obtain explicit publication approval only after the acceptance ledger is complete (R7).

Do not bump versions, tag, publish or deploy merely because this plan exists. Any fix after an audit invalidates affected evidence and requires rerunning those gates. Broader cluster/HA/scale work stays outside this release.

## Independent local review

Review base: `f33e298`. R1–R6 follow-up covers host JSON isolation, strict API resolution, frozen references, package identity, CI and release rehearsal. Original implementing-agent counts above are historical. Require the exact reviewed SHA and independent verification ledger before approval. R7 remains unapproved.

## Parallel external track

Begin authorized-data requirements, suitability criteria and evaluation methodology preparation during v0.6.0 without adding adapters or promising a pilot. v0.7.0 owns mapping, partner-operated local workflow and aggregate reporting. Later authorized MONITOR evaluation requires platform verification and explicit participation/authorization. Record dataset provision, collaboration, independent reproduction, operational evaluation and production adoption separately.

`PILOT_EVIDENCE_REQUIRED` remains unresolved. No engineering gate alone establishes production or ENFORCE readiness.

## Jackson 3 and Redis verification — 2026-12-20

Work branch: `fix/0.6.0-jackson3-completion` from `a0ffd6a`. Publication remains unauthorized.

- Internal JSON, including Redis trust-baseline deserialization, uses Jackson 3. Jackson 2 remains for published 0.5.0 `ObjectMapper` constructors.
- Redis stays Spring Data Redis 4.2.1 over Lettuce 7.8.0. Production code does not create a direct Lettuce `RedisClient`.
- Redis images: `redis:7.4.11-alpine` baseline; `redis:8.4.10-alpine` compatibility probe. Minimum major remains Redis 7.x.
- Two clean verifies: 1523 Java tests, 0 failures/errors/skips. Redis quarantine 5, multi-client 8, stored-state 3, Redis 8 1.
- Independent consumers A–E executed against the locally packaged starter.
