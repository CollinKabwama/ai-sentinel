# v0.9.0 — Behavioural Intelligence and Research Integration

**Status: Planned.** Not implemented.

Authority: [roadmap](../../ROADMAP.md). This plan retains the complete previous Behavioural Intelligence and Research Integration workstream and adds identity-class applicability checks.

## Objective

Translate findings from the three existing research studies into measurable engineering improvements, starting with experimental capabilities and controlled comparisons.

## A. Self-gated baseline learning

Retain variance-collapse, false-alarm, startup lock-in, learning-bias, drift, instability and corrected-learning investigations. Preserve the existing statistical scorer as reference. Evaluate alternative learning policies, adaptation, legitimate recovery, calibration/coverage trade-offs and independent-dataset reproduction. Include learning-gate behaviour, baseline stability, correction candidates, long-term adaptation, sensitivity preservation and contamination safeguards.

## B. Behavioural baseline maturity

Retain cold-start, limited history, early uncertainty, sparse endpoints, expiration, persistent historical influence, slow recovery and coverage reporting. Expose sample counts, maturity, age, coverage, insufficient history, confidence diagnostics, fallback evaluation, reset visibility and observation-window effects. First implementations should expose diagnostics without changing enforcement decisions.

## C. Feature selection and evidence fusion

Retain configurable subsets, stability diagnostics, minimal feature sets, alternative fusion, weak-signal research, explanation evaluation and cross-dataset validation. Include contribution reporting, ablation, experimental combinations, correlation, identity/endpoint comparison, aggregation alternatives and feature-level confidence.

## D. Research validation and promotion

Require reproducible experiments, out-of-sample validation, independent datasets, comparative detector analysis, overhead measurement, confidence/uncertainty reporting and regression protection. Promote a default only after repeatable benefit, acceptable false alarms and coverage, explainability, manageable overhead, compatibility and documented limitations.

## E. Machine and agent applicability

Evaluate whether the findings apply to service accounts, automated workloads, AI agents, delegated identities, tool invocation patterns and task-specific baselines. Do not assume human-oriented API findings generalise automatically.

## Acceptance criteria

- Existing manuscript findings remain mapped to executable or explicitly unavailable artifacts.
- Experimental changes are compared with the current statistical reference.
- Enforcement defaults remain unchanged unless promotion criteria are met.
- Identity-class generalisation is reported separately where tested.
- Historical evaluation evidence remains unchanged.
