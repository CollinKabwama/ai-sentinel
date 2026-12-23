# Agent security research agenda

This agenda preserves the existing three-manuscript research programme and adds proposed directions for machine identity and AI agent security.

It does not claim novelty, publication, acceptance or peer review. The existing manuscripts remain the research basis for [v0.9.0](../releases/0.9.0/PLAN.md). No paper status is asserted here beyond the repository’s existing research-integration commitments.

Existing reusable infrastructure includes the behavioural engine, statistical baselines, Isolation Forest evaluation, Evaluation Kit contracts, deterministic replay, ground-truth separation, MONITOR-mode operation and historical evidence verification.

## Existing research preservation

| Existing study | Engineering destination | Constraint |
|---|---|---|
| Self-gated baseline learning | v0.9.0 | Preserve the current statistical scorer as reference |
| Behavioural baseline maturity | v0.9.0 | Diagnostics first; no silent enforcement change |
| Feature selection and evidence fusion | v0.9.0 | Promotion requires repeatable benefit and documented limitations |

Findings from human-oriented API traffic must not be assumed to generalise to agents or machine identities.

## Proposed research directions

### 1. Continuous behavioural risk assessment for autonomous AI agents

- **Research question:** Can per-agent behavioural baselines distinguish authorised autonomous activity from unexpected tool or resource use under documented conditions?
- **Technical motivation:** Agents act in multi-step loops that ordinary request-rate rules may miss.
- **Reusable infrastructure:** Identity-keyed baselines, policy mapping, evaluation replay.
- **Methodology:** Synthetic and authorised agent traces; labelled scenarios where ground truth exists; MONITOR-only observation.
- **Dataset requirements:** Minimised agent telemetry; no raw prompts.
- **Metrics:** Coverage, alert volume, delay, and classification metrics only with labels.
- **Limitations:** Synthetic agents are not production efficacy.
- **Reproducibility:** Versioned fixtures, seeds and provenance.
- **Engineering application:** v0.8.0 agent monitoring.
- **Release dependencies:** v0.7.0 telemetry foundations.

### 2. Delegated identity misuse in authenticated AI systems

- **Research question:** Can trusted delegation context reveal activity outside granted authority?
- **Motivation:** Agents often act for a human or service principal.
- **Reusable infrastructure:** Identity context and policy explanations.
- **Methodology:** Compare host-supplied authority with observed actions.
- **Dataset requirements:** Delegating principal, agent identity, scope and expiration from a trusted supplier.
- **Metrics:** Boundary-violation detection and false alarms on legitimate delegated work.
- **Limitations:** Agent self-description is not trusted authority.
- **Reproducibility:** Record authority source separately from agent claims.
- **Engineering application:** v0.8.0 delegated-authority monitoring.
- **Release dependencies:** v0.7.0 identity classification foundations.

### 3. Behavioural monitoring of MCP tool invocations

- **Research question:** Can minimised MCP tool telemetry support useful behavioural baselines without collecting sensitive arguments?
- **Motivation:** Tool invocation is a primary agent action surface.
- **Reusable infrastructure:** Endpoint-aware evaluation and audit events.
- **Methodology:** Limited protocol fixtures; monitor-only hooks.
- **Dataset requirements:** Tool identifiers, categories, outcomes, timestamps.
- **Metrics:** Unexpected-tool detection, overhead, missing-telemetry rates.
- **Limitations:** MCP implementations and versions differ; no universal support claim.
- **Reproducibility:** Record protocol revision under test.
- **Engineering application:** v0.8.0 limited MCP integration.
- **Release dependencies:** Verified protocol boundaries.

### 4. Baseline maturity and cold-start challenges for AI agents

- **Research question:** How should new or short-lived agents be scored before a stable baseline exists?
- **Motivation:** Agent instances may be ephemeral.
- **Reusable infrastructure:** Warm-up, baseline maturity diagnostics.
- **Methodology:** Cold-start fixtures and sparse-history evaluation.
- **Dataset requirements:** Creation time, observation counts, task class.
- **Metrics:** Early false alarms, coverage, confidence diagnostics.
- **Limitations:** Population fallback may hide agent-specific risk.
- **Reproducibility:** Fixed cold-start corpora.
- **Engineering application:** v0.8.0 evaluation and v0.9.0 maturity work.
- **Release dependencies:** Agent identity representation.

### 5. Explainable behavioural risk assessment for machine identities

