# Changelog

All notable changes to AI-Sentinel are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html)
for the published library line.

## [Unreleased]

### Documentation

- Revised the forward roadmap for external evaluation readiness and planned machine-identity and AI agent security work. No runtime behavior, dependency versions, or published artifacts changed.

## [0.6.0] — 2026-12-21

Platform upgrades and maintenance release. Published to Maven Central as `dev.aisentinel:ai-sentinel-spring-boot-starter:0.6.0` and `dev.aisentinel:ai-sentinel-core:0.6.0`. Tag [`v0.6.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0).

### Added

- Native Spring Boot 4 starter with generated `ai.sentinel.*` configuration metadata.
- Jackson 3 factories for the remote client, model registry and training transports, alongside the published Jackson 2 constructors.
- Optional in-memory identity-trust operation when Spring Data Redis is absent.
- Redis 8 compatibility coverage, 0.5.0 stored-state readability checks, and live Kafka publication/recovery verification.
- Java/.NET live interoperability CI that fails if the live tests are skipped.

### Changed

- Upgraded the Spring integration from Spring Boot 3.2.5 to **4.2.1** (Spring Framework 7.1.1, Spring Security 7.2.1) while retaining Java 21.
- Upgraded the ASP.NET Core reference client from .NET 8 to **.NET 10** (`net10.0`, SDK pin `10.0.405`).
- Migrated internal JSON processing to Jackson 3, including trainer, benchmark, Kafka, registry and Redis trust-baseline handling.
- Redis test and Compose images are pinned to `redis:7.4.11-alpine`.
- japicmp now compares against published **0.5.0**.
- GitHub Actions checkout/setup/upload majors, Testcontainers 2 artifact names, Boot 4 `starter-webmvc` / `starter-jackson`, and JaCoCo 0.8.16.

### Fixed

- Restored the public `SentinelMetrics` auto-configuration return type after the Boot 4 metrics package move.
- Ordered Sentinel auto-configuration after Boot 4 Micrometer auto-configuration so a `MeterRegistry` is available.
- Restored remote JSON leniency on the Boot 4 Jackson 3 mapper only for the four evaluation wire DTOs.
- Redis/Testcontainers suites fail CI when Docker is required and tests skip or execute zero cases.
- Kit and Level-1 references retain 0.5.0 bytes. Current reports use the Maven build version; verification checks that field separately before comparing frozen digests.

### Compatibility

- Spring Boot 3 applications are not a supported integration target for 0.6.0. Published **0.5.0** remains the Boot 3 line. This release does not add a second starter.
- Public core API compared PATCH-compatible with published 0.5.0. The starter comparison is MINOR because of additive Jackson 3 factories and the optional in-memory identity-trust bean. Scoring, features, learning, thresholds, MONITOR and ENFORCE semantics were not changed.
- Jackson 2 remains only for published 0.5.0 `ObjectMapper` constructors and the compatibility mapper bean. Host application JSON settings stay isolated from AI-Sentinel wire defaults.
- Existing Redis stored-state field names and Kafka event schema are preserved.

### Migration requirements

- Spring Boot 3 users remain on **0.5.0** until they can adopt Spring Boot 4.2.x.
- Spring Boot 4.2.x users adopt the published 0.6.0 starter.
- .NET client users move to the .NET 10 SDK.
- Start with `MONITOR`. See [`docs/migration.md`](docs/migration.md).

### Documentation

- Updated installation, contributor, security, testing, migration and .NET guidance for 0.6.0.
- Clarified that `endpointEntropy` / `endpointConcentration` use a cumulative hashed endpoint histogram, not a recency window.
- Recorded the agreed engineering/research roadmap.

## [0.5.0] — 2026-10-18

Engineering capability packaging of the Evaluation Kit, evidence/reproduction
tooling, MONITOR pilot-readiness workflow, and post-`0.4.0` reliability and
security hardening.

This is a **pre-1.0 capability release**. It does **not** claim production
detection efficacy, production ENFORCE readiness, completed external pilot
evidence, scorer ranking, or production model activation.

**Recommended initial deployment mode remains `MONITOR`.** Prefer
`ai.sentinel.mode=MONITOR` until operators complete application-specific
validation. Enabling `ENFORCE` remains an explicit operator decision.

Invariant reminder:

`SYNTHETIC EVALUATION != PRODUCTION EFFICACY` · `REPRODUCTION PASS != EXTERNAL VALIDATION` ·
`PILOT TOOLING != PILOT EVIDENCE` · `SHADOW RESULT != PRODUCTION DECISION` ·
`PROMOTED != PRODUCTION DEPLOYED`

See also: [`docs/migration.md`](docs/migration.md) · [`docs/evaluation/RUNNING_EVALUATIONS.md`](docs/evaluation/RUNNING_EVALUATIONS.md) ·
[`docs/deployment.md`](docs/deployment.md) · [`docs/testing.md`](docs/testing.md)

### Added

- **Evaluation Kit contracts** — Scenario, generated-corpus manifest, ground-truth sidecar, evaluation-result, and reproducibility contracts with JSON Schemas, fixtures, and a validator (`scripts/validate-evaluation-kit-contracts.sh`). See [`docs/contracts/EVALUATION_KIT.md`](docs/contracts/EVALUATION_KIT.md).
- **Deterministic corpus generation** in `ai-sentinel-core`: scenario-driven generation of detector-facing evaluation events with a separate ground-truth annotation sidecar. Ground truth is never detector input.
- **Versioned kit reference corpus** under [`evaluation/kit-reference/`](evaluation/kit-reference/README.md) with inventory, checksums, and `scripts/verify-kit-reference-corpus.sh`. Historical `evaluation/reference/` evidence is unchanged.
- **Evaluation Kit CLI** (`scripts/evaluate-generated-corpus.sh`) that replays a labeled corpus through the existing detection-evaluation pipeline. Warmup and unknown labels are excluded from binary metrics but retained in evidence.
- **Evaluation reports** — with `--output`, the CLI writes a machine-readable Kit evaluation result, event-level inspection evidence, and a self-contained HTML report.
- **Containerized Evaluation Kit** — optional local image (`Dockerfile.evaluation-kit`, non-root JRE runtime, network-independent) running the same evaluator. Not published to a registry.
- **Evaluator-provided datasets** (`--dataset`) evaluated through the same pipeline and reports, with provenance kept distinct from generated corpora. See [`docs/contracts/EVALUATOR_PROVIDED_DATASET.md`](docs/contracts/EVALUATOR_PROVIDED_DATASET.md).
- **Evaluation comparison** (`scripts/compare-evaluations.sh`) — deterministic before/after comparison of two compatible evidence sets after dataset and ground-truth identity checks. Factual deltas only; no winner selection.
- **Evidence artifact identity and storage** — content identity (SHA-256 + size) kept separate from storage location, a versioned evidence-artifact manifest, and a local verifier (`scripts/verify-evidence-artifact.sh`); deterministic evaluation-run identity for reports and comparisons. No remote upload. See [`evaluation/EVIDENCE_ARTIFACT_STORAGE.md`](evaluation/EVIDENCE_ARTIFACT_STORAGE.md).
- **Level-1 independent reproduction package** (`scripts/reproduce-evaluation-evidence.sh`, `scripts/verify-reproduced-evidence.sh`) that regenerates selected kit-reference evidence and verifies it against expected digests. Reproduces repository-controlled evidence — not detection-efficacy proof or third-party validation. See [`docs/evaluation/INDEPENDENT_REPRODUCTION.md`](docs/evaluation/INDEPENDENT_REPRODUCTION.md).
- **Level-3 same-framework detector comparison** (`scripts/compare-reference-detectors.sh`) of the Statistical scorer and a deterministic offline reference Isolation Forest on identical controlled inputs. Factual deltas only — not a scorer ranking; the documented tiny/homogeneous-training limitation applies. See [`docs/evaluation/SAME_FRAMEWORK_DETECTOR_COMPARISON.md`](docs/evaluation/SAME_FRAMEWORK_DETECTOR_COMPARISON.md).
- **Northgate fictional organization-profile corpora** — five deterministic synthetic scenarios with multiple identities and longer warmup history, evaluated through the Evaluation Kit. Fictional and synthetic — not production or organizational validation. See [`docs/evaluation/ORGANIZATION_PROFILE_SYNTHETIC_EVALUATION.md`](docs/evaluation/ORGANIZATION_PROFILE_SYNTHETIC_EVALUATION.md).
- **MONITOR-mode pilot evidence workflow** (opt-in `ai.sentinel.pilot.*`) for Spring/Servlet hosts: local observational evidence export with pilot-scoped HMAC pseudonymization, safety validation, and `scripts/verify-monitor-pilot-evidence.sh`. Proposed actions are recorded separately from actual outcomes and nothing is enforced. Pilot-readiness tooling — not external pilot evidence or detection efficacy. See [`docs/evaluation/MONITOR_MODE_PILOT.md`](docs/evaluation/MONITOR_MODE_PILOT.md).
- **External MONITOR evaluator handoff** guide and attestation template for an authorized independent evaluator. Documentation only; it does not record an external run. See [`docs/evaluation/EXTERNAL_MONITOR_EVALUATION.md`](docs/evaluation/EXTERNAL_MONITOR_EVALUATION.md).
- **Reproducible-build verification** — fixed `project.build.outputTimestamp` and `scripts/verify-reproducible-build.sh` checking byte-identical core and starter JARs across clean builds under the documented JDK 21 toolchain. Historical Central `v0.4.0` JARs are not claimed byte-reproducible; not a supply-chain certification. See [`RELEASING.md`](RELEASING.md).
- Tracked historical reference-performance **selection-analysis** artifact ([`docs/performance/reference-baseline-selection-analysis.json`](docs/performance/reference-baseline-selection-analysis.json)) and integrity verifier (`scripts/verify-reference-performance-baseline-evidence.sh`). Capture still does not regenerate selection analysis; `analysisSha256` and benchmark values are unchanged. Performance evidence only — not detection evidence.
- Cross-runtime remote-evaluation **reliability evidence** fixtures and tests (shared `dotnet/fixtures/` additive/minimal responses; Java + ASP.NET client cases for version skew, auth-body ignore, unknown action, malformed numerics). Repository-controlled only — not production interoperability certification.
- Same-version **multi-client Redis consistency** validation against ephemeral `redis:7-alpine` (quarantine / trust baseline / throttle shared-state scenarios). Repository-controlled only — not Redis Cluster, multi-host, rolling-deploy, or mixed-version proof.

### Changed

- `EvaluationEvent` JSON serialization and parsing are shared by dataset export and replay; evaluation metadata and ground truth stay outside detector-facing events.
- Java `RemoteEvaluationClient` rejects numeric enum ordinals in responses, so an unknown action cannot map to a trusted `ALLOW`. Unknown additive fields are still ignored.

### Security

- Remote evaluation rejects missing, blank, duplicate/ambiguous, and incorrect `X-AI-Sentinel-Api-Key` values without echoing secrets; duplicate header values are not silently accepted.
- `EvaluationRequest` rejects credential-bearing header keys and non-presence `authorization` values on the wire contract.
- Evaluation Kit / candidate evaluation tooling refuses writing into protected accepted/reference evidence locations (`evaluation/detection-reference-baseline`, `evaluation/reference`, `docs/performance`), with real-path checks for existing path prefixes.
- Clarified remote API-key trust boundary, fail-open proceed vs trusted engine ALLOW, and artifact governance limits in [`SECURITY.md`](SECURITY.md).

### Documentation

- Documented the Evaluation Kit module boundary: evaluation stays in `ai-sentinel-core`, separate from JMH benchmark tooling, with no Kit-specific published artifact.
- Clarified reference-performance baseline selection-analysis contract in [`docs/performance/REFERENCE_BASELINE.md`](docs/performance/REFERENCE_BASELINE.md): historical immutable evidence vs capture-recreatable raw JMH artifacts.
- Documented ASP.NET / Java remote-response forward-compatibility and failure semantics in [`dotnet/README.md`](dotnet/README.md) and [`docs/migration.md`](docs/migration.md).
- Clarified distributed Redis coverage / claim boundaries and trust-fallback divergence limits in [`docs/deployment.md`](docs/deployment.md) and operator entry docs.
- Simplified and aligned project documentation around canonical architecture, security, configuration, deployment, evaluation, and integration references ([`docs/README.md`](docs/README.md)).
- Public evaluator and experiment contributor guides: [`docs/evaluation/RUNNING_EVALUATIONS.md`](docs/evaluation/RUNNING_EVALUATIONS.md) and [`docs/evaluation/CREATING_EXPERIMENTS.md`](docs/evaluation/CREATING_EXPERIMENTS.md), with contributor and GitHub template alignment.

### Compatibility / Migration

- **Additive** Evaluation Kit, pilot, and evidence tooling. Ordinary starter usage does not require configuring these paths.
- **No intentional public API removals** relative to published **0.4.0**. Binary/source compatibility is validated with japicmp against **0.4.0**.
- Remote evaluation API-key and credential-header rejection is stricter on invalid requests; happy-path clients are unaffected.
- Upgrade notes: [`docs/migration.md`](docs/migration.md).

### Known limitations

- Production-ready ENFORCE without real-traffic validation is **not** claimed
- Production candidate/model activation (rewiring the authoritative runtime scorer) is **not** included
- Pilot evidence remains required for operational production claims (`PILOT_EVIDENCE_REQUIRED`)
- Partner / production latency evidence remains open
- Level-3 offline Isolation Forest comparison remains limited by tiny/homogeneous training (documented)
- Automatic baseline relearning is not offered
- Fail-closed request path is not offered
- WebFlux / reactive servlet adapter is not included
- Isolation Forest per-feature attribution / SHAP is not included
- Formal JMH / SLA certification is not included
- Kafka trainer real-broker E2E is not included

## [0.4.0] — 2026-09-19

Engineering capability packaging of post-`0.3.0` candidate-scorer integration,
observational shadow scoring, and lifecycle-governance designation work.

This is a **pre-1.0 capability release**. It does
**not** implement evaluation-first architecture, new detectors/models, production
model activation, production ENFORCE readiness, pilot validation, or production
efficacy claims.

**Recommended initial deployment mode remains `MONITOR`.** Prefer
`ai.sentinel.mode=MONITOR` until operators complete application-specific
validation. Enabling `ENFORCE` remains an explicit operator decision.

Invariant reminder:

`VALIDATED CANDIDATE ARTIFACT != RUNTIME-AVAILABLE CANDIDATE != EVALUATED != APPROVED != SHADOW != CHAMPION != PRODUCTION`

`SCORER HEALTH != DETECTION QUALITY` · `PROMOTED != PRODUCTION DEPLOYED` ·
`SHADOW RESULT != PRODUCTION DECISION` · `ACCEPTANCE != AUTOMATIC SHADOW ENABLEMENT`

See also: [`docs/migration.md`](docs/migration.md) · [`docs/deployment.md`](docs/deployment.md) ·
[`docs/testing.md`](docs/testing.md) · [`docs/contracts/SCORER_ARTIFACT.md`](docs/contracts/SCORER_ARTIFACT.md)

### Added

- Opt-in JMH **benchmark foundation** module (`ai-sentinel-benchmark`) for in-process latency/throughput measurement (not an SLA gate). See [`docs/performance/BENCHMARKING.md`](docs/performance/BENCHMARKING.md).
- Offline **detection evaluation framework** orchestration (`DetectionEvaluationRunner`) with deterministic evidence generation for the tracked reference corpus. See [`evaluation/DETECTION_EVALUATION.md`](evaluation/DETECTION_EVALUATION.md). Framework readiness is not detector-quality acceptance.
- Initial **Official Detection Reference Baseline** definition and capture (`evaluation/detection-reference-baseline/`) under reference classification threshold `0.5`. See [`evaluation/DETECTION_REFERENCE_BASELINE.md`](evaluation/DETECTION_REFERENCE_BASELINE.md). Not production efficacy, not a quality gate.
- Official Detection Reference Baseline **verification and drift detection** (`DetectionReferenceBaselineVerifier`, `scripts/verify-detection-reference-baseline.sh`). Drift means difference, not defect.
- Official Detection Reference Baseline **lifecycle and governance** (`DetectionReferenceBaselineLifecycle`, `scripts/lifecycle-detection-reference-baseline.sh`): baseline-candidate create/approve/reject/promote, history retention, rollback. Drift is never auto-approved. Capability complete (not production efficacy / not a quality gate).
- Candidate scorer/model **artifact contract and validation** (`ScorerArtifactDescriptor`, artifact digest / configuration fingerprint checks). Valid artifact metadata is not a good model and not production authority. See [`docs/contracts/SCORER_ARTIFACT.md`](docs/contracts/SCORER_ARTIFACT.md).
- Candidate scorer **loading, health, and runtime isolation** (`CandidateScorerLoader`): bounded SHA-256-verified Isolation Forest/`aif1` load into operational readiness. Verified bytes are the consumed bytes; readiness is not quality, acceptance, or production authority. See [`docs/contracts/SCORER_CANDIDATE_LOADING.md`](docs/contracts/SCORER_CANDIDATE_LOADING.md).
- Candidate scorer/model **replay/evaluation acceptance** (`CandidateDetectionEvaluationRunner`, `CandidateEvaluationAcceptancePolicy`) takes an operationally READY candidate through existing deterministic replay and detection evaluation, then optionally assesses the produced metrics against an explicit engineering policy (`NOT_ASSESSED` / `ACCEPTED` / `REJECTED`). Evaluation completion is not acceptance, and acceptance is not approval, shadow enablement, champion selection, or production deployment. See [`docs/contracts/SCORER_CANDIDATE_EVALUATION.md`](docs/contracts/SCORER_CANDIDATE_EVALUATION.md).
- Candidate **shadow scoring and comparison telemetry** (`ShadowScoringExecutor`) optionally executes an identity-bound accepted candidate beside the authoritative scorer and emits observational comparison data. Default is disabled; acceptance does not auto-enable shadow; candidate output never enters policy, enforcement, or baseline update (`SHADOW RESULT != PRODUCTION DECISION`). See [`docs/contracts/SCORER_CANDIDATE_SHADOW.md`](docs/contracts/SCORER_CANDIDATE_SHADOW.md).
- Candidate **champion/challenger lifecycle governance** (`ModelLifecycleManager`): explicit challenger designation, objective comparable-metric deltas, eligibility assessment, explicit approve/reject, explicit promotion of lifecycle champion designation, history retention, and explicit rollback. Promotion does not rewire production scorers (`PROMOTED != PRODUCTION DEPLOYED`). See [`docs/contracts/SCORER_MODEL_LIFECYCLE.md`](docs/contracts/SCORER_MODEL_LIFECYCLE.md).
- Integrated **lifecycle regressions** (`CandidateModelLifecycleRcHardeningRegressionTest`) covering load→evaluate→accept→shadow→challenger→approve→promote→rollback/restart while asserting the authoritative runtime scorer remains sole production authority.

### Changed

- Public API compatibility gate (`-Papi-compatibility`) now compares published modules against **0.3.0** (previously **0.2.0**). Prior intentional 0.2.0-era japicmp excludes were removed after retarget.
- Operator and architecture docs describe the candidate lifecycle as packaged engineering capability on the **0.4.0** line while preserving MONITOR-first guidance and authority boundaries.
- Cross-linked reference dataset, deterministic replay, and detection-evaluation docs so offline evaluation stages are discoverable from project entry points.
- Synchronized project and evaluation docs after Detection Evaluation Framework completion: framework is documented as complete; performance baseline docs distinguish detection quality.
- Documented Official Detection Reference Baseline capture, verification/drift, and lifecycle/governance as a completed offline engineering capability (still not production efficacy).

### Fixed

- Clarified that `capture-reference-baseline.sh` does not generate the historical selection-analysis artifact; the tracked `analysisSha256` remains a historical selection-analysis hash (not baseline regeneration). See [`docs/performance/REFERENCE_BASELINE.md`](docs/performance/REFERENCE_BASELINE.md).

### Compatibility / Migration

- **Additive APIs** for candidate artifact validation, loading/readiness, offline evaluation/acceptance, observational shadow scoring, and lifecycle designation governance. Ordinary starter usage does not require configuring these paths.
- **No intentional public API removals** relative to published **0.3.0**. Binary/source compatibility is validated with japicmp against **0.3.0**.
- Upgrade notes: [`docs/migration.md`](docs/migration.md).

### Known limitations

- Production-ready ENFORCE without real-traffic validation is **not** claimed
- Production candidate/model activation (rewiring the authoritative runtime scorer) is **not** included
- Pilot evidence remains required for operational production claims (`PILOT_EVIDENCE_REQUIRED`)
- Partner / production latency evidence remains open
- Automatic baseline relearning is not offered
- Fail-closed request path is not offered
- WebFlux / reactive servlet adapter is not included
- Isolation Forest per-feature attribution / SHAP is not included
- Formal JMH / SLA certification is not included
- Kafka trainer real-broker E2E is not included
- Historical reference-performance selection-analysis consistency was an open evidence note at release time (capture does not regenerate selection analysis); not a packaging blocker
- Shadow scoring, when enabled, is synchronous/in-process (not an async shadow platform)
- Evaluation-first architecture and tooling are **out of scope** for this release

## [0.3.0] — 2026-08-30

First **stable baseline** of the AI-Sentinel library line after published 0.2.0 and the unreleased 0.2.1 development series.
**Recommended initial deployment mode remains `MONITOR`.** This release does **not** claim
production-ready `ENFORCE` from synthetic tests alone.

See also: [`docs/migration.md`](docs/migration.md) · [`docs/deployment.md`](docs/deployment.md) ·
[`docs/testing.md`](docs/testing.md)

### Breaking

- Removed deprecated `EnforcementHandler.isQuarantined(String identityHash)`. Quarantine lookup requires both identity and endpoint: `isQuarantined(String identityHash, String endpoint)`. Source callers and already compiled binaries invoking the removed interface method must migrate and recompile. See [`docs/migration.md`](docs/migration.md#1-public-api-break--quarantine-lookup).

### Changed

- **Default operating mode is `MONITOR`** — `ai.sentinel.mode` defaults to observe/learn with no client denial. Explicit `ai.sentinel.mode=ENFORCE` is required for client-facing denial. Upgrades from 0.2.0, or unreleased 0.2.1 development trees, that relied on the previous implicit `ENFORCE` default must set `ENFORCE` explicitly. See [`docs/migration.md`](docs/migration.md).
- **Remote `EvaluationResponse` forward compatibility** — Java `RemoteEvaluationClient` ignores unknown additive JSON response fields via an isolated reader copy (caller `ObjectMapper` is not mutated). Malformed known fields still fail open.
- Pipeline and actuator diagnostic snapshots depend on `CompositeScoreSnapshotSource` rather than requiring the concrete `CompositeScorer` type for field storage (public constructors that accept `CompositeScorer` remain supported).
- Redis trust baseline key encoding reuses a thread-local SHA-256 digest instead of allocating a new `MessageDigest` on every encode. Redis key format and trust semantics are unchanged.
- Request-path scoring and feature extraction reuse the timestamp captured during feature extraction instead of calling `System.currentTimeMillis()` repeatedly on the same request.
- Telemetry emission reuses Micrometer counters per event type and builds JSON log payloads without stream collectors.
- Hot-path scorer, baseline, and enforcement maps use structured identity|endpoint keys instead of per-call string concatenation; wire/storage shape is unchanged.

### Added

- **ASP.NET Core reference adapter** (`dotnet/`) — thin remote client for the evaluation contract; middleware, sample app, cross-language fixtures, and opt-in live E2E test. No C# behavioral engine.
- **Evaluation status contributor SPI** — scorers may implement `EvaluationStatusContributor` so operational markers appear without status code knowing concrete scorer types. Engine-owned statuses cannot be injected by untrusted contributors.
- **Feature schema contract** — `FeatureSchema` publishes layout version and explicit statistical / Isolation Forest / export dimensions and ordered names; training export/parser align on the same constants.
- **Public API compatibility gate** — Maven profile `api-compatibility` runs japicmp for published modules against the configured Central baseline (**0.2.0** at this release, with approved exclusions). Retargeting that baseline to **0.3.0** is a follow-up after publication.

### Documentation

- Clarified deployable surfaces: Java 21 core + Spring Boot/Servlet, remote evaluation API, and ASP.NET Core reference adapter (not a native .NET engine).
- Documented filesystem model-registry retention: new publishes do not delete prior artifact files; operators prune obsolete versions.
- Documented gated baseline learning vs legitimate permanent workload transitions; idle TTL is not automatic relearning; supported recovery includes explicit reset (when enabled), process restart, idle expiry after traffic stops, and deliberate policy changes.
- Clarified behavioral feature trust boundary (client-influenced features vs authenticated identity; Java `ipBucket` from `remoteAddr`).
- Stated Java **21** as the supported/tested build/CI baseline.
- Documented migration from identity-only quarantine lookup to the endpoint-aware form.
- Documented the configuration default change (`ENFORCE` → `MONITOR`) and remote response unknown-field tolerance.

### Compatibility / Migration

- **API break:** one-argument `isQuarantined(String)` removed — use the two-argument form.
- **Behavioral default:** `ai.sentinel.mode` default is now `MONITOR` (was `ENFORCE` on 0.2.0 / unreleased 0.2.1).
- Binary compatibility vs published **0.2.0** is validated with japicmp (approved exclusions only for the intentional quarantine API removal and a pre-existing auto-configuration `@Bean` signature difference).

### Known limitations

- Production-ready ENFORCE without real-traffic validation is **not** claimed
- Partner / production latency evidence remains open
- Automatic baseline relearning is not offered
- Fail-closed request path is not offered
- WebFlux / reactive servlet adapter is not included
- Isolation Forest per-feature attribution / SHAP is not included
- Formal JMH / SLA certification is not included
- Kafka trainer real-broker E2E is not included
- `RiskDecision` retains a reference to the per-request `RequestContext` (not a deep-copy audit snapshot)

## [0.2.0] — 2026-08-09

Operator-facing hardening of statistical learning, observability, and deployment guidance.
**Recommended first deployment mode remains `MONITOR`.** This release does **not** claim
production-ready `ENFORCE` from synthetic tests alone.

See also: [`docs/migration.md`](docs/migration.md) · [`docs/deployment.md`](docs/deployment.md) ·
[`docs/testing.md`](docs/testing.md)

### Added

- **Evaluation lifecycle on decisions** — `RiskDecision.evaluationStatuses` carries markers such as
  `STATISTICAL_WARMUP`, `STATISTICAL_LIVE`, `COMPLETE`, `BASELINE_UPDATE_SKIPPED`,
  `BASELINE_RELEARNED`, Isolation Forest model/fallback markers, and optional-path `DEGRADED`.
  Operator-facing phase aliases are documented alongside Actuator output.
- **Configurable warmup enforcement** — `ai.sentinel.warmup-action` (`ALLOW` or `MONITOR`, default
  `MONITOR`) controls the action while statistical warmup is active. Numeric `warmup-score` remains
  telemetry / fusion input only.
- **Gated statistical baseline updates** — `ai.sentinel.statistical.baseline-update-policy`
  (default `ALLOW_OR_MONITOR`) decides when online Welford updates run after the risk decision.
  Warmup always learns so cold-start can leave warmup under gated modes.
- **Explicit baseline reset** — `ai.sentinel.statistical.relearn-mode` (`DISABLED` default, or
  `EXPLICIT_ONLY`) with `BaselineLifecycle.reset(...)`. Automatic skip-triggered relearn is not offered.
- **Decision explanation evidence** — request-scoped statistical / composite explanation on the
  request context; Actuator `lastDecision` summarizes the last completed decision on this JVM
  (no identity or raw request identifiers).
- **Committed-response awareness** — `EnforcementResponse.isCommitted()` (default `false`); when
  another filter has already committed the HTTP response, Sentinel skips status/body mutation,
  still applies local quarantine/throttle intent, and still emits telemetry.
- **Fail-open observability** — dedicated fail-open reasons / meters for optional-path and
  distributed failures (availability-preserving behavior retained by design).
- **Architecture tests** — core independence (no Spring/servlet/reactor on the core classpath),
  starter servlet types confined to `autoconfigure.web`, and scorer replaceability coverage.

### Changed

- **Warmup no longer collides with THROTTLE by accident** — cold-start identities use
  `warmup-action` (default `MONITOR`) instead of mapping `warmup-score=0.4` through policy bands.
- **Default learning no longer trains on elevated risk** — under `ALLOW_OR_MONITOR`, observations
  that resolve to THROTTLE / BLOCK / QUARANTINE do not update the statistical baseline (use
  `ALWAYS` only when you intentionally want unconditional learning).
- **Isolation Forest fallback does not dilute the composite score** — IF contributes to the
  weighted blend only when inference mode is `MODEL`. Fallback scores remain visible in telemetry /
  Actuator but are excluded from the blend.
- **Near-zero variance mitigation** — role-aware measurement-resolution floors and per-feature
  `|z|` caps; identity-like hash/IP ordinals are excluded from the statistical feature vector.
- **`requestsPerWindow` resolution floor** — unit growth while a rolling window fills stays in
  ALLOW/MONITOR under default gating so baselines can establish; after volume plateaus, benign
  traffic converges to ALLOW. Abrupt volume shocks still saturate.
- **BaselineStore / StatisticalScorer lifetime alignment** — shared `baseline-ttl` /
  `baseline-max-keys`, throttled idle expiry, serialized capacity eviction, and safer concurrent
  bucket updates.
- **Token-age future skew** — ordinary future offsets within a fixed skew window clamp to fresh;
  materially future timestamps are treated as missing/invalid (not an unbounded clamp to zero).
- **Redis / distributed operational hardening** — bounded lookup waits, DEBUG key redaction
  guidance, TTL-oriented cardinality notes, and request-path latency budgets (Redis remains
  fail-open to local semantics when unavailable).
- **Operator documentation** — MONITOR-first adoption, OFF/MONITOR/ENFORCE matrix, ENFORCE
  preconditions, restart/cold-start notes, and availability-first failure-mode profile in
  [`docs/deployment.md`](docs/deployment.md) / [`docs/configuration.md`](docs/configuration.md).

### Fixed

- Shared-state concurrency issues in baseline eviction, rolling bucket prune/count, and composite
  scorer registration.
- Same-identity enforcement concurrency and restart/recovery regressions for in-memory state.
- Request-scoped explanation / telemetry races under concurrent scoring.
- Benign established traffic escalating to QUARANTINE under default gated learning during
  rolling-window fill (resolution-floor fix above).

### Security

- Client-influenced features (for example Content-Length and token issued-at) remain weak signals;
  gated learning and z-caps limit their blast radius — see known limitations in the README.
- Automatic baseline relearn after consecutive update skips was removed; it allowed elevated
  traffic to both trigger reset and train post-reset warmup.

### Documentation

- Public migration guide: [`docs/migration.md`](docs/migration.md)
- Characterization / release-gate testing: [`docs/testing.md`](docs/testing.md)
- Release publishing: [`RELEASING.md`](RELEASING.md)

### Compatibility notes

- **Known break (framework-neutral core):** custom core SPIs now take `HttpRequestView` /
  `EnforcementResponse` instead of servlet types. Starter auto-config consumers are unaffected.
  See [`docs/migration.md`](docs/migration.md).
- **`RiskDecision`:** the canonical record includes `evaluationStatuses`. Use
  `RiskDecision.of(...)` for the previous six-field shape (empty statuses).
- New baseline / lifecycle / explanation APIs are additive for applications that do not implement
  custom decision construction.

### Not claimed in this release

- Production-ready ENFORCE without real-traffic validation
- Isolation Forest per-feature attribution / SHAP
- Hard global Redis key cardinality caps
- Automatic baseline relearning
- Fail-closed request path
- Multi-host distributed end-to-end proof beyond documented Testcontainers coverage
- WebFlux / reactive servlet support

## [0.1.0] — 2026-07-28

Initial Maven Central library line: Spring Boot starter, framework-independent scoring core,
local MONITOR/ENFORCE deployment, optional Isolation Forest and distributed integrations.

[Unreleased]: https://github.com/CollinKabwama/ai-sentinel/compare/v0.5.0...HEAD
[0.5.0]: https://github.com/CollinKabwama/ai-sentinel/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/CollinKabwama/ai-sentinel/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/CollinKabwama/ai-sentinel/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/CollinKabwama/ai-sentinel/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.1.0
