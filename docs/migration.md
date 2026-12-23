# Migrating to AI-Sentinel 0.6.0

This guide covers upgrading from the published **0.5.0** line to **0.6.0**. Notes for **0.4.0 → 0.5.0**, **0.3.0 → 0.4.0**, **0.2.0 / unreleased 0.2.1 → 0.3.0**, and **0.1.0 → 0.2.0** remain below.

Published Maven Central line: **0.6.0** ([tag `v0.6.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0), [Maven Central](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.6.0)). Spring Boot 3 consumers remain on published **0.5.0** ([tag `v0.5.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.5.0), [Maven Central](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.5.0)).

**Recommended first deployment mode remains `MONITOR`.** Do not enable `ENFORCE` based on synthetic suites alone — see [`deployment.md`](deployment.md).

`SYNTHETIC EVALUATION != PRODUCTION EFFICACY` · `PILOT TOOLING != PILOT EVIDENCE` · `SHADOW RESULT != PRODUCTION DECISION` · `PROMOTED != PRODUCTION DEPLOYED`

For the full user-facing change list, see the root [`CHANGELOG.md`](../CHANGELOG.md). Evaluator entry: [`RUNNING_EVALUATIONS.md`](evaluation/RUNNING_EVALUATIONS.md).

---

## 0.5.0 → 0.6.0

### Who must change

| Consumer | Required action |
|----------|-----------------|
| Spring Boot 3 / published **0.5.0** starter users | Stay on **0.5.0** until you can adopt Spring Boot 4.2.x. The 0.6.0 starter is not a drop-in for Boot 3. |
| Spring Boot 4.2.x applications | Use the published 0.6.0 starter and Java 21. |
| Framework-independent `ai-sentinel-core` users | Java 21 remains the minimum. Public core scoring/policy APIs compared binary/source compatible with published 0.5.0. |
| .NET reference client users | Build/test with .NET 10. The remote JSON contract is unchanged. |
| Evaluation Kit / Level-1 users | Current checkout packaging identity is `0.6.0`. Historical 0.3.0 reference configuration and detection baseline bytes are unchanged. |

### Supported platform matrix

| Component | 0.5.0 published line | 0.6.0 release line |
|-----------|----------------------|--------------------|
| Java | 21 | 21 |
| Spring Boot | 3.2.x | 4.2.x |
| Spring Framework | 6.x | 7.x |
| JSON | Jackson 2 | Jackson 3 internally; Jackson 2 retained for published 0.5.0 `ObjectMapper` constructors |
| Redis | Optional Spring Data Redis | Optional Spring Data Redis 4 / Lettuce; 0.5.0 stored-state remains readable |
| Kafka | Optional training export | Optional; Jackson 3 event serialization, existing schema preserved |
| .NET reference client | .NET 8 | .NET 10 LTS |

v0.6.0 provides the Spring Boot 4 starter. Spring Boot 3 consumers should remain on published **0.5.0** until their applications have migrated. Passing Java public API compatibility checks does not mean v0.6.0 supports Spring Boot 3 applications.

### Maven coordinates

Install the published starter from Maven Central:

```xml
<dependency>
    <groupId>dev.aisentinel</groupId>
    <artifactId>ai-sentinel-spring-boot-starter</artifactId>
    <version>0.6.0</version>
</dependency>
```

### Platform floor

