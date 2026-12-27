# v1.0.0 readiness

**Status: Evidence-dependent.** This matrix preserves previous v1.0.0 maturity requirements and classifies them. It is not a claim that the criteria are met.

Authority: [roadmap](../../ROADMAP.md). Qualification stage: v1.0.0-RC1.

## How to read this matrix

| Class | Meaning |
|---|---|
| Mandatory for stable core | Required before v1.0.0 of the core framework |
| Mandatory for supported integrations | Required for each integration declared supported |
| Mandatory for specific operational claims | Required only if that claim is made |
| Experimental capability requirements | Required if an experimental module is shipped |
| Desirable external evidence | Strengthens confidence; not a commercial prerequisite |
| Future enhancement | May remain after v1.0.0 if labelled |

## Maturity matrix

| Criterion | Class | Current position |
|---|---|---|
| Stable public APIs | Mandatory for stable core | Not yet declared stable |
| Stable configuration contracts | Mandatory for stable core | Versioned in published lines; stability policy still to be declared |
| Versioned event schemas | Mandatory for stable core | Evaluation-event schema version exists; stability review outstanding |
| Stable remote evaluation contracts | Mandatory for supported integrations | Published wire contract exists; 1.0 stability review outstanding |
| Documented compatibility policy | Mandatory for stable core | Partial via migration notes; 1.0 policy outstanding |
| Documented migration policy | Mandatory for stable core | Present for published upgrades; 1.0 policy outstanding |
| Supported runtime platforms | Mandatory for supported integrations | 0.6.0 platforms published; 1.0 support matrix outstanding |
| Reproducible behavioural evaluation | Mandatory for stable core | Repository evaluation exists; 1.0 reproduction bar outstanding |
| Statistical detection calibration | Mandatory for stable core | Implemented; documented calibration conditions outstanding |
| Empirical machine-learning evaluation | Mandatory for specific operational claims | Limited; required before ML default claims |
| Representative performance benchmarks | Mandatory for specific operational claims | Historical baselines exist; current representative baseline outstanding |
| Distributed-state reliability | Mandatory for supported integrations | Single-JVM Redis evidence exists; broader claims outstanding |
| External dataset evaluation | Mandatory for stable core if claimed as supported | BYO contracts exist; general mapping outstanding |
| Independent consumer testing | Mandatory for supported integrations | Performed for published lines; 1.0 repeat outstanding |
| Operational evidence for public claims | Mandatory for specific operational claims | Not established |
| Complete user documentation | Mandatory for stable core | Substantial; 1.0 completeness review outstanding |
| Contributor documentation | Mandatory for stable core | Established; independent verification outstanding |
| Maintenance policy | Mandatory for stable core | Outstanding |
| Deprecation policy | Mandatory for stable core | Outstanding |
| Repeatable publication procedures | Mandatory for stable core | Used for published releases; 1.0 audit outstanding |
| Release integrity | Mandatory for stable core | Signed publication process exists; 1.0 verification outstanding |
| Independent engineering sign-off | Mandatory for stable core | Outstanding |
| Agent/machine monitoring | Experimental capability requirements | Planned; may remain experimental after 1.0.0 if labelled |
| External partnerships or adoption | Desirable external evidence | Not assumed |
| Additional language ecosystems | Future enhancement | Proposed for later evaluation |

## v1.0.0-RC1 qualification

Mandatory RC activities: public API inventory and compatibility review; configuration, wire-protocol and event-schema stability; behavioural, dependency and framework compatibility; upgrade and rollback testing; installation from published artifacts; full regression; reproducibility; representative performance; distributed-state and operational reliability testing; independent consumer integration; external evaluation documentation; maintenance, contributor and documentation review; release-automation verification; independent final engineering audit.

### Release-candidate rules

- **Acceptance:** Every mandatory core and declared-integration criterion is evidenced or explicitly deferred by maintainer-approved change control.
- **Release-blocking severity:** Compatibility breaks without migration, failed mandatory regression, unreproducible required evidence, undocumented supported-surface gaps, and unverified publication integrity.
- **Permitted changes during qualification:** Release-blocking fixes, documentation corrections and narrowly reviewed compatibility repairs. New strategic features are out of scope.
- **Regression handling:** Any fix invalidates affected evidence and requires rerunning those gates.
- **Additional candidates:** Create RC2 or later if blocking issues remain. RC1 does not automatically become v1.0.0.
- **Final approval:** Maintainer approval is required after independent audit.

## Stable-release clarifications

1. v1.0.0 is determined by engineering maturity, evidence, stable contracts and maintainer approval.
2. Completing every possible future capability is unnecessary for a stable core release.
3. Experimental modules may remain experimental after v1.0.0 if status and compatibility boundaries are explicit.
4. A new detector must demonstrate suitability before becoming supported default behaviour.
5. Independent operational evidence is required for operational effectiveness claims.
6. External partnerships, publications and adoption must never be fabricated or assumed.
7. Commercial customers are not a prerequisite for an open-source stable release.
8. The roadmap may be adjusted through explicit maintainer-approved change control when readiness criteria justify it.
