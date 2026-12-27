# v0.7.0 — External Evaluation Readiness and AI Agent Foundations

**Status: Planned.** Not implemented.

Authority: [roadmap](../../ROADMAP.md). Acceptance: [READINESS.md](READINESS.md). Architecture context: [identity and agent security](../../architecture/identity-and-agent-security.md).

## Objective

Enable independent evaluation on authorised datasets and define foundational contracts for machine identity and AI agent activity. This release does not deliver operational agent protection.

## Current status of prerequisites

Published 0.6.0 provides the platform baseline, evaluation contracts, BYO dataset evaluation and historical evidence rules. General external log ingestion, identity classification and agent telemetry are not shipped.

## Work packages

Each package is independently reviewable. Status is Planned unless noted.

### External dataset ingestion and mapping

- **Objective:** Convert authorised external records into existing evaluation contracts.
- **Scope:** CSV/JSONL adapters, field mapping, timestamp and endpoint normalisation, pseudonymous identity mapping, ordering validation, missing and invalid record handling, quality reporting, deterministic conversion, labelled and unlabelled support.
- **Prerequisites:** Current evaluation-event and BYO dataset contracts.
- **Proposed technical changes:** Documented mapping workflow and representative examples. No production enforcement change.
- **Dependencies:** Privacy-preserving evaluation rules.
- **Deliverables:** Adapter, mapping examples, quality report.
- **Acceptance:** A clean-checkout example maps successfully; invalid records are reported, not silently repaired.
- **Tests:** Deterministic conversion, missing-field and invalid-record cases.
- **Documentation:** Supported formats and limitations.
- **Exclusions:** Unbounded connector catalogue; raw production-data collection.
- **Status:** Planned.

### Dataset suitability assessment

- **Objective:** Tell evaluators whether a dataset can support the intended analysis.
- **Scope:** Minimum requirements, event types, feature availability, identity consistency, temporal coverage, history availability, representativeness, label quality, metric guidance, authentication-only and post-authentication API guidance.
- **Prerequisites:** Mapping package.
- **Proposed technical changes:** Suitability checklist and machine-readable diagnostics.
- **Dependencies:** Mapping outputs.
- **Deliverables:** Suitability report and operator guidance.
- **Acceptance:** Missing features are reported without fabricated values.
- **Tests:** Labelled, unlabelled, sparse and incomplete fixtures.
- **Documentation:** Dataset-category guidance.
- **Exclusions:** Claims of operational efficacy from suitability alone.
- **Status:** Planned.

### Privacy-preserving partner evaluation

- **Objective:** Let organisations evaluate locally.
- **Scope:** Partner-controlled execution, local processing, minimisation, pseudonyms, aggregate reports, redaction, retention, sensitive-field exclusion, reproducible packages.
- **Prerequisites:** Mapping and suitability.
- **Proposed technical changes:** Local evaluation package and aggregate reporting format.
- **Dependencies:** Provenance package.
- **Deliverables:** Partner workflow documentation and executable local package.
- **Acceptance:** An external organisation can follow the local instructions without sending raw data to maintainers.
- **Tests:** Redaction and aggregate-report checks.
- **Documentation:** Retention and deletion responsibilities.
- **Exclusions:** Hosted evaluation service.
- **Status:** Planned.

### Execution provenance

- **Objective:** Identify exactly what produced an evaluation result.
- **Scope:** Software and detector version, configuration identity, dataset fingerprint, seed, parameters, artifact inventory, environment, reproduction instructions, historical artifact preservation.
- **Prerequisites:** Existing evidence-integrity rules.
- **Proposed technical changes:** Machine-readable manifests that do not rewrite historical references.
- **Dependencies:** None beyond current evaluation outputs.
- **Deliverables:** Provenance manifest and reproduction instructions.
- **Acceptance:** Provenance identifies the executing release; historical artifacts remain unchanged.
- **Tests:** Manifest completeness and overwrite protection.
- **Documentation:** Evidence handling.
- **Exclusions:** Relabelling historical evidence.
- **Status:** Planned.