- Java **21** retained.
- Spring Boot **4.2.x**, Spring Framework **7.x**, Spring Security **7.x** (as managed by Boot 4.2.1).
- Jackson 3 is the Spring Boot 4 MVC JSON stack and the internal trainer, benchmark, Kafka, registry, and Redis trust-baseline JSON implementation. The public `RemoteEvaluationClient` still accepts a Jackson 2 `ObjectMapper` for 0.5.0 binary compatibility. The starter keeps Jackson 2 on the classpath because Boot 4 no longer auto-configures a Jackson 2 mapper and published 0.5.0 constructors still accept `ObjectMapper`. Host application `ObjectMapper` beans remain isolated from AI-Sentinel wire defaults.
- Redis remains optional. Connection settings use `spring.data.redis.*`. Behavioural flags, key prefixes, TTLs and caller timeouts remain under `ai.sentinel.*`. Existing 0.5.0 trust-baseline JSON field names are unchanged; consumers do not need a stored-state migration. Identity trust can run in-memory without Redis classes on the classpath.
- Kafka remains optional. Training export still uses the existing event schema. Broker unavailability degrades publication rather than changing scoring or enforcement.
- .NET **10** LTS.

Spring Boot 3 compatibility is a documented migration boundary. This release does not ship a second Boot 3 starter.

### JSON and remote contract

The starter restores Boot 3 / Jackson 2 wire leniency only for evaluation DTOs on the Boot 4 Jackson 3 mapper: unknown properties and omitted primitive booleans remain accepted, matching 0.5.0 remote fixtures such as `allow-minimal` and additive unknown fields. Remote `contractVersion`, scores, actions and explanation fields are unchanged.

### Source and binary compatibility

Against published **0.5.0**, japicmp reports PATCH for core and MINOR for the starter. Jackson 2 constructors remain available. Prefer the Jackson 3 `withJsonMapper(...)` factories for the remote client, registry and training transports. Named factories avoid ambiguous calls with a null legacy mapper. Spring uses Jackson 3 internally; the compatibility mapper backs off for application-owned Jackson 2 beans.

`HttpStatus.PAYLOAD_TOO_LARGE` is not part of the published library contract; the remote controller now uses `CONTENT_TOO_LARGE` (HTTP 413).

### Configuration

No intentional `ai.sentinel.*` default, threshold, learning-policy, feature-schema version, MONITOR or ENFORCE semantic changes.

### Consumer verification

1. Confirm the application runs on Java 21 and Spring Boot 4.2.x.
2. Start with `ai.sentinel.mode=MONITOR`.
3. Confirm optional Redis and Kafka beans are absent unless those integrations are intentionally enabled.
4. If Redis is enabled, confirm existing 0.5.0 trust and quarantine keys remain readable and that a process restart does not require a stored-state migration.
5. If using the remote evaluation API, confirm existing request/response fixtures still succeed, including omitted booleans and additive unknown fields.
6. .NET clients should rebuild against .NET 10 and the unchanged remote JSON contract.

### Rollback

To roll back a 0.6.0 deployment, restore the application to Spring Boot 3.2.x and published starter **0.5.0**. Do not leave a Boot 4 application on the 0.5.0 starter, or a Boot 3 application on the 0.6.0 starter. Historical evaluation evidence remains the 0.5.0/0.3.0 artifacts; do not rewrite frozen reference trees.

### Known limitations

- Spring Boot 3 consumers remain on published 0.5.0. The 0.6.0 starter requires Spring Boot 4.2.x.
- Redis Cluster, HA and rolling upgrades are not claimed.
- A Redis caller timeout still returns without cancelling in-flight Lettuce I/O, matching the documented 0.5.0 contract.

---

## Migrating to AI-Sentinel 0.5.0

This section covers upgrading from the published **0.4.0** line to **0.5.0**.

