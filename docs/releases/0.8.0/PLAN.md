# v0.8.0 — AI Agent and Machine Identity Security

**Status: Planned.** Not implemented.

Authority: [roadmap](../../ROADMAP.md). Acceptance: [READINESS.md](READINESS.md). Design: [identity and agent security architecture](../../architecture/identity-and-agent-security.md). Prerequisite release: [v0.7.0](../0.7.0/PLAN.md).

## Objective

Introduce optional, independently evaluable monitoring for authenticated AI agents, autonomous systems and non-human identities on the existing behavioural risk engine.

## Mandatory initial capability versus later extension

Mandatory for this release if the release is declared complete:

- optional agent and machine-identity monitoring in MONITOR mode;
- trusted delegation context supplied by the host;
- minimised tool and resource telemetry;
- explainable decisions and documented failure behaviour;
- evaluation fixtures and metrics rules;
- no change to existing scoring defaults.

Advanced extensions that may remain experimental or move later:

- broad MCP implementation coverage;
- multi-agent correlation;
- provider-specific adapters;
- automatic enforcement based on agent signals.

## Work packages

### Agent behavioural monitoring

- **Objective:** Build agent-specific baselines from minimised telemetry.
- **Scope:** Frequency, tool and API distributions, session and task patterns, resource access, deviations, concentration, change indicators.
- **Prerequisites:** v0.7.0 telemetry and identity contracts.
- **Proposed technical changes:** Optional monitoring path on the shared engine.
- **Dependencies:** Evaluation fixtures.
- **Deliverables:** Agent baseline evaluation and explanations.
- **Acceptance:** Legitimate and abnormal fixtures can be evaluated in MONITOR mode.
- **Tests:** Baseline, cold-start and drift fixtures.
- **Documentation:** Operating limits.
- **Exclusions:** Default enforcement; mandatory adoption.
- **Status:** Planned.

### Machine identity security

- **Objective:** Profile service, application and workload identities separately from human users.
- **Scope:** Automated processes, machine-to-machine activity, scheduled context, unexpected resource-access changes, identity-specific explanations.
- **Prerequisites:** Identity classification.
- **Proposed technical changes:** Optional machine-identity profiles.
- **Dependencies:** Shared engine.
- **Deliverables:** Machine-identity evaluation guidance.
- **Acceptance:** Machine identities can be monitored without changing human-identity defaults.
- **Tests:** Scheduled and bursty legitimate automation fixtures.
- **Documentation:** Identity-class limitations.
- **Exclusions:** Replacing IAM or workload identity systems.
- **Status:** Planned.

### Delegated authority monitoring

- **Objective:** Attribute activity to agent and delegating principal using trusted host context.
- **Scope:** Delegation context, scope, task permissions, expiration, resource boundaries, approved actions, chain visibility, auditability.
- **Prerequisites:** Host or identity-provider supplied authority.
- **Proposed technical changes:** Optional delegation context on evaluation.
- **Dependencies:** Trust-model documentation.
- **Deliverables:** Delegation monitoring and audit evidence.
- **Acceptance:** Agent self-asserted authority is not treated as trusted by default.
- **Tests:** Missing, expired and out-of-scope delegation cases.
- **Documentation:** Integrator responsibilities.
- **Exclusions:** AI-Sentinel issuing authority.
- **Status:** Planned.

### Tool invocation governance

- **Objective:** Observe tool use against baselines and policy hooks.
- **Scope:** Tool baselines, operation classes, sensitive categories, frequency, unexpected use, policy integration, audit events, approval integration points.
- **Prerequisites:** Tool telemetry contract.
- **Proposed technical changes:** Optional tool-activity features.
- **Dependencies:** Policy compatibility review.
- **Deliverables:** Tool monitoring evidence.
- **Acceptance:** Unexpected tool use is explainable; raw arguments are not required.
- **Tests:** Known-tool and unexpected-tool fixtures.
- **Documentation:** Sensitive-operation guidance.
- **Exclusions:** Executing tools on behalf of the agent.
- **Status:** Planned.

### Task and context awareness

- **Objective:** Evaluate activity against declared task boundaries.
- **Scope:** Task profiles, workflow boundaries, lifecycle, approved resources, completion state, session continuity, out-of-task activity, explanations.
- **Prerequisites:** Host-supplied task context.
- **Proposed technical changes:** Optional task context.
- **Dependencies:** Missing-context handling.
- **Deliverables:** Task-aware evaluation notes.
- **Acceptance:** Missing task context is visible and does not invent constraints.
- **Tests:** In-task, out-of-task and missing-context cases.
- **Documentation:** Context availability.
- **Exclusions:** Inferring secret task plans from prompts.
- **Status:** Planned.

### Resource and cost protection

- **Objective:** Detect abnormal consumption using aggregate counters.
- **Scope:** Model invocation frequency, token-like consumption, inference resources, tool budgets, duration, per-agent limits, alerts, configurable policies.
- **Prerequisites:** Optional consumption telemetry.
- **Proposed technical changes:** Aggregate resource features.
- **Dependencies:** Unit disclosure.
- **Deliverables:** Resource-policy examples.
- **Acceptance:** Runaway consumption fixtures raise explainable MONITOR findings.
- **Tests:** Budget and duration cases.
- **Documentation:** Provider-unit limitations.
- **Exclusions:** Prompt inspection for cost control.
- **Status:** Planned.

