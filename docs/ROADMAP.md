# Engineering, research and release roadmap

**Status: agreed planning direction; implementation and release acceptance remain pending.**

This is the canonical forward roadmap supplied and approved by the maintainer. It supersedes older release-order proposals and the September 2026 local strategic tracker where they conflict. Existing engineering history and evidence remain unchanged.

- Current repository packaging: **0.5.0**, inspected at `68c44ece45e90f5e74c0783c3df115e22e4f8d55`.
- Immediate execution: [v0.6.0 work plan and tracker](releases/0.6.0/PLAN.md).
- Release authorization: [v0.6.0 acceptance gates](releases/0.6.0/READINESS.md).
- Publication preparation: [draft release notes](releases/0.6.0/RELEASE_NOTES_DRAFT.md).
- Runtime documentation continues to describe shipped behavior, not these targets.

## Interpretation and change control

The roadmap below preserves the agreed scope, release sequence, target windows and backlog mapping. Dates and effort estimates are planning targets, not delivery commitments. Proposed dependency versions (including Spring Boot 4.2.x) are **not a verified availability or support matrix**. R1–R3 must verify availability, Java 21 compatibility and vendor support, and record the selected versions before implementation. Do not silently substitute a target or advertise it as supported.

Existing capabilities listed under later releases are to be evaluated or extended, not presented as entirely new. No future capability is complete merely because it appears here. External participation is not promised. Research evidence, repository tests, partner evaluation and production adoption remain separate claims.

The maintainer approves scope/version changes and release publication. Work-package completion requires linked evidence and independent review. Future releases remain adjustable; approved changes should record their reason, affected release and evidence in this roadmap and the active release tracker. Historical reference artifacts must not be relabeled or overwritten.

## Agreed roadmap

The revised roadmap separates platform upgrades, evaluation infrastructure, research integration and advanced machine learning into independently deliverable releases. This allows AI-Sentinel to release more frequently while maintaining a clear engineering and research direction.

It incorporates the findings from the December 2026 Astra assessment, the three research manuscripts and the broader objective of supporting independent evaluation by researchers, government agencies and organisations.

# 1. Release roadmap overview

| Release | Theme | Proposed timeline | Status |
|---|---|---|---|
| v0.5.0 | Existing framework and evaluation infrastructure | Released | Complete |
| **v0.6.0** | Platform Upgrades and Maintenance | December 2026 – January 2027 | Immediate priority |
| **v0.7.0** | Platform Modernisation and External Evaluation Readiness | January–February 2027 | Planned |
| **v0.8.0** | Behavioural Intelligence and Research Integration | February–March 2027 | Planned |
| **v0.9.0** | Advanced Machine Learning and Operational Validation | March–May 2027 | Proposed |
| **v0.10.0** | Ecosystem Expansion and Scalability | May–July 2027 | Proposed |
| **v1.0.0** | Stable Public Contracts and Operational Maturity | Evidence-dependent | Future milestone |

The previously proposed v0.5.1 maintenance release will be incorporated into v0.6.0.

The timelines are planning targets and remain subject to engineering findings, research outcomes and external participation.

---

# 2. Current project baseline — v0.5.0

The December 2026 independent assessment established the following starting position.

| Capability | Current position |
|---|---|
| Core behavioural engine | Implemented |
| Statistical anomaly detection | Implemented |
| Isolation Forest | Implemented with limited empirical validation |
| Behavioural risk explanations | Implemented |
| MONITOR and ENFORCE policies | Implemented |
| Spring Boot integration | Implemented, requires modernisation |
| .NET reference implementation | Implemented, requires modernisation |
| Redis distributed state | Implemented with additional verification required |
| Evaluation Kit | Implemented |
| Synthetic dataset generation | Implemented |
| External dataset evaluation | Supported through normalised datasets |
| General external log ingestion | Outstanding |
| Research reproducibility | Partial |
| Performance evidence | Requires refreshing |
| Contributor infrastructure | Established |
| External operational validation | Outstanding |

### Existing engineering and evaluation evidence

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

The assessment also confirmed that the latest release, `main` and the published Maven Central version corresponded to v0.5.0. There was no unreleased development delta at the time of assessment.

---

# 3. v0.6.0 — Platform Upgrades and Maintenance

**Primary objective**

Modernise the technology stack, resolve existing maintenance issues, strengthen compatibility and establish a reliable engineering foundation for subsequent releases.

This release will preserve the existing behavioural detection methodology and runtime decision semantics.

