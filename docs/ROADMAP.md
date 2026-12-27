# Engineering, research and release roadmap

**Status: v0.6.0 published on 2026-12-21. This document is the canonical forward roadmap.**

This roadmap supersedes older release-order proposals and earlier local strategic trackers where they conflict. Existing engineering history, evaluation evidence and published release records remain unchanged.

- Current published release: **0.6.0** ([GitHub Release](https://github.com/CollinKabwama/ai-sentinel/releases/tag/v0.6.0), [Maven Central starter](https://central.sonatype.com/artifact/dev.aisentinel/ai-sentinel-spring-boot-starter/0.6.0)).
- Release record: [v0.6.0 work plan](releases/0.6.0/PLAN.md).
- Acceptance evidence: [v0.6.0 acceptance gates](releases/0.6.0/READINESS.md).
- Release notes: [v0.6.0 release notes](releases/0.6.0/RELEASE_NOTES_DRAFT.md).
- Next detailed plans: [v0.7.0](releases/0.7.0/PLAN.md) and [v0.8.0](releases/0.8.0/PLAN.md).
- Proposed architecture for the expanded identity scope: [identity and agent security](architecture/identity-and-agent-security.md).
- Research expansion: [agent security research agenda](research/agent-security-research-agenda.md).
- Workstream destinations: [workstream reconciliation](releases/WORKSTREAM_RECONCILIATION.md).
- Runtime documentation continues to describe shipped behaviour, not these targets.

## Interpretation and change control

The roadmap below preserves previously approved engineering, evaluation and research commitments, reallocates them to the revised release sequence, and adds the approved AI agent and machine identity security workstream.

Releases are governed by engineering completion, dependency readiness, acceptance criteria, regression verification, research evidence, compatibility requirements, operational validation where applicable, and maintainer approval. AI-Sentinel may publish more than one release in the same month when those conditions are met. Forward-looking sections do not assign calendar months, quarters, delivery dates or fixed development durations.

Existing capabilities listed under later releases are to be evaluated or extended, not presented as entirely new. No future capability is complete merely because it appears here. External participation is not promised. Research evidence, repository tests, partner evaluation and production adoption remain separate claims.

The maintainer approves scope and version changes and release publication. Work-package completion requires linked evidence and independent review. Future releases remain adjustable; approved changes should record their reason, affected release and evidence in this roadmap and the active release tracker. Historical reference artifacts must not be relabelled or overwritten.

Statuses used here:

| Status | Meaning |
|---|---|
| Released | Published and recorded as a completed release |
| Implementation complete | Engineering work finished; publication may still be recorded separately |
| Release preparation complete | Packaging and publication evidence finished for a published line |
| Planned | Approved forward scope for an upcoming release |
| Proposed | Approved direction whose detailed implementation remains evidence-dependent |
| Experimental | May be implemented for evaluation without becoming default behaviour |
| Research candidate | Requires comparative research evidence before adoption |
| Evidence-dependent | Progression depends on measured results rather than a predetermined feature list |
| Deferred | Explicitly retained but not allocated to the current release sequence |

## Strategic identity scope

AI-Sentinel remains an identity-centric behavioural risk framework. The approved expansion covers three related identity areas that share one evaluation-first engineering foundation.

### Pillar 1 — Human identity security

Post-authentication behavioural monitoring of authenticated human users, including abnormal account activity, identity-specific baselines, behavioural drift, contextual risk assessment, continuous access-risk evaluation, false-positive management and explainable behavioural anomalies.

### Pillar 2 — Machine identity security

Behavioural risk for authenticated non-human identities: service accounts, application identities, workload identities, API clients, automated processes, scheduled workloads, machine-to-machine communication and delegated service identities.

### Pillar 3 — AI agent security

Behavioural monitoring of autonomous and semi-autonomous systems that interact with applications, tools, APIs and digital resources. This includes delegated authority, agent identity attribution, task-scoped authorisation, tool invocation, resource consumption, behavioural drift, human approval, multi-step activity, explainable agent risk, Model Context Protocol integration and independent agent security evaluation.

Shared foundations, where technically appropriate, are behavioural risk evaluation, statistical analysis, machine learning, policy evaluation, identity context, evaluation infrastructure, observability, research reproducibility and evidence integrity. The expansion must not create a second product or a duplicate scoring engine.

v0.6.0 remains a platform and maintenance release. AI agent functionality is not part of the published 0.6.0 scope.

## Agreed roadmap

The revised sequence separates platform upgrades, external evaluation readiness, AI agent and machine identity security, research integration, advanced machine learning, ecosystem expansion and stable-release qualification.

It incorporates the findings from the December 2026 independent assessment, the three existing research manuscripts, the published 0.6.0 platform line, and the broader objective of supporting independent evaluation by researchers, government agencies and organisations.

# 1. Release roadmap overview

| Release | Theme | Primary outcome | Status | Readiness criteria |
|---|---|---|---|---|
| v0.5.0 | Existing framework and evaluation infrastructure | Established behavioural engine and evaluation infrastructure | Released | Historical release record |
| **v0.6.0** | Platform Upgrades and Maintenance | Modern supported technology stack without detection-semantic change | Released | Published 2026-12-21; acceptance ledger complete |
| **v0.7.0** | External Evaluation Readiness and AI Agent Foundations | Independent authorised-data evaluation plus identity and agent contracts | Planned | [v0.7.0 readiness](releases/0.7.0/READINESS.md) |
| **v0.8.0** | AI Agent and Machine Identity Security | Optional, independently evaluable agent and machine-identity monitoring | Planned | [v0.8.0 readiness](releases/0.8.0/READINESS.md) |
| **v0.9.0** | Behavioural Intelligence and Research Integration | Measurable research-derived detection improvements | Planned | [v0.9.0 plan](releases/0.9.0/PLAN.md) |
| **v0.10.0** | Advanced Machine Learning and Operational Validation | Evidence that additional models outperform statistical baselines where claimed | Proposed | [v0.10.0 plan](releases/0.10.0/PLAN.md) |
| **v0.11.0** | Ecosystem Expansion and Scalability | Broader integrations and operational environments | Proposed | [v0.11.0 plan](releases/0.11.0/PLAN.md) |
| **v1.0.0-RC1** | Release Qualification and Contract Stabilisation | Independent verification of intended stable contracts | Proposed | [v1.0.0 readiness](releases/1.0.0/READINESS.md) |
| **v1.0.0** | Stable Public Contracts and Operational Maturity | Stable contracts, documented operations and maintenance commitments | Evidence-dependent | [v1.0.0 readiness](releases/1.0.0/READINESS.md) |

The previously proposed v0.5.1 maintenance release was incorporated into v0.6.0. Maintenance releases such as v0.6.1 remain possible when justified by actual maintenance requirements; they are not introduced here as scheduled work.

Additional release candidates may be created if qualification identifies unresolved issues. The first release candidate is not assumed to become v1.0.0 automatically.

---

# 2. Historical project baseline — v0.5.0

The December 2026 independent assessment established the following starting position before the v0.6.0 platform upgrades. These figures are historical assessment results, not current 0.6.0 acceptance counts.

| Capability | Position at assessment |
|---|---|
| Core behavioural engine | Implemented |
| Statistical anomaly detection | Implemented |
| Isolation Forest | Implemented with limited empirical validation |
| Behavioural risk explanations | Implemented |
| MONITOR and ENFORCE policies | Implemented |
| Spring Boot integration | Implemented; later modernised in v0.6.0 |
| .NET reference implementation | Implemented; later modernised in v0.6.0 |
| Redis distributed state | Implemented; additional verification required and later addressed in v0.6.0 |
| Evaluation Kit | Implemented |
| Synthetic dataset generation | Implemented |
| External dataset evaluation | Supported through normalised datasets |
| General external log ingestion | Outstanding |
| Research reproducibility | Partial |
| Performance evidence | Requires refreshing |
| Contributor infrastructure | Established |
| External operational validation | Outstanding |

### Historical engineering and evaluation evidence

| Evidence | Result |
|---|---|
| Java tests reported | 1,472 |
| Test failures | 0 |
| Test errors | 0 |
| Reported skipped tests | 5 |
| Redis multi-client suite | Zero executions during local assessment |
| Evaluation contract checks | 108 passed |
| Level-1 reproduction | Passed |
| Level-3 comparison | Completed |
| Reference baseline verification | Matched |
| External BYO dataset evaluation | Passed within existing contracts |
| Historical reference precision | 1.000 |
| Historical reference recall | 0.603 |
| External production pilot | Not established |

The assessment also confirmed that the latest release, `main` and the published Maven Central version corresponded to v0.5.0 at that time. There was no unreleased development delta then.

---

# 3. Current published baseline — v0.6.0

v0.6.0 is published. It modernised the supported stack and preserved detection methodology and runtime decision semantics. It did not introduce AI agent functionality, new default detectors or new enforcement actions.

Published support: Java 21, Spring Boot 4.2.x / Spring Framework 7.x / Spring Security 7.x, Jackson 3 with required Jackson 2 compatibility for published 0.5.0 constructors, optional Spring Data Redis and Lettuce, optional Kafka, and the .NET 10 reference client. Spring Boot 3 consumers remain on published 0.5.0.

Current identity handling already includes hashed request identity, optional `IdentityContext`, session context, trust and risk signals, and evaluation-event `identityType` values such as `HASH` and `ANONYMOUS`. It does not yet classify human, machine or agent identities, record delegation chains, or ingest agent tool telemetry. Those are later-release foundations.

Default mode remains `MONITOR`. Public enforcement actions remain `ALLOW`, `MONITOR`, `THROTTLE`, `BLOCK` and `QUARANTINE`.

---

# 4. v0.6.0 — Platform Upgrades and Maintenance

**Primary objective**

Modernise the technology stack, resolve existing maintenance issues, strengthen compatibility and establish a reliable engineering foundation for subsequent releases.

This release preserved the existing behavioural detection methodology and runtime decision semantics.

**Publication status:** Released on 2026-12-21. The engineering record below is retained as the approved v0.6.0 scope. Historical planning estimates in the release plan are not forward delivery commitments.

## A. Platform and dependency upgrades

| Component | Pre-upgrade position | Released target |
|---|---|---|
| Spring Boot | 3.2.5 | 4.2.x |
| Spring Framework | 6.x | 7.x |
| Spring Security | 6.x | 7.x |
| Jackson | 2.x where applicable | 3.x where applicable, with Jackson 2 compatibility retained where required |
| Java | 21 | Retain Java 21 |
| .NET | 8 | 10 LTS |
| Maven dependencies | Existing versions | Compatible supported versions |
| Redis dependencies | Existing versions | Compatible supported versions |
| Kafka dependencies | Existing versions | Compatible supported versions |
| Testing frameworks | Existing versions | Compatible supported versions |
| Build plugins | Existing versions | Compatible supported versions |
| GitHub Actions | Existing versions | Supported compatible versions |
| Container dependencies | Existing versions | Compatible supported versions |

Exact versions followed dependency resolution, compatibility testing and vendor-support verification. The selected published versions are recorded in the [v0.6.0 plan](releases/0.6.0/PLAN.md).

### Spring Boot migration

- Establish the existing dependency and compatibility baseline.
- Upgrade through appropriate intermediate Spring Boot versions.
- Migrate Spring Framework and Spring Security integrations.
- Address Jackson compatibility and serialisation changes.
- Update auto-configuration mechanisms where required.
- Verify configuration property binding.
- Verify servlet filters and request processing.
- Verify metrics and Actuator integration.
- Verify Redis and Kafka integration.
- Update Spring Boot demonstration applications.
- Assess continued compatibility with Spring Boot 3 consumers.
- Preserve the framework-independent nature of `ai-sentinel-core`.

### .NET migration

- Upgrade the reference implementation to .NET 10 LTS.
- Update SDK configuration.
- Update compatible NuGet dependencies.
- Verify request and response serialisation.
- Verify remote evaluation contracts.
- Validate timeout and failure handling.
- Execute live interoperability tests against the Java reference service.
- Update .NET installation and integration documentation.

## B. Engineering maintenance and technical debt

- Resolve deprecated API usage.
- Remove obsolete dependencies and unnecessary overrides.
- Resolve dependency conflicts.
- Review unused implementation and duplicate functionality.
- Address relevant compiler and build warnings.
- Improve deterministic build behaviour.
- Review resource management and cleanup.
- Verify configuration validation.
- Review error-handling consistency.
- Improve test reliability.
- Correct outdated version references.
- Review module boundaries and public API exposure.
- Preserve existing public contracts wherever possible.

Technical debt remediation remained directly related to reliability, compatibility and maintainability.

## C. Redis, Docker and distributed-state reliability

The previous assessment identified incomplete execution of the Redis multi-client integration suite and limitations around timeout and fallback behaviour.

Required work included:

- Resolve Redis multi-client test execution.
- Verify Docker-backed integration tests actually execute.
- Verify multiple application clients sharing one Redis backend.
- Validate state consistency across supported clients.
- Verify baseline expiration and state lifecycle.
- Assess Redis timeout behaviour.
- Assess local fallback behaviour and potential state divergence.
- Verify recovery when supporting infrastructure becomes available again.
- Verify resource cleanup.
- Improve visibility of skipped and aborted integration tests.

Broader cluster, high-availability and distributed-scale validation remain part of subsequent releases.

## D. Compatibility and regression testing

- Establish v0.5.0 as the API compatibility comparison baseline.
- Resolve the existing Maven reactor-resolution limitation affecting compatibility verification.
- Run the complete Java test suite.
- Run the complete .NET test suite.
- Execute Docker-backed integration tests.
- Verify Spring Boot application integration.
- Verify Java and .NET interoperability.
- Verify statistical scoring consistency.
- Verify Isolation Forest model loading and inference.
- Verify feature extraction consistency.
- Verify risk normalisation.
- Verify threshold configuration.
- Verify MONITOR and ENFORCE semantics.
- Verify behavioural baseline learning and expiration.
- Verify remote evaluation contracts.
- Reproduce existing evaluation evidence.
- Perform targeted performance regression checks.
- Verify Maven package contents.

### Behavioural compatibility requirements

The following remained unchanged unless a separately reviewed defect required correction.

- Default statistical scoring.
- Existing behavioural features.
- Default behavioural learning policy.
- Default risk thresholds.
- Risk-to-action mapping.
- Default MONITOR behaviour.
- Existing evaluation ground-truth separation.
- Existing supported wire contracts.

## E. Build, CI and release engineering

- Update GitHub Actions workflows.
- Establish the supported Java and .NET test matrix.
- Verify clean-checkout builds.
- Verify dependency resolution.
- Ensure integration tests cannot silently appear successful when no tests execute.
- Verify Maven artifact generation.
- Verify source and documentation packages.
- Verify release version consistency.
- Review Maven Central publishing configuration.
- Verify release automation and rollback documentation.
- Preserve historical release evidence.

## F. Documentation and release preparation

- Update README.
- Update supported platform versions.
- Correct outdated compatibility statements.
- Update installation instructions.
- Update developer and contributor prerequisites.
- Document migration requirements.
- Update example applications.
- Update architecture documentation where affected.
- Correct outdated `SECURITY.md` references.
- Update release documentation.
- Update changelog.
- Prepare GitHub release notes.
- Align the project website.
- Complete independent release verification.

### Explicitly excluded from v0.6.0

- New machine-learning models.
- Changes to default detection algorithms.
- Changes to behavioural learning methodology.
- Changes to scoring thresholds.
- New external dataset adapters.
- Research-derived scoring improvements.
- Feature-schema redesign.
- Major architectural redesign.
- New enforcement capabilities.
- AI agent or machine-identity security functionality.

### Release acceptance criteria

| Requirement | Expected outcome |
|---|---|
| Supported platform migration | PASS |
| Clean Java build | PASS |
| Java regression tests | PASS |
| .NET regression tests | PASS |
| Redis integration | PASS |
| Docker integration | PASS |
| Live interoperability | PASS |
| API compatibility | PASS or explicitly documented migration |
| Historical evaluation reproduction | PASS |
| Behavioural compatibility | PASS |
| Performance regression checks | PASS |
| Package verification | PASS |
| Documentation consistency | PASS |
| Independent release audit | PASS |

Publication evidence is recorded in the [v0.6.0 acceptance ledger](releases/0.6.0/READINESS.md).

---

# 5. v0.7.0 — External Evaluation Readiness and AI Agent Foundations

**Primary objective**

Enable independent organisations, government agencies, researchers and engineering teams to evaluate AI-Sentinel using authorised datasets, while establishing foundational contracts for machine identity and AI agent security.

This release retains every previously approved external-evaluation, reproducibility, benchmarking, contributor and pilot-readiness commitment. Detailed packages: [v0.7.0 plan](releases/0.7.0/PLAN.md). Acceptance: [v0.7.0 readiness](releases/0.7.0/READINESS.md).

Foundational contracts are not operational AI agent protection. v0.7.0 must not enable new agent enforcement behaviour by default.

## A. External dataset ingestion and mapping

- Introduce a documented external dataset adapter.
- Provide CSV and JSONL mapping examples.
- Support configurable field mapping.
- Support pseudonymous identity mapping.
- Support timestamp normalisation.
- Support endpoint normalisation.
- Validate event ordering.
- Detect missing required features.
- Handle invalid records consistently.
- Produce dataset quality reports.
- Produce dataset suitability assessment.
- Document supported and unsupported input formats.
- Establish dataset compatibility checks.
- Introduce deterministic conversion into existing evaluation contracts.
- Support labelled and unlabelled datasets.

The initial implementation should focus on a well-defined mapping workflow with representative examples. Broader ingestion capabilities can follow demonstrated demand.

## B. External data suitability

Establish documented guidance for evaluating different categories of external data.

| Dataset type | Intended research use |
|---|---|
| Authentication records | Identity activity and authentication context |
| Application access logs | Behavioural activity analysis |
| API gateway telemetry | Request-level behavioural evaluation |
| Post-authentication API records | Primary behavioural research |
| Aggregated behavioural measurements | Limited statistical evaluation |
| Labelled datasets | Detection-effectiveness measurement |
| Unlabelled datasets | Behavioural distributions, coverage and alarm-rate analysis |
| Longitudinal datasets | Baseline maturity, adaptation and behavioural drift |

Document minimum dataset requirements, supported event types, available-feature assessment, missing-feature diagnostics, identity consistency, temporal coverage, behavioural-history availability, dataset representativeness, label quality, appropriate metrics, limitations for unlabelled datasets, guidance for authentication-only datasets, guidance for post-authentication API datasets, optional fields and limitations associated with each category.

## C. Privacy-preserving external evaluation

- Enable organisations to evaluate authorised datasets within their own environments.
- Support partner-controlled execution and local dataset processing.
- Minimise required data fields.
- Support pseudonymous identity representation.
- Avoid unnecessary collection of request contents.
- Maintain separation between detector inputs and evaluation labels.
- Produce aggregate evaluation reports.
- Document redaction requirements and configurable retention.
- Support sensitive-field exclusions.
- Provide reproducible evaluation packages.
- Document data retention and deletion responsibilities.
- Support approved sharing of aggregate findings.
- Document limitations arising from missing or unavailable information.
- Provide documentation for external organisations.

Avoid requiring partners to provide raw production data where local evaluation is sufficient.

### Intended partner workflow

1. An organisation retains its authorised operational data.
2. The organisation maps the approved information into the supported evaluation format.
3. AI-Sentinel validates dataset suitability.
4. The organisation executes the evaluation locally.
5. AI-Sentinel produces standardised reports.
6. The organisation reviews and shares approved aggregate findings.

This capability would support future independent evaluation without requiring raw operational datasets to be transferred to AI-Sentinel's maintainers.

## D. Execution provenance and evidence integrity

- Record the executing software version.
- Record detector version.
- Record Git commit identity.
- Record build, runtime and environment information.
- Record evaluation configuration identity.
- Record scorer identity.
- Record dataset identity, provenance and fingerprint.
- Record experiment seed and execution parameters.
- Record input and output checksums.
- Record the output artifact inventory.
- Provide reproduction instructions.
- Preserve historical evaluation references and historical artifacts.
- Separate current execution evidence from historical reference metadata.
- Prevent accidental overwriting of established reference evidence.
- Improve machine-readable evaluation manifests.
- Preserve evidence integrity.

This directly addresses the historical version-identification questions previously raised during the technical media review.

## E. Research reproducibility infrastructure

Preserve and extend reproducibility support for all existing research manuscripts.

- Establish a versioned research artifact index.
- Map the three existing research manuscripts to their implementations.
- Identify publicly available and unavailable research materials.
- Provide documented reproduction instructions.
- Provide scenario generation, experiment harnesses, reference scorers and analysis scripts.
- Establish expected aggregate results, summary tables and figure reproduction.
- Verify selected experiments from clean environments.
- Document dataset sources, licensing and attribution.
- Establish consistent experiment configuration records.
- Maintain research artifact inventories.
- Document research limitations and assumptions.
- Improve independent researcher onboarding.
- Preserve experimental implementations separately from runtime defaults.

## F. Performance benchmarking

Establish a representative performance baseline for the published 0.6.0 platform line and subsequent evaluation work.

| Measurement | Purpose |
|---|---|
| Scoring latency | Behavioural engine processing overhead |
| P50, P95 and P99 latency | Response-time distribution |
| Throughput | Request processing capacity |
| CPU utilisation | Computational overhead |
| Memory consumption | Runtime resource requirements |
| Baseline storage | Per-identity storage requirements |
| Identity cardinality | Behaviour as identities increase |
| Endpoint cardinality | Behaviour as endpoint coverage increases |
| Statistical scoring | Default detector overhead |
| Isolation Forest inference | Machine-learning overhead |
| Redis-backed processing | Distributed-state overhead |
| Kafka integration | Training-export overhead |
| Concurrent evaluation | Behaviour under parallel load |
| Spring Boot integration | Application-level processing overhead |
| Remote evaluation | Cross-service communication overhead |
| Serialisation | Wire and persistence overhead |
| In-process measurements | Local evaluation overhead |
| Repeatability | Stability of measured results |
| Long-running tests | Stability and resource behaviour |
| Benchmark environment disclosure | Reproducible interpretation |

Performance evidence should clearly identify the tested release, hardware, configuration, workload and measurement methodology.

## G. Contributor and researcher experience

- Provide a complete candidate detector contribution example.
- Document detector registration and evaluation.
- Improve feature contribution guidance.
- Improve dataset contribution guidance.
- Provide examples for controlled detector comparisons.
- Provide evaluation workflow examples.
- Provide external dataset onboarding.
- Improve experiment creation instructions.
- Provide research contribution guidance.
- Provide guidance for interpreting evaluation results.
- Introduce narrowly scoped detector disagreement reporting where useful.
- Improve troubleshooting documentation.
- Support reproducible development environments.
- Verify onboarding with an independent first-time-user review.
- Verify independent installation.

## H. Operational pilot preparation

- Establish a controlled pilot checklist and pilot scope templates.
- Document MONITOR-mode integration and monitor-only evaluation procedures.
- Establish operational ownership requirements.
- Define success criteria and operational acceptance criteria.
- Define performance measurement expectations.
- Document privacy requirements and data-suitability checklists.
- Document failure and recovery behaviour.
- Provide evaluation reporting templates and independent evaluation reporting.
- Document rollback procedures.
- Establish a partner handover package.
- Define evidence-collection procedures and how external evidence should be recorded.

## I. Identity classification foundations

Define proposed contracts supporting human users, service accounts, application identities, workload identities, automated processes, AI agents and unknown identity types.

Consider identity classification, identity provenance, principal identity, delegating identity, agent identity, application identity, workload identity, session identity, task identity and tenant context.

Existing identity-based evaluation contracts must remain backward compatible. Current `identityKey` / `identityType` handling is the compatibility baseline, not a completed classification model.

## J. AI agent telemetry foundations

Document the proposed event model for agent execution identifiers, task identifiers, delegation context, tool identifiers, tool action categories, resource categories, operation timestamps, execution duration, invocation counts, outcome classifications, resource consumption, model identifiers where applicable, approval state and policy decision context.

Avoid requiring raw prompts, sensitive tool arguments, API keys, credentials, access tokens or model reasoning traces.

Treat trusted application-provided metadata differently from unverified agent-generated assertions.

## K. AI agent evaluation foundations

- Synthetic agent activity datasets.
- Representative legitimate workflows.
- Controlled abnormal behaviour scenarios.
- Benign behavioural changes.
- Agent cold-start conditions.
- Reproducible evaluation fixtures.
- Identity classification tests.
- Data minimisation tests.
- Event schema validation.
- Baseline compatibility tests.

## L. Standards and research mapping

Assess alignment with applicable guidance from NIST Zero Trust Architecture, the NIST AI Risk Management Framework, NIST AI agent identity and authorisation initiatives, OWASP guidance for agentic applications, OWASP API Security guidance, MITRE ATLAS and relevant CISA guidance.

Use authoritative primary sources. Verify current publication names, versions, status and applicability. Do not claim certification, compliance, endorsement or formal alignment without sufficient evidence. Where external verification is unavailable, mark the mapping as pending verification. The initial mapping record is in the [v0.7.0 plan](releases/0.7.0/PLAN.md).

### Release acceptance criteria

- Existing evaluation workflows remain reproducible.
- External datasets can be mapped through documented contracts.
- Dataset suitability can be assessed.
- Partner-controlled evaluation is documented and executable.
- Agent telemetry contracts are defined and tested.
- Existing identity contracts remain compatible.
- Sensitive data collection is minimised.
- No new agent enforcement behaviour is enabled by default.
- Historical evaluation artifacts remain unchanged.
- External dataset example executes successfully from a clean checkout.
- Labelled and unlabelled workflows produce appropriate metrics.
- Missing features are reported without fabricated values.
- Evaluation provenance accurately identifies the executing release.
- Representative performance measurements are reproducible.
- A first-time researcher can reproduce the documented workflow.
- An external organisation can follow the local evaluation instructions.

---

# 6. v0.8.0 — AI Agent and Machine Identity Security

**Primary objective**

Introduce an optional, independently evaluable security capability for authenticated AI agents, autonomous systems and non-human identities using AI-Sentinel's existing behavioural risk infrastructure.

This is a major strategic release. Detailed packages: [v0.8.0 plan](releases/0.8.0/PLAN.md). Acceptance: [v0.8.0 readiness](releases/0.8.0/READINESS.md). Proposed design: [identity and agent security architecture](architecture/identity-and-agent-security.md).

## A. AI agent behavioural monitoring

- Agent-specific behavioural baselines.
- Invocation frequency.
- Tool usage distribution.
- API usage distribution.
- Session activity patterns.
- Task-specific activity.
- Resource access patterns.
- Behavioural deviations.
- Activity concentration.
- Behavioural change indicators.

## B. Machine identity security

- Service-account behavioural profiles.
- Application identity profiles.
- Workload identity profiles.
- Automated process monitoring.
- Machine-to-machine activity monitoring.
- Scheduled workload context.
- Expected automation patterns.
- Unexpected changes in resource access.
- Identity-specific risk explanations.

## C. Delegated authority monitoring

- Delegating principal attribution.
- Agent identity attribution.
- Delegation context.
- Delegation scope.
- Task-specific permissions.
- Authority expiration.
- Explicit resource boundaries.
- Approved action categories.
- Delegation-chain visibility.
- Policy decision auditability.

Trusted authority information must be supplied by the integrating application or identity provider. AI-Sentinel must not assume that an agent's own description of its authority is trustworthy.

## D. Tool invocation governance

- Tool activity monitoring.
- Tool usage baselines.
- Operation classifications.
- Sensitive operation categories.
- Tool invocation frequency.
- Unexpected tool usage.
- Tool access policy integration.
- Tool execution audit events.
- Human approval integration points.

## E. Task and context awareness

- Task-scoped activity profiles.
- Expected workflow boundaries.
- Task lifecycle context.
- Approved resource categories.
- Task completion state.
- Session continuity.
- Activity outside declared task constraints.
- Contextual risk explanations.

## F. Resource and cost protection

- Model invocation frequency.
- Token consumption telemetry.
- Inference resource usage.
- Tool invocation budgets.
- Execution duration monitoring.
- Per-agent consumption limits.
- Abnormal resource utilisation.
- Resource consumption alerts.
- Configurable resource policies.

## G. Data access behaviour

- Data retrieval volume.
- Resource category changes.
- Access pattern deviations.
- Unexpected increases in retrieval frequency.
- Unusual access concentration.
- Cross-resource behavioural changes.
- Privacy-preserving access telemetry.

## H. Model Context Protocol integration

Define an initial, limited MCP integration proposal covering tool invocation telemetry, agent identity context, tool metadata, invocation outcomes, policy evaluation hooks, monitor-only operation, structured audit events, integration examples and compatibility testing.

Avoid claiming support for all MCP implementations. Supported protocol versions and integration boundaries must be documented once verified. As of this roadmap revision, the public MCP specification includes revision `2026-07-28`; that observation is not a claim of implemented support.

## I. Human approval and policy integration

- Approval-required decision support.
- Sensitive action classification.
- Application-controlled approval workflows.
- Approval event correlation.
- Policy override auditing.
- Decision explanation.
- Escalation hooks.

Review compatibility with the existing decision model. Do not silently introduce new public decision enum values or breaking changes into existing APIs. Prefer optional extensions and application-controlled policy integration. Current public actions remain `ALLOW`, `MONITOR`, `THROTTLE`, `BLOCK` and `QUARANTINE`.

## J. Explainable agent risk

- Contributing behavioural signals.
- Relevant baseline history.
- Confidence indicators.
- Context availability.
- Task context.
- Delegation context.
- Policy reasons.
- Missing telemetry warnings.
- Human-readable explanations.
- Structured machine-readable evidence.

## K. Resilience and failure handling

- Missing identity context.
- Missing telemetry.
- Incomplete delegation information.
- Evaluator unavailability.
- Supporting infrastructure failure.
- Duplicate events.
- Out-of-order events.
- Partial observation.
- Resource exhaustion handling.
- Documented fallback behaviour.

## L. Agent evaluation framework

Develop the proposed evaluation methodology for legitimate autonomous workflows, legitimate high-volume automation, new agents with limited history, changed business processes, delegation boundary violations, unexpected tool usage, excessive resource consumption, unusual data access, missing context and benign behavioural drift.

Measure where supported: precision, recall, false-positive rate, false-negative rate, detection coverage, detection delay, explanation usefulness, computational overhead, resource consumption, operational alert volume and policy decision accuracy.

Do not calculate classification metrics from unlabelled data without appropriate ground truth.

## M. Independent validation

- Local partner-operated evaluation.
- Independent engineer reproduction.
- Authorised external datasets.
- Controlled integration exercises.
- Monitor-mode pilot preparation.
- Documented operational limitations.

External participation is an objective and dependency where applicable. Do not represent an external pilot as completed without supporting evidence.

### Release boundaries

- Optional agent security functionality.
- Experimental status for insufficiently validated capabilities.
- Monitor-only recommended initial operation.
- No mandatory dependency on a particular AI model provider.
- No mandatory external LLM inference.
- No raw prompt collection requirement.
- Existing core functionality remains available independently.
- Existing users should not have to adopt agent functionality.
- Existing scoring defaults remain unchanged unless separately reviewed and supported by evidence.

Separate mandatory initial capabilities from advanced extensions to prevent uncontrolled scope expansion.

---

# 7. v0.9.0 — Behavioural Intelligence and Research Integration

**Primary objective**

Translate the findings from AI-Sentinel’s three research studies into measurable engineering improvements, beginning with experimental capabilities and controlled comparisons.

This release is the complete previous Behavioural Intelligence and Research Integration workstream, relocated from the earlier v0.8.0 allocation. Plan: [v0.9.0 plan](releases/0.9.0/PLAN.md).

## A. Research Paper A — Self-gated baseline learning

| Research finding | Proposed engineering improvement |
|---|---|
| Variance collapse | Consistency-aware statistical estimation |
| False-alarm inflation | Improved baseline calibration |
| Startup lock-in | Improved baseline initialisation |
| Learning bias | Alternative baseline update policies |
| Behavioural drift | Adaptive learning evaluation |
| Persistent scoring instability | Improved learning diagnostics |
| Corrected statistical learning | Experimental alternative implementation |

Additional work includes:

- Learning gate behaviour.
- Baseline stability.
- Learning correction candidates.
- Long-term behavioural adaptation.
- Sensitivity preservation.
- Baseline contamination safeguards.
- Preserve the existing statistical scorer as a reference.
- Evaluate alternative learning policies.
- Measure behavioural adaptation.
- Evaluate recovery during legitimate changes in activity.
- Compare calibration and coverage trade-offs.
- Reproduce findings using independent datasets where available.

## B. Research Paper B — Behavioural baseline maturity

| Research finding | Proposed engineering improvement |
|---|---|
| Cold start | Improved new-identity handling |
| Limited behavioural history | Baseline maturity indicators |
| Early score uncertainty | Confidence diagnostics |
| Sparse endpoint histories | Population and cohort fallback |
| Baseline expiration | Alternative expiration strategies |
| Persistent historical influence | Rolling or decaying history |
| Slow recovery | Improved baseline recovery |
| Unclear detection coverage | Scored and warm-up coverage reporting |

### Baseline maturity capabilities

- Cold-start handling.
- Minimum observation requirements.
- Sparse-history handling.
- Population-based fallback.
- Recovery after abnormal activity.
- Idle expiration.
- Temporal endpoint history.
- Expose available sample counts.
- Distinguish immature and established baselines.
- Report baseline age.
- Report historical coverage.
- Identify insufficient behavioural history.
- Evaluate confidence-aware scoring.
- Evaluate endpoint-level and identity-level fallback.
- Improve visibility into baseline resets and expiration.
- Evaluate the effect of different observation windows.

The first implementation should expose diagnostic evidence without changing enforcement decisions.

## C. Research Paper C — Feature selection and evidence fusion

| Research finding | Proposed engineering improvement |
|---|---|
| Additional features can increase false alarms | Configurable feature subsets |
| Feature instability | Feature stability diagnostics |
| Redundant signals | Minimal feature-set evaluation |
| Maximum-score limitations | Alternative fusion strategies |
| Weak-signal detection limitations | Calibrated evidence fusion research |
| Incorrect feature attribution | Improved explanation evaluation |
| Workload-dependent performance | Cross-dataset validation |

### Feature engineering opportunities

- Feature contribution analysis and reporting.
- Feature stability measurement.
- Feature ablation workflows.
- Minimal feature sets.
- Configurable experimental feature combinations.
- Feature correlation analysis.
- Identity-level and endpoint-level signal comparison.
- Alternative evidence fusion and statistical aggregation.
- Weak-signal evaluation.
- False-positive reduction.
- Improved explanation attribution and explanation consistency evaluation.
- Feature-level confidence reporting.

## D. Research validation methodology

All research-derived changes should be assessed using:

- Reproducible experiments.
- Existing statistical reference implementations.
- Controlled experiment configurations.
- Matched random seeds.
- Multiple seed families.
- Independent evaluation datasets.
- Out-of-sample validation.
- Held-out evaluation workloads.
- Comparative detector analysis.
- Consistent thresholds where appropriate.
- Normalised performance metrics.
- Behavioural coverage measurements.
- Computational, memory and performance overhead measurements.
- Confidence and uncertainty reporting.
- Compatibility and regression protection tests.

### Promotion criteria

An experimental improvement should become a runtime default only when evidence establishes:

- Repeatable practical benefit.
- Acceptable false-alarm performance.
- Acceptable detection coverage.
- Explainable behaviour.
- Manageable computational overhead.
- Compatibility with existing integrations.
- Documented limitations and migration requirements.

## E. Extension to machine and AI agent identities

Evaluate the applicability of the research findings to service accounts, automated workloads, AI agents, delegated identities, tool invocation patterns and task-specific behavioural baselines.

Do not assume research findings from human-oriented API traffic automatically generalise to autonomous agents.

---

# 8. v0.10.0 — Advanced Machine Learning and Operational Validation

**Primary objective**

Strengthen AI-Sentinel’s existing machine-learning capabilities, establish meaningful comparative evidence and introduce additional approaches where they address demonstrated limitations.

This release is the complete previous Advanced Machine Learning and Operational Validation workstream, relocated from the earlier v0.9.0 allocation. Plan: [v0.10.0 plan](releases/0.10.0/PLAN.md). All advanced model adoption remains evidence-dependent.

## A. Isolation Forest improvements

- Expand training population size and optimise training population composition.
- Evaluate model performance across independent workloads.
- Establish reproducible training configurations.
- Verify training and evaluation separation.
- Verify offline and runtime feature representation.
- Evaluate loaded-model and fallback behaviour.
- Improve model calibration.
- Evaluate training population sensitivity.
- Evaluate model stability across repeated experiments.
- Measure model inference latency.
- Measure model memory requirements.
- Improve model artifact versioning.
- Improve model compatibility verification.
- Monitor model drift.

## B. Additional machine-learning candidates

| Approach | Potential research contribution |
|---|---|
| Incremental anomaly detection | Adaptation to changing behaviour |
| One-Class SVM | Alternative normal-behaviour modelling |
| Local Outlier Factor | Local behavioural deviation analysis |
| Random Cut Forest | Streaming anomaly detection research |
| Population-based models | Sparse identity history |
| Context-aware models | Behaviour across different application contexts |
| Ensemble scoring | Combination of complementary detectors |
| Autoencoders | Nonlinear behavioural relationships |
| Time-series models | Temporal behavioural patterns |
| Sequence-based models | Relationships between successive activities |
| Confidence-aware risk scoring | Uncertainty-sensitive decisions |

These are research candidates. Implementation should be prioritised according to demonstrated benefits, data requirements and operational costs. Require comparison with existing statistical baselines before promoting any additional detector.

## C. Model lifecycle management

- Model artifact registration.
- Model version tracking.
- Training configuration tracking.
- Model compatibility validation.
- Model quality reporting.
- Model drift diagnostics.
- Candidate model evaluation.
- Shadow-mode comparison.
- Model rollback.
- Model activation controls.
- Model explanation reporting.
- Model resource monitoring.

## D. Explainable and trustworthy AI

- Improve feature contribution explanations.
- Expose model confidence where defensible.
- Distinguish behavioural anomalies from confirmed incidents.
- Explain baseline maturity.
- Provide model decision comparisons.
- Evaluate explanation stability.
- Support human interpretation of elevated-risk decisions.
- Document model assumptions and limitations.
- Evaluate uncertainty and calibration.
- Support evidence-based policy decisions.
- Explainable machine learning.

## E. Operational validation

- Expand representative workload testing.
- Measure application integration overhead.
- Evaluate operational resource consumption.
- Evaluate supporting-service failure behaviour.
- Assess recovery during legitimate behavioural changes.
- Evaluate deployment configuration consistency.
- Incorporate approved independent evaluation findings.
- Produce version-specific operational evaluation reports.
- Operational reliability measurements.
- Independent operational validation.

## F. Extended coverage

Extend research coverage to human identities, machine identities, AI agents, task-aware behavioural patterns, agent activity sequences, cross-tool behavioural relationships and resource consumption anomalies.

Document the conditions under which machine learning provides measurable value and where simpler approaches remain preferable.

---

# 9. v0.11.0 — Ecosystem Expansion and Scalability

**Primary objective**

Expand AI-Sentinel’s practical integration capabilities, operational scalability and accessibility across technology ecosystems.

This release is the complete previous Ecosystem Expansion and Scalability workstream, relocated from the earlier v0.10.0 allocation, and extended with agent-security ecosystem evaluation. Plan: [v0.11.0 plan](releases/0.11.0/PLAN.md).

## A. Framework integrations

Evaluate demand and feasibility for:

- Additional Java framework integrations.
- Expanded .NET integration.
- Python integration assessment.
- Node.js and TypeScript integration.
- API gateway integration.
- Framework-neutral HTTP integration.
- Containerised reference deployments.
- Kubernetes deployment examples and guidance.
- Cloud-native integration guidance.
- Standardised configuration contracts.

## B. Observability and monitoring

- OpenTelemetry integration.
- Prometheus metrics.
- Grafana reference dashboards.
- Structured behavioural risk events.
- Operational health indicators.
- Baseline maturity metrics.
- Scoring latency distributions.
- Detector comparison metrics.
- Model drift indicators.
- Evaluation coverage reporting.
- Advanced observability.
- SIEM integration.
- Integration with existing security monitoring platforms.

## C. Distributed scalability

- Expanded Redis deployment testing.
- Horizontal scaling evaluation.
- Multi-instance state consistency.
- High-cardinality workload evaluation.
- State retention and eviction behaviour.
- Memory and storage optimisation.
- Supporting-service recovery.
- High-availability evaluation.
- Rolling deployment compatibility.
- Long-duration stability testing.
- Extended operational resilience.

## D. Research and contributor ecosystem

- Additional external dataset adapters.
- Expanded public evaluation examples.
- Reusable research experiment templates.
- Independent detector contribution examples.
- Reusable dataset validation tools.
- Cross-framework evaluation contracts.
- Public research opportunities.
- Contributor onboarding improvements.
- Broader contributor capabilities.
- Versioned research and evaluation artifacts.

## E. Enterprise integration readiness

- Deployment architecture guidance.
- Operational configuration guidance.
- Compatibility and support matrix.
- Data minimisation guidance.
- Change management documentation.
- Upgrade and migration procedures.
- Operational monitoring guidance.
- Reference integration patterns.
- Documented alignment with relevant Zero Trust principles.

## F. Agent security ecosystem

Evaluate additional MCP integrations, AI agent framework adapters, agent orchestration frameworks, multi-agent telemetry, cross-service agent activity correlation, agent observability integrations and provider-independent instrumentation.

Prioritise integrations based on demonstrated demand, technical feasibility and independent evaluation. Do not commit to supporting every AI framework.

---

# 10. v1.0.0-RC1 — Release Qualification and Contract Stabilisation

**Primary objective**

Independently verify that intended stable contracts and release acceptance requirements are ready for a stable public release.

The first release candidate is a qualification stage. It is not assumed to become v1.0.0 automatically.

Mandatory qualification activities:

- Public API inventory and compatibility review.
- Configuration contract review.
- Wire protocol stability.
- Event schema stability.
- Behavioural compatibility.
- Dependency and framework compatibility.
- Upgrade and rollback testing.
- Installation from published artifacts.
- Full regression testing.
- Reproducibility verification.
- Representative performance testing.
- Distributed-state verification.
- Operational reliability testing.
- Independent consumer integration.
- External evaluation documentation.
- Maintenance policy review.
- Contributor experience review.
- Documentation completeness.
- Release automation verification.
- Independent final engineering audit.

Define release-candidate acceptance criteria, release-blocking severity classifications, permitted changes during qualification, regression handling, additional release-candidate requirements and final maintainer approval requirements. See [v1.0.0 readiness](releases/1.0.0/READINESS.md).

---

# 11. v1.0.0 — Stable Public Contracts and Operational Maturity

**Primary objective**

Establish AI-Sentinel as a stable, independently evaluable open-source behavioural risk framework with documented public contracts, supported integration boundaries and reproducible operational evidence.

### Proposed readiness criteria

| Area | Expected maturity |
|---|---|
| Public API | Stable and documented |
| Configuration | Stable and versioned |
| Event schemas | Versioned |
| Remote evaluation contracts | Stable |
| Behavioural engine | Reproducibly evaluated |
| Statistical detection | Calibrated within documented conditions |
| Machine learning | Empirically evaluated for supported use cases |
| Framework integrations | Independently tested |
| Performance | Representative benchmarks available |
| Distributed state | Supported configurations verified |
| Research reproducibility | Documented and independently executable |
| External datasets | Supported through documented contracts |
| Independent consumer testing | Completed for supported integrations |
| Operational validation | Documented independent evidence for operational claims |
| Documentation | Complete and consistent |
| Contributor experience | Independently verified |
| Release engineering | Repeatable and reliable |
| Release integrity | Verified publication procedures |
| Migration policy | Established |
| Maintenance policy | Established |
| Deprecation policy | Established |
| Supported runtime platforms | Documented |
| Independent engineering sign-off | Required |

The detailed classification of these criteria is maintained in [v1.0.0 readiness](releases/1.0.0/READINESS.md).

v1.0.0 is determined by engineering maturity, evidence, stable contracts and maintainer approval. Completion of every possible future capability is unnecessary for a stable core release. Experimental modules may remain experimental after v1.0.0 where their status and compatibility boundaries are explicit. A new detector must demonstrate its suitability before becoming supported default behaviour. Independent operational evidence is required for operational effectiveness claims. External partnerships, publications and adoption must never be fabricated or assumed. Commercial customers are not a prerequisite for an open-source stable release. The roadmap may be adjusted through explicit maintainer-approved change control when the readiness criteria justify it.

---

# 12. Post-v1.0.0 strategic direction

The following are strategic opportunities only. They are not assigned release numbers, delivery dates or implementation commitments.

- Advanced AI agent governance.
- Critical infrastructure security integrations.
- Multi-agent behavioural security.
- Enterprise policy orchestration.
- Adaptive risk assessment.
- Cloud workload identity security.
- Privacy-preserving collaborative evaluation.
- Cross-organisation research collaboration.
- Advanced distributed-state resilience.
- Expanded language and framework support.

---

# 13. Parallel external research and operational validation track

This activity began during v0.6.0 preparation and progresses independently of software release numbering.

| Activity | Allocation |
|---|---|
| Define external research data requirements | v0.6.0 historical preparation |
| Establish appropriate dataset suitability criteria | v0.6.0 historical preparation |
| Prepare external evaluation methodology | v0.6.0 historical preparation |
| Develop dataset mapping capabilities | v0.7.0 |
| Prepare partner-operated evaluation package | v0.7.0 |
| Establish aggregate reporting format | v0.7.0 |
| Define identity and agent telemetry foundations | v0.7.0 |
| Evaluate authorised external datasets | As available |
| Conduct independent research reproduction | As available |
| Conduct controlled MONITOR-mode evaluation | Following platform verification and authorisation |
| Operational agent and machine-identity monitoring evaluation | v0.8.0 and later, evidence-dependent |
| Measure operational reliability | During evaluation |
| Measure representative performance | During evaluation |
| Assess legitimate behavioural changes | During evaluation |
| Measure detection effectiveness where reliable labels exist | During evaluation |
| Obtain independent operator feedback | During evaluation |
| Produce approved external evaluation reports | Following evaluation |
| Incorporate findings into engineering roadmap | Continuous |

Potential participating organisations include government agencies, municipal and state technology departments, universities and research laboratories, financial institutions, healthcare organisations, utilities, critical infrastructure operators, cloud and digital service providers, AI application developers and independent cybersecurity researchers. These are potential collaborators, not existing partnerships.

External dataset provision, research collaboration, operational evaluation and production adoption should be recorded as separate accomplishments.

The expanded research directions are documented in the [agent security research agenda](research/agent-security-research-agenda.md). Existing manuscript findings remain the basis for v0.9.0 research integration.

---

# 14. Original assessment backlog mapped to revised releases

Every principal work package identified in the December assessment is retained.

| ID | Original work package | Revised release |
|---|---|---|
| B01 | Supported platform upgrades | v0.6.0 |
| B02 | Execution provenance and release verification | v0.6.0–v0.7.0 |
| B03 | Research reproducibility and artifact availability | v0.7.0 |
| B04 | External dataset mapping | v0.7.0 |
| B05 | Current integration and performance evidence | v0.6.0–v0.7.0 |
| B06 | Baseline maturity and coverage diagnostics | v0.9.0 |
| B07 | Behavioural learning and recovery improvements | v0.9.0 |
| B08 | Representative Isolation Forest evaluation | v0.10.0 |
| B09 | Detector contribution examples and observability | v0.7.0–v0.10.0 |
| B10 | External organisational MONITOR pilot | Parallel validation track |

The full destination of every previous forward-looking commitment is recorded in [workstream reconciliation](releases/WORKSTREAM_RECONCILIATION.md). No original approved work was removed.

# 15. Immediate development assignments — v0.6.0

These assignments are retained as the historical v0.6.0 execution record.

| Assignment | Scope | Deliverable |
|---|---|---|
| **R1** | Spring Boot and Java dependency modernisation | Supported Java integration |
| **R2** | .NET 10 migration | Updated reference implementation |
| **R3** | Dependency maintenance, build tooling and CI | Reliable build and verification infrastructure |
| **R4** | Redis, Docker and integration reliability | Verified supporting-service behaviour |
| **R5** | Full regression and compatibility testing | Engineering acceptance evidence |
| **R6** | Documentation and independent release audit | Release candidate |
| **R7** | Final packaging and publication | Approved v0.6.0 release |

The next executable engineering work is v0.7.0, beginning with external dataset mapping and identity/agent contract foundations. That work is planned, not started by this documentation revision.

# 16. Long-term engineering principles

The following principles should remain consistent across all releases.

- Maintain one authoritative behavioural risk engine.
- Preserve the separation between risk scoring and enforcement.
- Maintain MONITOR as the default operational starting point.
- Preserve historical evaluation evidence.
- Maintain reproducible research workflows.
- Keep ground truth separate from detector inputs.
- Evaluate machine-learning improvements against interpretable statistical baselines.
- Introduce additional models where measurable benefits justify them.
- Maintain backward compatibility wherever practical.
- Document breaking changes explicitly.
- Maintain clear distinctions between experimental and supported capabilities.
- Protect data privacy throughout external evaluation.
- Minimise collection of agent prompts, credentials and sensitive tool arguments.
- Treat application-supplied authority as distinct from agent-generated assertions.
- Publish limitations alongside demonstrated results.
- Ensure every release provides identifiable engineering or research value.
- Require an evaluation methodology for every proposed detection improvement.
- Do not promote a detection mechanism to default behaviour solely because it is theoretically promising.

## Strategic outcome

Each release should answer a specific question about AI-Sentinel's progression.

| Release | Question answered |
|---|---|
| **v0.6.0** | Can developers integrate AI-Sentinel using a modern, supported technology stack? |
| **v0.7.0** | Can independent organisations evaluate AI-Sentinel using their own authorised data, and can the framework represent AI agent and machine identity activity? |
| **v0.8.0** | Can AI-Sentinel identify and explain behavioural risks associated with AI agents and machine identities under documented conditions? |
| **v0.9.0** | Can validated research findings measurably improve behavioural detection and reduce unnecessary alarms? |
| **v0.10.0** | Can advanced machine learning demonstrate measurable advantages over existing statistical approaches? |
| **v0.11.0** | Can AI-Sentinel support broader technology ecosystems and operational environments? |
| **v1.0.0-RC1** | Have all intended stable contracts and release acceptance requirements been independently verified? |
| **v1.0.0** | Can developers adopt AI-Sentinel with confidence in its supported public contracts, operational characteristics and maintenance commitments? |

This is the agreed master engineering and research roadmap. v0.6.0 is published. The next execution priority is v0.7.0. Later releases remain adjustable as research results and independent evaluations provide new evidence.
