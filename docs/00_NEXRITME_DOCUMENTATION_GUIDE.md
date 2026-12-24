# NexRitme — Documentation Guide

## 1. Purpose

NexRitme uses documentation-first, specification-driven development. This numbered set is the durable source-of-truth contract for the rebranded product, parallel in structure to NexPlay docs 00–06. It describes the protected baseline from source and separately identifies proposed changes; it does not imply that proposed changes have been implemented or accepted.

## 2. Ownership

| Document | Subject |
| --- | --- |
| 00 | Documentation governance, status and traceability |
| 01 | Identity, provenance, objectives, product positioning and technology direction |
| 02 | Included capabilities, exclusions and M01 scope |
| 03 | Functional requirements and observable behavior |
| 04 | Presentation, navigation and interaction contracts |
| 05 | Architecture, state, source ownership and section-decomposition proposal |
| 06 | Technical, privacy, compatibility, verification, branching and release contracts |

Tools v4.1 governs universal execution through its canonical README and skills; the root [GUIDE.md](../GUIDE.md) governs project-specific execution; the USER determines acceptance and authorization. The root [CURRENT_HANDOFF.md](../CURRENT_HANDOFF.md) records current state, not independent policy. The public [README.md](../README.md) describes the product. Historical and exploratory material under `docs/history/` and ignored local `notes/` preserves provenance and does not become a second active specification.

## 3. Status and traceability

| Status | Meaning |
| --- | --- |
| BASELINE | Existing documented or source-observed behavior, with evidence scope stated |
| ACCEPTED | Explicit USER decision within the stated scope |
| PROPOSED | Candidate contract requiring acceptance before dependent implementation |
| TBD | Material question unresolved after available investigation |
| VERIFIED | Specific claim established by appropriate evidence, not USER acceptance |

Use stable FR, UX and TS identifiers; never repurpose retired identifiers. Connect each change to affected requirements, ownership, protected behavior, tests and USER validation. Keep implementation facts distinct from product intent. Resolve material TBD entries before dependent work; do not invent missing behavior. Record disagreements between documentation, source and runtime explicitly.

## 4. Writing and maintenance

Write active documents in English with one physical line per paragraph or list item. Keep requirements observable, terminology stable, duplication minimal and each subject in its owning document. Use progressive elaboration: specify only what is justified by the current scope and evidence. Update linked requirements and verification criteria when a contract changes. Preserve existing accepted behavior outside the authorized change.

## 5. Reference and acceptance

Structural reference: NexPlay numbered docs 00–06 at `1f37ac7331ee8b476804c1e5a3e440a9b8710920`. Universal authority: `fahmirizrev/Tools` v4.1 at `d03e41ced8f42f5ca0ea4786c6a4cdd936685fc5`. Source baseline for this set: NexRhythm `main` at `0179a7f275010c195a17265a41941c226e6fe295`, inspected 2026-12-24. The M01 document set requires USER validation per slice; no candidate document independently authorizes application behavior changes or publication.