## A. Platform and dependency upgrades

| Component | Current position | Proposed target |
|---|---|---|
| Spring Boot | 3.2.5 | 4.2.x |
| Spring Framework | 6.x | 7.x |
| Spring Security | 6.x | 7.x |
| Jackson | 2.x where applicable | 3.x where applicable |
| Java | 21 | Retain Java 21 |
| .NET | 8 | 10 LTS |
| Maven dependencies | Existing versions | Compatible supported versions |
| Redis dependencies | Existing versions | Compatible supported versions |
| Kafka dependencies | Existing versions | Compatible supported versions |
| Testing frameworks | Existing versions | Compatible supported versions |
| Build plugins | Existing versions | Compatible supported versions |
| GitHub Actions | Existing versions | Supported compatible versions |
| Container dependencies | Existing versions | Compatible supported versions |

Exact versions should follow dependency resolution, compatibility testing and vendor-support verification.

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

Technical debt remediation should remain directly related to reliability, compatibility and maintainability.

## C. Redis, Docker and distributed-state reliability

The previous assessment identified incomplete execution of the Redis multi-client integration suite and limitations around timeout and fallback behaviour.

Required work includes:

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

Broader cluster, high-availability and distributed-scale validation will remain part of subsequent releases.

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

The following should remain unchanged unless a separately reviewed defect requires correction.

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

**Estimated delivery:** 1–2 weeks with agent assistance, subject to migration findings.

---

# 4. v0.7.0 — Platform Modernisation and External Evaluation Readiness

**Primary objective**

Make AI-Sentinel easier to evaluate independently using external datasets, strengthen research reproducibility and establish current engineering performance evidence.

This release should make the framework considerably more accessible to universities, researchers, government agencies, financial institutions and other organisations interested in conducting controlled evaluations.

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
- Document supported and unsupported input formats.
- Establish dataset compatibility checks.
- Introduce deterministic conversion into existing evaluation contracts.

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

Document minimum data requirements, optional fields and limitations associated with each category.

## C. Privacy-preserving external evaluation

- Enable organisations to evaluate authorised datasets within their own environments.
- Support local dataset processing.
- Minimise required data fields.
- Support pseudonymous identity representation.
- Avoid unnecessary collection of request contents.
- Maintain separation between detector inputs and evaluation labels.
- Produce aggregate evaluation reports.
- Document data retention and deletion responsibilities.
- Support approved sharing of aggregate findings.
- Document limitations arising from missing or unavailable information.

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
- Record Git commit identity.
- Record build and runtime information.
- Record evaluation configuration.
- Record scorer identity.
- Record dataset identity and provenance.
- Record input and output checksums.
- Record random seeds and experiment controls.
- Preserve historical evaluation references.
- Separate current execution evidence from historical reference metadata.
- Prevent accidental overwriting of established reference evidence.
- Improve machine-readable evaluation manifests.

This directly addresses the historical version-identification questions previously raised during the technical media review.

## E. Research reproducibility infrastructure

- Establish a versioned research artifact index.
- Map the three existing research manuscripts to their implementations.
- Identify publicly available and unavailable research materials.
- Provide documented reproduction instructions.
- Establish expected aggregate results.
- Verify selected experiments from clean environments.
- Document dataset sources and licensing.
- Establish consistent experiment configuration records.
- Document research limitations and assumptions.
- Improve independent researcher onboarding.
- Preserve experimental implementations separately from runtime defaults.

## F. Performance benchmarking

Establish a representative performance baseline for the modernised framework.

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
| Spring Boot integration | Application-level processing overhead |
| Remote evaluation | Cross-service communication overhead |
| Long-running tests | Stability and resource behaviour |

Performance evidence should clearly identify the tested release, hardware, configuration, workload and measurement methodology.

## G. Contributor and researcher experience

- Provide a complete candidate detector contribution example.
- Document detector registration and evaluation.
- Improve feature contribution guidance.
- Improve dataset contribution guidance.
- Provide examples for controlled detector comparisons.
- Improve experiment creation instructions.
- Provide guidance for interpreting evaluation results.
- Introduce narrowly scoped detector disagreement reporting where useful.
- Improve troubleshooting documentation.
- Verify onboarding with an independent first-time-user review.

## H. Operational pilot preparation

- Establish a controlled pilot checklist.
- Document MONITOR-mode integration.
- Establish operational ownership requirements.
- Define performance measurement expectations.
- Document failure and recovery behaviour.
- Provide evaluation reporting templates.
- Document rollback procedures.
- Establish a partner handover package.
- Define how external evidence should be recorded.

