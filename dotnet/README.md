# AI-Sentinel ASP.NET Core Reference Adapter

The ASP.NET Core adapter is a **client/integration layer** for the AI-Sentinel remote evaluation service. It does **not** contain or reimplement the behavioral-risk engine.

## What it is

- Thin ASP.NET Core middleware and HTTP client for the AI-Sentinel evaluation contract (`EvaluationRequest` / `EvaluationResponse`)
- Calls the Java remote evaluation API (`POST /ai-sentinel/v1/evaluation`) — see the remote evaluation path in [`../ARCHITECTURE.md`](../ARCHITECTURE.md#3-request-lifecycle)
- Maps trusted `HttpContext.User` identity and request context into `EvaluationRequest`
- Applies server-authoritative `proceed` and enforcement actions from `EvaluationResponse`

## What it is not

- Not a C# port of Welford scoring, Isolation Forest, baselines, quarantine state, or policy fusion
- Not a local fallback engine (Java may optionally fall back to an in-process engine; this adapter cannot)
- Not end-user authentication, MFA, OAuth/OIDC, mTLS, WAF, or SIEM
- Not production ENFORCE guidance — adopt **MONITOR-first**

## Architecture

```text
ASP.NET Core host (authenticates user)
        │
        ▼
AI.Sentinel.AspNetCore middleware
        │
        ▼
HTTP/JSON + X-AI-Sentinel-Api-Key
        │
        ▼
AI-Sentinel remote evaluation service (Java)
        │
        ▼
Authoritative AI-Sentinel engine
```

## Prerequisites

- .NET SDK 10.0 (LTS). This repository pins `10.0.405` in [`global.json`](global.json).
- A Java AI-Sentinel host with remote evaluation enabled (`ai.sentinel.evaluation.server.enabled=true`)

## Version compatibility

- Java host: **0.3.0** or later (**0.5.0** published; **0.6.0-SNAPSHOT** candidate preferred when building from this checkout). The remote JSON contract is unchanged.
- Target framework: `net10.0`. The .NET 8 reference implementation remains the published 0.5.0 client.
- The client rejects responses with an unsupported `contractVersion` and ignores unknown additive fields. Contract notes: [`../docs/migration.md`](../docs/migration.md).

## Build and test

```bash
cd dotnet
dotnet restore
dotnet build
dotnet test
```

Shared wire fixtures live in `dotnet/fixtures/` (`requests/` and `responses/`) and are validated by both Java and .NET tests. Most tests use in-memory HTTP stubs. For a **live cross-runtime** check against a running Java evaluation service, set:

```bash
export AI_SENTINEL_E2E_SERVICE_URL=http://127.0.0.1:8080
export AI_SENTINEL_E2E_API_KEY=your-test-key
dotnet test --filter "FullyQualifiedName~LiveCrossRuntimeE2ETests"
```

The Java host must have `ai.sentinel.evaluation.server.enabled=true` and a matching API key. When the environment variables are unset, live tests skip. A skipped live suite is not interoperability evidence; CI starts a local Java demo and fails if live tests skip.

## Installation

Reference the library project or package:

```xml
<ProjectReference Include="path/to/AI.Sentinel.AspNetCore.csproj" />
```

Register in `Program.cs`:

```csharp
builder.Services.AddAuthentication(...); // host responsibility
builder.Services.AddAuthorization();
builder.Services.AddAiSentinel(builder.Configuration);

app.UseAuthentication();
app.UseAuthorization();
app.UseAiSentinel(); // after authentication populates HttpContext.User
```

## Middleware pipeline order

The adapter reads trusted identity from `HttpContext.User`. Register middleware **after** host authentication/authorization middleware when both are used:

```text
UseAuthentication()
    ↓
UseAuthorization()      // optional; required for [Authorize] / RequireAuthorization()
    ↓
UseAiSentinel()
    ↓
MapEndpoints()
```

AI-Sentinel does **not** authenticate end users. It only consumes the principal established by the host.

## Configuration (`AiSentinel` section)

| Setting | Description |
|---------|-------------|
| `Enabled` | When `false`, middleware is a no-op |
| `ServiceUrl` | Remote service base URL |
| `ApiKey` | Sent as `X-AI-Sentinel-Api-Key` (never logged) |
| `EvaluationPath` | Default `/ai-sentinel/v1/evaluation` |
| `ConnectTimeoutMilliseconds` | TCP connect timeout |
| `ReadTimeoutMilliseconds` | HTTP read timeout |
| `IdentityClaimType` | Claim used for `identityKey` (default NameIdentifier) |
| `DenyStatusCode` | HTTP status when `proceed=false` (default 429) |
| `RequireHttps` | Rejects non-HTTPS URLs except loopback HTTP for tests |
| `IncludeSafeHeaders` | Includes only a small allowlist of bounded non-sensitive headers; excludes credentials, token-like headers, and raw forwarding/proxy identity headers |

Server-owned settings (thresholds, MONITOR/ENFORCE mode, baselines, quarantine) remain on the Java service.

## MONITOR-first deployment

1. Integrate middleware with `Enabled=true` while the server runs in MONITOR posture
2. Observe decisions via logs/metrics
3. Tune server policy using real traffic
4. Only then consider enforcement

The sample app (`samples/AI.Sentinel.AspNetCore.Sample`) demonstrates MONITOR-first configuration against a local Java service.

## Identity mapping

- Authenticated `HttpContext.User` → `identityKey` from configured claim (default `NameIdentifier`)
- Missing authentication → `identityType=ANONYMOUS`, blank `identityKey` (contract-supported; see limitation below)
- Client-supplied identity headers are **not** trusted by default
- `remoteAddress` comes from `HttpContext.Connection.RemoteIpAddress`; configure ASP.NET Core `ForwardedHeadersMiddleware` with trusted proxies if the host needs proxy-derived client IPs. Raw `X-Forwarded-*`, `Forwarded`, and `X-Real-IP` request headers are not forwarded as contract metadata.

**Anonymous limitation:** All unauthenticated requests share the same empty `identityKey` with `identityType=ANONYMOUS`. The Java engine may therefore treat them as one anonymous behavioral subject. Host applications should authenticate users before sensitive endpoints, or disable the adapter for routes that must not share anonymous baselines.

## Failure behavior

Transport/client failures produce a single synthetic `REMOTE_EVALUATION_FAILURE` response used for **fail-open proceed**:

- Host-visible fields may include `action=ALLOW` and `proceed=true` so the pipeline can continue
- No fabricated BLOCK/QUARANTINE/THROTTLE or maximum risk scores
- One HTTP attempt per evaluation (no automatic retry)

This is an **evaluation-client failure** result for the host to observe — it is **not** a trusted engine `ALLOW` risk decision (`REMOTE_EVALUATION_FAILURE ≠ trusted engine ALLOW`). Middleware treats `REMOTE_EVALUATION_FAILURE` as fail-open proceed (continue).

Auth rejection (HTTP 401/403) ignores any response body and still yields `REMOTE_EVALUATION_FAILURE` (outcome `AUTH_REJECTED`). Unknown `action` values and unsupported `contractVersion` do **not** silently become successful trusted ALLOW decisions.

## Cross-runtime reliability evidence

Shared wire fixtures under [`fixtures/`](fixtures/) (`requests/`, `responses/`) are validated by both Java and .NET tests. Covered cases include:

| Case | Expected client behavior |
|------|--------------------------|
| Known-good ALLOW/MONITOR/BLOCK/… fixtures | Validated success |
| Minimal older-compatible ALLOW fixture | Validated success |
| Additive unknown JSON fields | Ignored; success when known fields valid |
| Unsupported `contractVersion` | `REMOTE_EVALUATION_FAILURE` / `VERSION_MISMATCH` |
| Unknown `action` enum | `REMOTE_EVALUATION_FAILURE` / malformed (not trusted ALLOW) |
| HTTP 401/403 (even with success-shaped body) | `REMOTE_EVALUATION_FAILURE` / `AUTH_REJECTED` |
| Malformed 2xx JSON / invalid numeric fields | `REMOTE_EVALUATION_FAILURE` / malformed |
| HTTP 5xx / connection / cancel | `REMOTE_EVALUATION_FAILURE` (transport/HTTP outcomes) |

**Claim boundary:** repository-controlled interoperability tests ≠ production cross-runtime validation. The reference ASP.NET adapter ≠ a universal supported .NET SDK ecosystem.

## Action handling

| Action | Adapter behavior |
|--------|------------------|
| ALLOW / MONITOR | Continue pipeline when `proceed=true` |
| THROTTLE / BLOCK / QUARANTINE | Deny with configured status when `proceed=false` |
| REMOTE_EVALUATION_FAILURE | Fail-open proceed (continue; ≠ trusted ALLOW) |

`proceed` from the server is authoritative; the adapter validates action/proceed consistency.

## Observability

OpenTelemetry-style meters under `AI.Sentinel.AspNetCore` with bounded labels (`action`, `outcome`). High-cardinality values (user id, correlation id, raw paths) are not used as metric dimensions.

## Known limitations

- No local Java-style fallback when remote service is unavailable
- No OAuth/mTLS for API key transport in this reference client
- THROTTLE is not implemented as an artificial delay; enforcement maps to HTTP denial when `proceed=false`
- Remote cancellation is not guaranteed once the HTTP request is in flight

## Sample

```bash
# Terminal 1: start Java AI-Sentinel with remote evaluation enabled
# Terminal 2:
cd dotnet/samples/AI.Sentinel.AspNetCore.Sample
dotnet run
```

Set `AiSentinel:ApiKey` via environment or user secrets — never commit secrets.
