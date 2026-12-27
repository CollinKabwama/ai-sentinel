# Identity and agent security architecture

This document describes **proposed** architectural evolution for AI-Sentinel’s approved expansion into machine identity and AI agent security. It is not a description of shipped runtime behaviour.

Current implemented architecture remains [`ARCHITECTURE.md`](../../ARCHITECTURE.md). Published 0.6.0 behaviour remains the compatibility baseline.

**Status:** conceptual / planned. No Maven modules named here have been created. No runtime behaviour has changed.

## Current-state facts

The published framework already provides:

- one Java behavioural risk engine in `ai-sentinel-core`;
- Spring Boot / Servlet and remote-evaluation adapters;
- hashed request identity and optional `IdentityContext` with authentication, session, trust and risk signals;
- evaluation contracts with pseudonymous `identityKey` and optional `identityType` values such as `HASH` and `ANONYMOUS`;
- MONITOR default and public actions `ALLOW`, `MONITOR`, `THROTTLE`, `BLOCK`, `QUARANTINE`;
- offline evaluation, provenance-oriented evidence practices and optional Redis/Kafka integration.

The published framework does **not** currently classify identities as human, machine or agent; record trusted delegation chains; ingest tool-invocation telemetry; or evaluate Model Context Protocol traffic.

## Design goals

1. Reuse the existing behavioural risk engine.
2. Keep scoring separate from enforcement.
3. Preserve backward compatibility with current identity and evaluation contracts.
4. Keep agent and machine-identity features optional.
5. Remain provider-neutral. No mandatory model vendor or external LLM inference.
6. Minimise sensitive data. Do not require raw prompts, credentials or reasoning traces.
7. Treat integrating-application or identity-provider metadata as more trustworthy than agent-generated assertions.
8. Require evaluation evidence before any new detector becomes default behaviour.

## Conceptual components

These are design candidates, not committed artifacts.

| Conceptual component | Role | Likely reuse |
|---|---|---|
| Shared behavioural risk engine | Score identity activity against baselines and policy | Existing `SentinelDecisionEngine` |
| Identity context abstraction | Represent principal, session, tenant and identity class | Extend existing `IdentityContext` rather than replace it |
| Machine identity context | Service, application and workload identity attributes | Optional context fields / adapters |
| Agent context abstraction | Agent, task, delegation and approval context | Optional context supplied by the host |
| Common telemetry event contracts | Privacy-minimised activity records | Extend evaluation-event practices; version schemas |
| Behavioural feature extraction | Convert telemetry into comparable features | Existing extractor SPI / replacement beans |
| Policy evaluation | Map risk and context to decisions | Existing policy engine plus optional host policy |
| Delegation context | Delegating principal, scope and expiration | Host-supplied, not agent-asserted |
| Tool invocation telemetry | Tool identifiers, categories, outcomes, counts | New event fields; not raw arguments |
| Resource consumption telemetry | Duration, invocation and token-like counters | Aggregate metrics, not prompt content |
| Explanation and audit evidence | Human-readable and structured reasons | Existing explanation/telemetry path |
| Evaluation adapters | Offline and partner-operated evaluation | Existing Evaluation Kit and BYO contracts |
| Framework integrations | Host adapters | Existing starter and remote API; later optional adapters |

```mermaid
flowchart TB
    Host[Integrating application or identity provider]
    Adapter[Optional identity / agent / MCP adapter]
    Context[Identity and delegation context]
    Telemetry[Minimised telemetry events]
    Engine[Shared behavioural risk engine]
    Policy[Policy and optional approval hooks]
    Evidence[Explanation and audit evidence]
    Eval[Offline and partner evaluation]

    Host --> Adapter
    Adapter --> Context
    Adapter --> Telemetry
    Context --> Engine
    Telemetry --> Engine
    Engine --> Policy
    Engine --> Evidence
    Telemetry --> Eval
    Evidence --> Eval
```

## Proposed module names

The following names are architectural candidates only:

| Candidate | Proposed responsibility | Recommendation |
|---|---|---|
| `ai-sentinel-core` | Shared engine, identity contracts, evaluation contracts | Retain as the only scoring engine |
| `ai-sentinel-spring-boot-starter` | Existing application integration | Retain; do not require agent features |
| `ai-sentinel-agent` | Optional agent/machine telemetry and context helpers | Consider only if core contracts become too broad |
| `ai-sentinel-mcp` | Optional MCP telemetry adapter | Consider only after protocol boundaries are verified |
| `ai-sentinel-agent-evaluation` | Agent fixtures and evaluation helpers | Prefer extending existing evaluation tooling first |

Do not assume each conceptual component needs a separate Maven artifact. Prefer existing extension points, optional adapters and additive contracts when they keep the core framework-independent and avoid a second scoring engine.

## Dependency direction

```text
optional adapters  ->  identity/agent contracts  ->  ai-sentinel-core engine
host applications  ->  existing starter or remote API
evaluation tooling ->  contracts and engine; never the reverse
```

Adapters may depend on core contracts. Core must not depend on MCP SDKs, model-provider SDKs or agent frameworks.

## Compatibility

- Existing `identityKey` / `identityType` evaluation contracts remain valid.
- Unknown or unclassified identities must continue to evaluate.
- New fields should be optional and versioned.
- Existing users must be able to ignore agent functionality.
- Do not add public `EnforcementAction` values without a separate compatibility review.
- Approval-required outcomes should start as application-controlled policy or explanation metadata if the existing action set is insufficient.

## Optional integration boundaries

| Boundary | Rule |
|---|---|
| Human identity path | Remains the default published path |
| Machine identity path | Optional classification and profiles |
| Agent path | Optional; recommended first use is MONITOR |
| MCP path | Optional, limited and version-bounded |
| Evaluation path | Offline or partner-local; not a production enforcement claim |

## Provider neutrality

Agent monitoring must not require a specific model provider, hosted inference service or prompt format. Model identifiers, if present, are optional telemetry.

## Testing implications

- Contract tests for identity classification and agent telemetry schemas.
- Backward-compatibility tests against current evaluation events.
- Data-minimisation tests proving prompts, tokens and credentials are not required.
- MONITOR-mode tests proving no default agent enforcement.
- Failure tests for missing identity, missing telemetry and unverified assertions.
- Evaluation fixtures for legitimate, high-volume, cold-start and abnormal agent activity.

## Public API implications

v0.7.0 should prefer documented contracts and additive types. v0.8.0 may introduce optional monitoring APIs. Breaking changes require explicit migration notes. Experimental APIs must be labelled experimental.

## Trust model

```mermaid
flowchart LR
    App[Application or IdP supplied authority]
    AgentClaim[Agent-generated assertion]
    Sentinel[AI-Sentinel evaluation]
    App -->|trusted input if the host authenticates it| Sentinel
    AgentClaim -->|untrusted unless independently verified| Sentinel
```

AI-Sentinel evaluates behaviour. It does not become an identity provider, authorisation server or MCP host.