### Release acceptance criteria

- External dataset example executes successfully from a clean checkout.
- Labelled and unlabelled workflows produce appropriate metrics.
- Missing features are reported without fabricated values.
- Evaluation provenance accurately identifies the executing release.
- Historical reference evidence remains unchanged.
- Representative performance measurements are reproducible.
- A first-time researcher can reproduce the documented workflow.
- An external organisation can follow the local evaluation instructions.

**Estimated delivery:** 2–4 weeks following v0.6.0.

---

# 5. v0.8.0 — Behavioural Intelligence and Research Integration

**Primary objective**

Translate the findings from AI-Sentinel’s three research studies into measurable engineering improvements, beginning with experimental capabilities and controlled comparisons.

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

- Feature contribution reporting.
- Feature ablation workflows.
- Configurable experimental feature combinations.
- Feature correlation analysis.
- Feature stability measurement.
- Identity-level and endpoint-level signal comparison.
- Alternative statistical aggregation.
- Explanation consistency evaluation.
- Feature-level confidence reporting.

## D. Research validation methodology

All research-derived changes should be assessed using:

- Existing statistical reference implementations.
- Controlled experiment configurations.
- Matched random seeds.
- Multiple seed families.
- Independent evaluation datasets.
- Held-out evaluation workloads.
- Consistent thresholds where appropriate.
- Normalised performance metrics.
- Behavioural coverage measurements.
- Computational and memory measurements.
- Compatibility regression tests.

### Promotion criteria

An experimental improvement should become a runtime default only when evidence establishes:

- Repeatable practical benefit.
- Acceptable false-alarm performance.
- Acceptable detection coverage.
- Explainable behaviour.
- Manageable computational overhead.
- Compatibility with existing integrations.
- Documented limitations and migration requirements.

**Estimated engineering effort:** 20–35 engineer-days, divided into independently reviewable research and engineering packages.

---

# 6. v0.9.0 — Advanced Machine Learning and Operational Validation

**Primary objective**

Strengthen AI-Sentinel’s existing machine-learning capabilities, establish meaningful comparative evidence and introduce additional approaches where they address demonstrated limitations.

## A. Isolation Forest improvements

- Expand training population size.
- Evaluate different training population compositions.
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

These are research candidates. Implementation should be prioritised according to demonstrated benefits, data requirements and operational costs.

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

## E. Operational validation

- Expand representative workload testing.
- Measure application integration overhead.
- Evaluate operational resource consumption.
- Evaluate supporting-service failure behaviour.
- Assess recovery during legitimate behavioural changes.
- Evaluate deployment configuration consistency.
- Incorporate approved independent evaluation findings.
- Produce version-specific operational evaluation reports.

**Estimated delivery:** 4–8 weeks, depending on the selected research candidates and available evaluation data.

---

# 7. v0.10.0 — Ecosystem Expansion and Scalability

**Primary objective**

Expand AI-Sentinel’s practical integration capabilities, operational scalability and accessibility across technology ecosystems.

## A. Framework integrations

Evaluate demand and feasibility for:

- Additional Java framework integrations.
- Expanded .NET integration.
- Python integration.
- Node.js and TypeScript integration.
- API gateway integration.
- Framework-neutral HTTP integration.
- Containerised reference deployments.
- Kubernetes deployment examples.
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

## D. Research and contributor ecosystem

- Additional dataset adapters.
- Expanded public evaluation examples.
- Reusable research experiment templates.
- Independent detector contribution examples.
- Reusable dataset validation tools.
- Cross-framework evaluation contracts.
- Public research opportunities.
- Contributor onboarding improvements.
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

**Estimated delivery:** To be determined following evaluation of integration demand and scalability findings.

---

# 8. v1.0.0 — Stable Public Contracts and Operational Maturity

**Primary objective**

Establish AI-Sentinel as a stable, independently evaluable open-source behavioural risk framework with clearly defined public contracts and documented operational characteristics.

### Proposed readiness criteria

| Area | Expected maturity |
|---|---|
| Public API | Stable and documented |
| Behavioural engine | Reproducibly evaluated |
| Statistical detection | Calibrated within documented conditions |
| Machine learning | Empirically evaluated for supported use cases |
| Framework integrations | Independently tested |
| Configuration | Stable and versioned |
| Performance | Representative benchmarks available |
| Distributed state | Supported configurations verified |
| Research reproducibility | Documented and independently executable |
| External datasets | Supported through documented contracts |
| Operational validation | Documented independent evidence for operational claims |
| Documentation | Complete and consistent |
| Contributor experience | Independently verified |
| Release engineering | Repeatable and reliable |
| Migration policy | Established |
| Maintenance policy | Established |

