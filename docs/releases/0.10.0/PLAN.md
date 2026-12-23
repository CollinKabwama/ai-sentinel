# v0.10.0 — Advanced Machine Learning and Operational Validation

**Status: Proposed.** Not implemented.

Authority: [roadmap](../../ROADMAP.md). This plan retains the complete previous advanced machine-learning workstream.

## Objective

Strengthen existing machine-learning capabilities, establish comparative evidence and introduce additional approaches only where they address demonstrated limitations.

## Scope retained

- Expanded Isolation Forest evaluation, training-population optimisation, calibration, drift monitoring and lifecycle management.
- Context-aware behavioural modelling and confidence-aware risk scoring.
- Sequence-based detector research and additional detector comparisons.
- Explainable machine learning.
- Operational reliability measurements and independent operational validation.

Candidate approaches remain research candidates: incremental anomaly detection, One-Class SVM, Local Outlier Factor, Random Cut Forest, population-based models, context-aware models, ensembles, autoencoders, time-series models and sequence models.

## Extensions

Evaluate coverage for human identities, machine identities, AI agents, task-aware patterns, agent activity sequences, cross-tool relationships and resource-consumption anomalies.

## Acceptance criteria

- Every additional detector is compared with existing statistical baselines before promotion.
- Conditions where machine learning helps, and where simpler methods remain preferable, are documented.
- Model lifecycle, rollback and shadow comparison remain distinct from production default changes.
- Operational claims require independent validation evidence.
- Adoption remains evidence-dependent.