### Research reproducibility

- **Objective:** Make the existing research programme independently executable.
- **Scope:** Scenario generation, harnesses, reference scorers, analysis scripts, configurations, summary tables, figures, artifact inventory, dataset attribution, limitations.
- **Prerequisites:** Existing manuscripts and experimental implementations.
- **Proposed technical changes:** Versioned research artifact index.
- **Dependencies:** Provenance.
- **Deliverables:** Reproduction instructions and artifact map.
- **Acceptance:** Selected experiments reproduce from a clean environment.
- **Tests:** Clean-environment reproduction of selected experiments.
- **Documentation:** Public versus unavailable materials.
- **Exclusions:** Changing runtime defaults from research code.
- **Status:** Planned.

### Performance benchmarking

- **Objective:** Establish representative performance evidence for the current platform.
- **Scope:** Current-version, in-process, remote, serialisation, Redis, Kafka, concurrency, throughput, latency distributions, resources, repeatability, environment disclosure.
- **Prerequisites:** Published 0.6.0 artifacts.
- **Proposed technical changes:** Documented benchmark runs; no production SLA claims.
- **Dependencies:** Benchmark module and deployment profiles.
- **Deliverables:** Version-specific performance report.
- **Acceptance:** Measurements are reproducible and environmentally disclosed.
- **Tests:** Repeat runs on a declared environment.
- **Documentation:** Methodology and limitations.
- **Exclusions:** Detection-quality claims.
- **Status:** Planned.

### Contributor and researcher experience

- **Objective:** Make contribution and independent evaluation practicable.
- **Scope:** Detector examples, evaluation workflows, external dataset onboarding, research contribution guidance, reproducible environments, independent installation verification.
- **Prerequisites:** Mapping and evaluation docs.
- **Proposed technical changes:** Examples and onboarding checks only.
- **Dependencies:** Existing contributor docs.
- **Deliverables:** Contribution and onboarding documentation.
- **Acceptance:** A first-time researcher can reproduce the documented workflow.
- **Tests:** Independent first-time-user review.
- **Documentation:** Update contributor and evaluation indexes.
- **Exclusions:** New default detectors.
- **Status:** Planned.

### Operational pilot preparation

- **Objective:** Prepare, not claim, later authorised MONITOR evaluation.
- **Scope:** Monitor-only procedures, pilot templates, success and operational acceptance criteria, privacy requirements, suitability checklists, reporting, evidence collection.
- **Prerequisites:** MONITOR deployment guidance.
- **Proposed technical changes:** Documentation and templates.
- **Dependencies:** Partner evaluation package.
- **Deliverables:** Pilot preparation pack.
- **Acceptance:** Preparation materials exist; no pilot is recorded as complete without evidence.
- **Tests:** Checklist completeness review.
- **Documentation:** Separate preparation from completed external evaluation.
- **Exclusions:** Unauthorised operational data collection.
- **Status:** Planned.

### Identity classification foundations

- **Objective:** Represent human, machine, agent and unknown identities without breaking current contracts.
- **Scope:** Classification, provenance, principal, delegating, agent, application, workload, session, task and tenant context.
- **Prerequisites:** Current `identityKey` / `identityType` contracts.
- **Proposed technical changes:** Additive, optional contract fields or companion records.
- **Dependencies:** Compatibility tests.
- **Deliverables:** Proposed identity contract and compatibility notes.
- **Acceptance:** Existing identity contracts remain compatible; unknown types remain evaluable.
- **Tests:** Classification and backward-compatibility tests.
- **Documentation:** Trust boundaries for supplied identity class.
- **Exclusions:** Identity-provider functionality.
- **Status:** Planned.

### AI agent telemetry foundations