### Data access behaviour

- **Objective:** Observe retrieval volume and category changes with privacy-preserving telemetry.
- **Scope:** Volume, category changes, frequency, concentration, cross-resource changes.
- **Prerequisites:** Resource-category telemetry.
- **Proposed technical changes:** Aggregate access features.
- **Dependencies:** Data minimisation.
- **Deliverables:** Access-behaviour evaluation.
- **Acceptance:** Unusual access concentration is reportable without collecting record contents.
- **Tests:** Volume and category-shift fixtures.
- **Documentation:** Privacy limits.
- **Exclusions:** Content inspection.
- **Status:** Planned.

### Limited MCP integration

- **Objective:** Propose a bounded MCP telemetry integration.
- **Scope:** Tool telemetry, agent identity context, tool metadata, outcomes, policy hooks, monitor-only operation, audit events, examples, compatibility tests.
- **Prerequisites:** Verified protocol revision and host integration point.
- **Proposed technical changes:** Optional adapter, not a core dependency.
- **Dependencies:** v0.7.0 telemetry foundations.
- **Deliverables:** Integration proposal, examples and compatibility notes.
- **Acceptance:** Supported revisions and boundaries are documented; no universal MCP support claim.
- **Tests:** Fixture-based compatibility tests for the documented revision.
- **Documentation:** Protocol version and trust limits.
- **Exclusions:** Acting as an MCP host or claiming all implementations.
- **Status:** Planned.

### Human approval and policy integration

- **Objective:** Support approval-required handling without breaking current decisions.
- **Scope:** Sensitive-action classification, application-controlled workflows, approval correlation, override auditing, explanations, escalation hooks.
- **Prerequisites:** Existing policy model.
- **Proposed technical changes:** Optional policy metadata or host hooks.
- **Dependencies:** Compatibility review of `EnforcementAction`.
- **Deliverables:** Approval integration design and tests.
- **Acceptance:** Existing public actions remain compatible; any new decision representation is optional and documented.
- **Tests:** Compatibility with current ALLOW/MONITOR/THROTTLE/BLOCK/QUARANTINE consumers.
- **Documentation:** Host responsibilities.
- **Exclusions:** Silent enum expansion.
- **Status:** Planned.

### Explainable agent risk

- **Objective:** Explain agent and machine-identity findings.
- **Scope:** Signals, baseline history, confidence, context availability, task and delegation context, policy reasons, missing-telemetry warnings, human-readable and structured evidence.
- **Prerequisites:** Existing explanation path.
- **Proposed technical changes:** Additional explanation fields.
- **Dependencies:** Telemetry completeness indicators.
- **Deliverables:** Explanation schema and examples.
- **Acceptance:** Missing context is disclosed rather than hidden.
- **Tests:** Explanation presence and missing-telemetry cases.
- **Documentation:** Interpretation limits.
- **Exclusions:** Treating explanations as incident confirmation.
- **Status:** Planned.

### Resilience and failure handling

- **Objective:** Define fail behaviour for incomplete agent observation.
- **Scope:** Missing identity, missing telemetry, incomplete delegation, evaluator unavailability, infrastructure failure, duplicates, disorder, partial observation, resource exhaustion.
- **Prerequisites:** Current fail-open and MONITOR semantics.
- **Proposed technical changes:** Documented fallbacks.
- **Dependencies:** Existing failure docs.
- **Deliverables:** Failure-mode table.
- **Acceptance:** Fallback behaviour is documented and tested.
- **Tests:** Each listed failure case.
- **Documentation:** Operator guidance.
- **Exclusions:** Silent fail-closed agent enforcement as a default.
- **Status:** Planned.

### Agent evaluation framework

- **Objective:** Evaluate agent monitoring under documented conditions.
- **Scope:** Legitimate workflows, high-volume automation, cold start, process change, delegation violations, unexpected tools, excessive consumption, unusual access, missing context, benign drift.
- **Prerequisites:** v0.7.0 fixtures.
- **Proposed technical changes:** Evaluation methodology and reports.
- **Dependencies:** Ground-truth rules.
- **Deliverables:** Agent evaluation report format.
- **Acceptance:** Classification metrics are used only with ground truth.
- **Tests:** Metric-availability rules for labelled and unlabelled data.
- **Documentation:** Limitations.
- **Exclusions:** Unlabelled precision/recall claims.
- **Status:** Planned.

### Independent validation

- **Objective:** Prepare independent reproduction and authorised evaluation.
- **Scope:** Local partner evaluation, engineer reproduction, authorised datasets, integration exercises, MONITOR pilot preparation, limitations.
- **Prerequisites:** v0.7.0 partner workflow.
- **Proposed technical changes:** Validation package.
- **Dependencies:** External participation where applicable.
- **Deliverables:** Reproduction and pilot-preparation materials.
- **Acceptance:** No external pilot is marked complete without evidence.
- **Tests:** Independent reproduction of documented fixtures.
- **Documentation:** Evidence boundaries.
- **Exclusions:** Fabricated partnerships.
- **Status:** Planned.

## Release boundaries

Optional functionality; experimental where insufficiently validated; MONITOR recommended first; no mandatory model provider or external LLM; no raw prompts; existing core remains independently usable; existing users need not adopt agent features; scoring defaults unchanged unless separately reviewed.