- **Research question:** Can service and workload anomalies be explained in operator terms without treating automation as human behaviour?
- **Motivation:** Machine identities have scheduled and bursty legitimate patterns.
- **Reusable infrastructure:** Existing explanation and risk-factor reporting.
- **Methodology:** Compare human and machine baselines separately.
- **Dataset requirements:** Identity class, schedule context, resource categories.
- **Metrics:** Explanation usefulness, false-positive review outcomes.
- **Limitations:** Explanations are not incident confirmation.
- **Reproducibility:** Store contributing signals with each evaluated decision.
- **Engineering application:** v0.8.0 machine identity profiles.
- **Release dependencies:** Identity classification.

### 6. Task-aware behavioural monitoring of autonomous systems

- **Research question:** Does task-scoped context reduce false alarms during legitimate multi-step workflows?
- **Motivation:** The same tool may be normal in one task and unexpected in another.
- **Reusable infrastructure:** Endpoint and session context.
- **Methodology:** Task-labelled workflows versus unconstrained activity.
- **Dataset requirements:** Task identifiers and approved resource categories from the host.
- **Metrics:** False-positive reduction and missed out-of-task activity.
- **Limitations:** Hosts may not supply reliable task context.
- **Reproducibility:** Separate missing-context cases.
- **Engineering application:** v0.8.0 task awareness.
- **Release dependencies:** Agent telemetry foundations.

### 7. Resource consumption anomaly detection in AI applications

- **Research question:** Can invocation, duration and consumption counters identify abnormal agent resource use?
- **Motivation:** Cost and availability risk may appear before data exfiltration.
- **Reusable infrastructure:** Rate and volume features.
- **Methodology:** Budgeted legitimate workloads versus runaway loops.
- **Dataset requirements:** Counts, durations and aggregate consumption; no prompt text.
- **Metrics:** Detection delay, alert volume, overhead.
- **Limitations:** Provider billing units differ.
- **Reproducibility:** Disclose measurement units.
- **Engineering application:** v0.8.0 resource protection.
- **Release dependencies:** Optional consumption telemetry.

### 8. Privacy-preserving behavioural evaluation in critical infrastructure environments

- **Research question:** Can organisations evaluate AI-Sentinel locally on authorised data without transferring raw operational records?
- **Motivation:** External evaluation must respect data-minimisation constraints.
- **Reusable infrastructure:** BYO dataset contracts, aggregate reporting, provenance.
- **Methodology:** Partner-controlled local evaluation packages.
- **Dataset requirements:** Pseudonymous identifiers and approved fields only.
- **Metrics:** Completeness of suitability diagnostics and reproduction success.
- **Limitations:** Local evaluation is not an operational pilot.
- **Reproducibility:** Package fingerprints and environment records.
- **Engineering application:** v0.7.0 partner evaluation.
- **Release dependencies:** External dataset mapping.

### 9. Comparative behavioural modelling of human and machine identities

- **Research question:** Do human-derived features and thresholds remain appropriate for service accounts and workloads?
- **Motivation:** Shared engines are desirable; shared assumptions may not be.
- **Reusable infrastructure:** Feature schema, statistical scorer, Isolation Forest evaluation.
- **Methodology:** Matched experiments across identity classes.
- **Dataset requirements:** Labelled identity class and comparable activity windows.
- **Metrics:** Separate false-positive and coverage results by class.
- **Limitations:** Mixed populations can conceal class-specific failure.
- **Reproducibility:** Report results by identity class.
- **Engineering application:** v0.8.0 profiles and v0.9.0 generalisation checks.
- **Release dependencies:** Identity classification.

### 10. Operational validation of agent security monitoring

- **Research question:** Under authorised MONITOR operation, is agent monitoring operationally usable?
- **Motivation:** Laboratory fixtures do not establish operational value.
- **Reusable infrastructure:** MONITOR mode, actuator/telemetry, pilot checklists.
- **Methodology:** Controlled integration exercises and, where authorised, independent evaluation.
- **Dataset requirements:** Organisation-controlled telemetry and operator feedback.
- **Metrics:** Alert usefulness, missing-context rates, operational overhead.
- **Limitations:** No external pilot is complete without evidence.
- **Reproducibility:** Record scope, authorisation and limitations.
- **Engineering application:** v0.8.0 independent validation and later operational claims.
- **Release dependencies:** Optional agent monitoring and partner evaluation.

## Dataset and independent evaluation notes

Prefer synthetic fixtures, organisation-authorised local datasets and aggregate findings. Classification metrics require ground truth. Unlabelled data may support distribution, coverage and alarm-rate analysis only.

Potential collaboration categories include government agencies, universities, cybersecurity research laboratories, financial institutions, cloud service providers, critical infrastructure operators, open-source communities and AI application developers. These are potential collaborators. This agenda does not imply existing partnerships.