- **Objective:** Define a minimised agent event model.
- **Scope:** Execution, task, delegation, tool, resource, timing, counts, outcomes, optional model identifiers, approval and policy context.
- **Prerequisites:** Identity classification foundations.
- **Proposed technical changes:** Schema documentation and validation fixtures.
- **Dependencies:** Data-minimisation rules.
- **Deliverables:** Telemetry contract and examples.
- **Acceptance:** Contracts are defined and tested; prompts, credentials and tokens are not required.
- **Tests:** Schema validation and sensitive-field exclusion.
- **Documentation:** Trusted versus unverified metadata.
- **Exclusions:** Raw prompt or reasoning-trace collection.
- **Status:** Planned.

### AI agent evaluation foundations

- **Objective:** Make later agent detection research executable.
- **Scope:** Synthetic agent datasets, legitimate workflows, abnormal scenarios, benign change, cold start, fixtures, classification tests, minimisation tests, schema tests, baseline compatibility tests.
- **Prerequisites:** Telemetry and identity contracts.
- **Proposed technical changes:** Evaluation fixtures only.
- **Dependencies:** Existing Evaluation Kit practices.
- **Deliverables:** Reproducible agent fixtures.
- **Acceptance:** Fixtures run through documented evaluation workflows.
- **Tests:** Fixture integrity and ground-truth separation.
- **Documentation:** Fixture limitations.
- **Exclusions:** Production detection claims.
- **Status:** Planned.

### Standards and research mapping

- **Objective:** Record relevant external guidance without claiming compliance.
- **Scope:** NIST, OWASP, MITRE ATLAS and CISA sources listed below.
- **Prerequisites:** Primary-source verification.
- **Proposed technical changes:** Documentation only.
- **Dependencies:** None.
- **Deliverables:** Mapping table with verification status.
- **Acceptance:** No certification or endorsement claim.
- **Tests:** Documentation review.
- **Documentation:** Source links and pending items.
- **Exclusions:** Formal compliance statements.
- **Status:** Planned.

## Standards mapping record

Verification date for this documentation revision: 2026-12-22. This is an assessment aid, not a compliance claim.

| Source | Observed publication | Applicability | Mapping status |
|---|---|---|---|
| NIST SP 800-207, Zero Trust Architecture | Final, August 2020; DOI 10.6028/NIST.SP.800-207 | Continuous evaluation of authenticated subjects; AI-Sentinel is not itself a Zero Trust architecture | Source verified; detailed control mapping pending |
| NIST AI RMF 1.0 (NIST AI 100-1) | Final, January 2023 | Voluntary AI risk-management concepts | Source verified; detailed mapping pending |
| NIST draft successor risk-management framework | Draft published 2026-12-09; comments requested | Possible future revision of AI RMF guidance | Pending final publication |
| NCCoE Software and Agent Identity and Authorization project | Concept paper and later comment summary; project not a final practice guide | Agent identity and authorisation | Source verified; project outputs pending |
| OWASP Top 10 for Agentic Applications 2026 | Published 2025-12-09 | Agent goal, tool, identity and oversight risks | Source verified; detailed mapping pending |
| OWASP API Security Top 10 2023 | Published 2023 | API identity and resource-consumption risks | Source verified; detailed mapping pending |
| MITRE ATLAS | Living knowledge base at atlas.mitre.org | Adversarial techniques involving AI systems | Source verified; technique mapping pending |
| CISA Careful Adoption of Agentic AI Services | Guidance page revised 2026-12-11 | Agent identity, privilege, behavioural and oversight risks | Source verified; detailed mapping pending |
| Model Context Protocol specification | Public revision 2026-07-28 observed | Later limited MCP integration | Source verified; implementation support not claimed |

## Release boundaries

- Existing evaluation workflows remain reproducible.
- No new agent enforcement behaviour is enabled by default.
- Historical evaluation artifacts remain unchanged.
- Foundational contracts are distinct from v0.8.0 operational monitoring.