The v1.0.0 decision should be based on software maturity, contract stability and the evidence supporting the intended release claims.

---

# 9. Parallel external research and operational validation track

This activity should begin during v0.6.0 preparation and progress independently of the software release schedule.

| Activity | Proposed starting point |
|---|---|
| Define external research data requirements | v0.6.0 |
| Establish appropriate dataset suitability criteria | v0.6.0 |
| Prepare external evaluation methodology | v0.6.0 |
| Develop dataset mapping capabilities | v0.7.0 |
| Prepare partner-operated evaluation package | v0.7.0 |
| Establish aggregate reporting format | v0.7.0 |
| Evaluate authorised external datasets | As available |
| Conduct independent research reproduction | As available |
| Conduct controlled MONITOR-mode evaluation | Following platform verification and authorisation |
| Measure operational reliability | During evaluation |
| Measure representative performance | During evaluation |
| Assess legitimate behavioural changes | During evaluation |
| Measure detection effectiveness where reliable labels exist | During evaluation |
| Obtain independent operator feedback | During evaluation |
| Produce approved external evaluation reports | Following evaluation |
| Incorporate findings into engineering roadmap | Continuous |

Potential participating organisations include:

- Government agencies.
- Municipal and state technology departments.
- Universities and research laboratories.
- Financial institutions.
- Healthcare organisations.
- Utilities.
- Critical infrastructure operators.
- Cloud and digital service providers.
- Independent cybersecurity researchers.

External dataset provision, research collaboration, operational evaluation and production adoption should be recorded as separate accomplishments.

---

# 10. Original Astra backlog mapped to revised releases

Every principal work package identified in the December assessment is retained.

| ID | Original work package | Revised release |
|---|---|---|
| B01 | Supported platform upgrades | v0.6.0 |
| B02 | Execution provenance and release verification | v0.6.0–v0.7.0 |
| B03 | Research reproducibility and artifact availability | v0.7.0 |
| B04 | External dataset mapping | v0.7.0 |
| B05 | Current integration and performance evidence | v0.6.0–v0.7.0 |
| B06 | Baseline maturity and coverage diagnostics | v0.8.0 |
| B07 | Behavioural learning and recovery improvements | v0.8.0 |
| B08 | Representative Isolation Forest evaluation | v0.9.0 |
| B09 | Detector contribution examples and observability | v0.7.0–v0.9.0 |
| B10 | External organisational MONITOR pilot | Parallel validation track |

# 11. Immediate development assignments — v0.6.0

| Assignment | Scope | Deliverable |
|---|---|---|
| **R1** | Spring Boot and Java dependency modernisation | Supported Java integration |
| **R2** | .NET 10 migration | Updated reference implementation |
| **R3** | Dependency maintenance, build tooling and CI | Reliable build and verification infrastructure |
| **R4** | Redis, Docker and integration reliability | Verified supporting-service behaviour |
| **R5** | Full regression and compatibility testing | Engineering acceptance evidence |
| **R6** | Documentation and independent release audit | Release candidate |
| **R7** | Final packaging and publication | Approved v0.6.0 release |

R1 and R2 can proceed in parallel where their implementation boundaries permit. R3 can overlap with these assignments once the target dependency versions are established.

# 12. Long-term engineering principles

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
- Publish limitations alongside demonstrated results.
- Ensure every release provides identifiable engineering or research value.

## Strategic outcome

Each release should answer a specific question about AI-Sentinel's progression.

| Release | Question answered |
|---|---|
| **v0.6.0** | Can developers integrate AI-Sentinel using a modern, supported technology stack? |
| **v0.7.0** | Can independent organisations evaluate AI-Sentinel using their own authorised data? |
| **v0.8.0** | Can our research findings measurably improve behavioural detection? |
| **v0.9.0** | Can machine learning deliver demonstrable advantages over the statistical baseline? |
| **v0.10.0** | Can AI-Sentinel support broader technology ecosystems and operational environments? |
| **v1.0.0** | Has AI-Sentinel established the engineering stability and evidence required for a mature public framework? |

This is the agreed master engineering and research roadmap, with v0.6.0 as the immediate execution priority. The later releases remain adjustable as research results and independent evaluations provide new evidence.