**0.5.0** is the published Evaluation Kit, evidence/reproduction tooling, MONITOR pilot-readiness workflow, and post-`0.4.0` reliability/security hardening line ([CHANGELOG](../CHANGELOG.md)). Previous published Central line: **0.4.0** ([tag `v0.4.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.4.0), [Maven Central](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.4.0)).

**Recommended first deployment mode remains `MONITOR`.** Do not enable `ENFORCE` based on synthetic suites alone — see [`deployment.md`](deployment.md).

`SYNTHETIC EVALUATION != PRODUCTION EFFICACY` · `PILOT TOOLING != PILOT EVIDENCE` · `SHADOW RESULT != PRODUCTION DECISION` · `PROMOTED != PRODUCTION DEPLOYED`

For the full user-facing change list, see the root [`CHANGELOG.md`](../CHANGELOG.md). Evaluator entry: [`RUNNING_EVALUATIONS.md`](evaluation/RUNNING_EVALUATIONS.md).

---

## Dependency version (0.5.0)

```xml
<dependency>
  <groupId>dev.aisentinel</groupId>
  <artifactId>ai-sentinel-spring-boot-starter</artifactId>
  <version>0.5.0</version>
</dependency>
```

Maven Central: [`dev.aisentinel:ai-sentinel-spring-boot-starter:0.5.0`](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.5.0) (after publication).
Local `mvn clean install` is only needed when building from source.

---

## 0.4.0 → 0.5.0

### What changes for ordinary starter users

- Default operating mode remains **`MONITOR`**.
- No intentional public API removals relative to **0.4.0**.
- Optional Redis/Kafka integrations remain optional.
- You do **not** need to configure Evaluation Kit paths, MONITOR pilot export, or candidate lifecycle for ordinary runtime scoring.

### What is new (opt-in engineering capability)

- Evaluation Kit: contracts, deterministic corpus generation, kit-reference corpora, CLI/reports, containerized evaluator, evaluator-provided datasets, comparison, Level-1 reproduction, Level-3 same-framework detector comparison, Northgate fictional organization-profile corpora
- MONITOR-mode pilot evidence workflow (`ai.sentinel.pilot.*`) and external evaluator handoff docs — tooling only; not completed pilot evidence
- Reproducible-build verification for published module JARs
- Cross-runtime remote-evaluation reliability fixtures/tests and same-version multi-client Redis consistency validation

### Security / remote client notes

- Remote evaluation rejects missing, blank, duplicate/ambiguous, and incorrect `X-AI-Sentinel-Api-Key` values without echoing secrets.
- `EvaluationRequest` rejects credential-bearing header keys and non-presence `authorization` values on the wire contract.
- Java `RemoteEvaluationClient` rejects numeric enum ordinals in responses so an unknown action cannot map to a trusted `ALLOW`.

### Suggested upgrade checklist

1. Bump the starter dependency to `0.5.0`.
2. Leave `ai.sentinel.mode=MONITOR` unless you already run an explicit ENFORCE posture.
3. Do not enable pilot export, shadow scoring, or lifecycle governance unless you intentionally operate those engineering paths.
4. Re-run the reactor gate ([`testing.md`](testing.md)).
5. Review Actuator / telemetry in staging before any ENFORCE decision.

---

## Migrating to AI-Sentinel 0.4.0 (historical)

This section covers upgrading from the published **0.3.0** line to **0.4.0**.

**0.4.0** packaged candidate-scorer integration, observational shadow scoring, and lifecycle-governance designation ([GitHub Release](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.4.0), [Maven Central](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.4.0)).

### Dependency version (0.4.0)

```xml
<dependency>
  <groupId>dev.aisentinel</groupId>
  <artifactId>ai-sentinel-spring-boot-starter</artifactId>
  <version>0.4.0</version>
</dependency>
```

### 0.3.0 → 0.4.0

- Default operating mode remains **`MONITOR`**.
- No intentional public API removals relative to **0.3.0**.
- Optional candidate artifact validation / loading / offline evaluation / observational shadow / lifecycle designation-only promotion.
- These paths do **not** rewire the authoritative runtime scorer.

### Suggested upgrade checklist (0.4.0)

1. Bump the starter dependency to `0.4.0`.
2. Leave `ai.sentinel.mode=MONITOR` unless you already run an explicit ENFORCE posture.
3. Do not enable shadow scoring or lifecycle governance unless you intentionally operate those engineering paths.
4. Re-run the reactor gate ([`testing.md`](testing.md)).
5. Review Actuator / telemetry in staging before any ENFORCE decision.

---

## Migrating to AI-Sentinel 0.3.0 (historical)

This section covers upgrading from the published **0.2.0** line, or unreleased **0.2.1** development trees, to **0.3.0**.

**0.3.0 is published** to Maven Central (tag [`v0.3.0`](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.3.0)).

---

## Dependency version (0.3.0)

```xml
<dependency>
  <groupId>dev.aisentinel</groupId>
  <artifactId>ai-sentinel-spring-boot-starter</artifactId>
  <version>0.3.0</version>
</dependency>
```

Maven Central: [`dev.aisentinel:ai-sentinel-spring-boot-starter:0.3.0`](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.3.0).

---

## 0.2.0 / unreleased 0.2.1 → 0.3.0 (required reading)

### 1. Public API break — quarantine lookup

The deprecated identity-only quarantine check has been removed from `EnforcementHandler`.

| Previous | Current |
|----------|---------|
| `isQuarantined(String identityHash)` | **Removed** |
| — | `isQuarantined(String identityHash, String endpoint)` |

**Who is affected:** source callers that invoked the one-argument overload must pass the request endpoint. Already compiled binaries that invoke the removed interface method may fail at runtime after upgrade until recompiled.

**Who is not affected:** typical starter consumers, callers already using the two-argument form, and custom `EnforcementHandler` implementations that merely implement the interface without calling the removed method.

```java
// Before (removed)
handler.isQuarantined(identityHash);

// After
handler.isQuarantined(identityHash, endpoint);
```

Pass the same endpoint used for enforcement (request path / normalized endpoint). Do not substitute a blank or wildcard endpoint merely to restore the old call shape — quarantine may be endpoint-scoped.

### 2. Behavioral / configuration default — operating mode

| Property | 0.2.0 / unreleased 0.2.1 default | 0.3.0 default | Required user action |
|----------|---------------|---------------|----------------------|
| `ai.sentinel.mode` | `ENFORCE` | `MONITOR` | If you relied on **implicit** enforcement under 0.2.0 or an unreleased 0.2.1 development tree, set `ai.sentinel.mode=ENFORCE` explicitly to retain client denial. |

This is a **behavioral / configuration default** change (not a Java method signature break). Explicit `MONITOR`, `ENFORCE`, and `OFF` bindings are unchanged.

### 3. Remote response forward compatibility

Java `RemoteEvaluationClient` ignores unknown additive `EvaluationResponse` JSON fields without mutating a caller-supplied `ObjectMapper`. The ASP.NET Core reference client does the same via default `System.Text.Json` unmapped-member skipping. Malformed known fields, unsupported `contractVersion`, unknown `action` values, and HTTP auth rejection still yield a client **fail-open proceed** result (`REMOTE_EVALUATION_FAILURE`; hosts may observe `proceed=true` with a synthetic failure action — this is **not** a trusted engine `ALLOW` decision). Auth-rejected responses do not trust a success-shaped body.

Repository-controlled cross-runtime reliability fixtures live under [`dotnet/fixtures/`](../dotnet/fixtures/) and are exercised by both Java and .NET tests. That evidence is **not** production interoperability certification (`Repository cross-runtime evidence ≠ production interoperability`).

Fail-open proceed on the client remains observably distinct from a trusted engine `ALLOW` decision (`REMOTE_EVALUATION_FAILURE ≠ trusted engine ALLOW`).

### 3b. Remote evaluation credential and header hardening

- Server authentication accepts only a single non-blank `X-AI-Sentinel-Api-Key` header value. Missing, blank, duplicate/ambiguous, or incorrect credentials return **401** with a small `{"error":...}` code and never echo the secret.
- `EvaluationRequest.headers` must not include credential-bearing keys (`cookie`, `set-cookie`, `proxy-authorization`, `x-ai-sentinel-api-key`, `x-api-key`). If `authorization` is present, its value must be the presence sentinel `present` (adapters already map this way).

### 4. Suggested upgrade checklist

1. Bump the starter dependency to `0.3.0`.
2. If you previously relied on the 0.2.0 / unreleased 0.2.1 implicit `ENFORCE` default, set `ai.sentinel.mode=ENFORCE` explicitly; otherwise leave the new `MONITOR` default.
3. Migrate any one-argument `isQuarantined` callers to the two-argument form.
4. Leave `baseline-update-policy=ALLOW_OR_MONITOR` and `warmup-action=MONITOR` unless you have a deliberate reason to change them.
5. Re-run integration tests and the characterization release gate ([`testing.md`](testing.md)).
6. Review Actuator `lastDecision` / evaluation phases in a staging environment before ENFORCE.

Upgrading does not require any capability that is not included in 0.3.0 (for example additional detectors, WebFlux support, fail-closed profiles, or SLA tooling).

---

## Behavior and configuration matrix (0.1.0 → 0.2.0)

| Change | Previous (0.1.0) | New (0.2.0) | Required user action |
|--------|------------------|-------------|----------------------|
| Statistical warmup enforcement | Numeric `warmup-score` (default `0.4`) mapped through policy → collided with THROTTLE | `ai.sentinel.warmup-action` (default `MONITOR`) while `STATISTICAL_WARMUP`; score is telemetry/fusion only | None for defaults. To force ALLOW during warmup: `warmup-action=ALLOW`. `THROTTLE`/`BLOCK`/`QUARANTINE` are not valid warmup actions. |
| Baseline learning | Unconditional online updates (always-learn behavior) | Default `ai.sentinel.statistical.baseline-update-policy=ALLOW_OR_MONITOR` (skips THROTTLE+) | Retest score distributions. Set `ALWAYS` only if you intentionally want unconditional learning. |
| Baseline reset / relearn | No controlled public reset API; automatic skip-triggered relearn briefly existed then was removed | `relearn-mode=DISABLED` (default) or `EXPLICIT_ONLY` + `BaselineLifecycle.reset` | Remove obsolete `AFTER_CONSECUTIVE_SKIPS` / `relearn-after-consecutive-skips`. Enable `EXPLICIT_ONLY` only deliberately. |
| Baseline TTL / max keys | Store and scorer lifetimes could diverge | Shared `ai.sentinel.baseline-ttl` / `baseline-max-keys` | If you sized Welford via `internal-map-*` alone, move intent to `baseline-*`. |
| Isolation Forest composite blend | Fallback scores could dilute the composite toward a mid-band | IF weight applies only when score mode is `MODEL` | Expect different composites when no model is loaded; inspect Actuator IF mode. |
| Decision lifecycle | Limited / undocumented warmup vs live distinction | `RiskDecision.evaluationStatuses` + Actuator `lastDecision` | Update custom decision consumers for the new record component (or use `RiskDecision.of`). |
| Committed HTTP responses | Denial writes could race a committed response | `EnforcementResponse.isCommitted()`; skip body/status mutation when committed | Prefer filter order so Sentinel can write denials when early blocking is required (`ai.sentinel.filter-order`). |
| Token age future skew | Unbounded future issued-at could collapse age toward “fresh” | Skew ≤300s → clamp to `0`; beyond → missing/invalid (`-1`) | Stop relying on arbitrarily-future `X-Token-Issued-At` to neutralize the feature. |
| Benign volume establishment | Unit `requestsPerWindow` growth under gated learning could freeze early and escalate | Resolution floor keeps window-fill in ALLOW/MONITOR; plateau → ALLOW | Expect MONITOR while the rolling window fills, then ALLOW once volume is stable. |
| Deployment guidance | Sparse mode guidance | MONITOR-first docs, ENFORCE preconditions, failure-mode profile | Read [`deployment.md`](deployment.md) before changing `ai.sentinel.mode`. |

---

## Configuration defaults to review (0.3.0)

| Property | Default | Notes |
|----------|---------|--------|
| `ai.sentinel.enabled` | `true` | |
| `ai.sentinel.mode` | `MONITOR` | Was `ENFORCE` on 0.2.0 / unreleased 0.2.1; explicit `ENFORCE` required for client denial |
| `ai.sentinel.warmup-min-samples` | `2` | |
| `ai.sentinel.warmup-score` | `0.4` | Telemetry / fusion only |
| `ai.sentinel.warmup-action` | `MONITOR` | `ALLOW` or `MONITOR` only |
| `ai.sentinel.statistical.baseline-update-policy` | `ALLOW_OR_MONITOR` | Also: `ALWAYS`, `ALLOW_ONLY`, `SCORE_BELOW_THRESHOLD` |
| `ai.sentinel.statistical.baseline-update-score-threshold` | `0.4` | Only for `SCORE_BELOW_THRESHOLD` |
| `ai.sentinel.statistical.relearn-mode` | `DISABLED` | Or `EXPLICIT_ONLY` |
| `ai.sentinel.baseline-ttl` | `5m` | Shared store + Welford idle lifetime |
| `ai.sentinel.baseline-max-keys` | `100000` | Shared cardinality bound (in-memory) |
| `ai.sentinel.startup-grace-period` | `0` | Presentation MONITOR; not a learning gate |
| `ai.sentinel.isolation-forest.score-weight` | `0.5` | Applied only in `MODEL` mode |

Full reference: [`configuration.md`](configuration.md).

---

## Compatibility break: servlet types → framework-neutral views (0.2.0)

Custom integrations that implement core SPIs against **servlet** types must move to:

| Previous concept | New SPI types |
|------------------|---------------|
| Servlet request / response in core SPIs | `HttpRequestView` / `EnforcementResponse` |

**Why:** the decision core is framework-independent (no servlet/Spring on the core classpath).
The Spring Boot starter still adapts servlet requests for you.

**Who is affected:** applications that implement custom core SPIs or call core APIs with servlet
types directly.

**Who is not affected:** applications that only depend on `ai-sentinel-spring-boot-starter` and
configure properties / optional beans without custom servlet-typed SPIs.

---

## API additions (additive for typical consumers)

| API | Notes |
|-----|--------|
| `EvaluationStatus`, `RiskDecision.evaluationStatuses`, `RiskDecision.hasStatus` | Lifecycle markers |
| `RiskDecision.of(...)` | Six-field factory with empty statuses |
| `BaselineUpdatePolicy` / `BaselineUpdateMode` / `ConfigurableBaselineUpdatePolicy` | Gated learning |
| `BaselineLifecycle` / `BaselineRelearnMode` | Explicit reset only |
| `EnforcementResponse.isCommitted()` | Default method; default `false` |
| Explanation evidence on `RequestContext` / Actuator `lastDecision` | Diagnostic; JVM-local last decision |
| `EvaluationStatusContributor` | Optional scorer status contribution |
| `FeatureSchema` | Explicit feature layout version and dimensions |

Binary/source consumers that constructed the old six-component `RiskDecision` compact form must
switch to `RiskDecision.of(...)` or pass an `evaluationStatuses` set.

---

## Related docs

| Doc | Use when |
|-----|----------|
| [`CHANGELOG.md`](../CHANGELOG.md) | Reviewing user-facing changes in this release line |
| [`configuration.md`](configuration.md) | Looking up exact property names and defaults |
| [`deployment.md`](deployment.md) | Choosing OFF / MONITOR / ENFORCE and fail-open posture |
| [`testing.md`](testing.md) | Validating a build with the characterization release gate |
| [`../ARCHITECTURE.md`](../ARCHITECTURE.md) | Understanding runtime components and replaceability |
| [`../SECURITY.md`](../SECURITY.md) | Threat-model notes and reporting process |
| [`../RELEASING.md`](../RELEASING.md) | Publishing artifacts (maintainers) |
| [`README.md`](README.md) | Docs layout and reading order |
