# NexRhythm Project Rules

> Durable project-specific engineering rules for developers and coding agents
> working in this repository.
>
> Current chat progress does not belong here. Universal collaboration workflow
> is defined outside the repository in the active Project Custom Instructions.

# 1. Project Identity

**Project:** NexRhythm
**Product type:** Rhythm learning and practice application
**Primary platform:** Android
**Primary implementation:** Native Kotlin, Jetpack Compose, Material 3, custom Android `AudioTrack`
**Repository root:** `C:\laragon\www\nexrhythm`

The active Android application lives under `nexrhythm_kotlin/`.

NexRhythm is intentionally small and focused on clear, accurate rhythm
training rather than broad feature accumulation.

# 2. Required Reading

Before implementation or review:

1. `AGENTS.md`
2. `README.md`
3. relevant active files under `docs/`
4. `notes/CURRENT_HANDOFF.md` when continuing active work and the file exists
5. actual current repository/source evidence
6. historical/archive material only when specifically needed as evidence

There is no requirement for an active roadmap during ordinary released-product
maintenance.

# 3. Product Invariants

The currently released trainer experience contains three active modes:

- Basic
- My Exercise
- Polyrhythm

Current deferred or experimental areas:

- Rhythm Analyzer remains hidden from the user-facing application until its
  musical interpretation is sufficiently reliable.
- Odd-meter grouping remains deferred and is treated separately from basic
  time-signature support.

Do not promote experimental functionality into the released product merely
because an implementation exists.

Preserve:

- clear rhythm-training concepts;
- fit-to-screen practice UI;
- accurate audio and timing behavior;
- current user-facing terminology unless a product decision explicitly changes
  it.

# 4. Technical Baseline

Current accepted technology:

- Kotlin
- Jetpack Compose
- Material 3
- Android `AudioTrack`
- native Android media APIs

Current architectural constraints:

- do not introduce Navigation Compose without a concrete need and explicit
  architectural justification;
- do not add third-party audio playback dependencies without a concrete need;
- do not replace the existing architecture or state approach merely for
  stylistic consistency;
- preserve stable rhythm and audio behavior when work is unrelated to timing.

# 5. Engineering Constraints

- Prefer the smallest safe change that solves the current problem.
- Preserve unrelated user work.
- Do not perform speculative refactors.
- Avoid unnecessary abstraction.
- Avoid dependency changes unless materially justified.
- Do not silently expand product scope.
- Keep user-facing terminology consistent with the released application.
- Experimental or deferred functionality requires validation before promotion.
- Treat unrelated findings as separate concerns rather than silently fixing
  them.

# 6. Project-Specific Verification

Run supported commands from the repository root.

Relevant baseline checks:

    git diff --check
    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin test
    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin assembleDebug

For device installation when required:

    adb devices
    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin installDebug
    adb shell am force-stop com.nexrhythm.app
    adb shell monkey -p com.nexrhythm.app -c android.intent.category.LAUNCHER 1

Runtime validation is required when changes affect UI, audio, timing,
interaction, or device behavior.

Use evidence-based status terms such as:

- IMPLEMENTED
- VERIFIED
- RUNTIME_VALIDATED
- CONCERN
- KNOWN_LIMITATION
- OUT_OF_SCOPE
- HUMAN_REVIEW_REQUIRED
- BLOCKED

Do not claim runtime validation from automated tests alone.

# 7. Documentation Policy

Tracked durable project truth belongs in:

- source code;
- `AGENTS.md`;
- `README.md`;
- active files under `docs/`;
- a future `ROADMAP.md` only when a meaningful multi-step cycle exists.

Local-only engineering context belongs in:

- `notes/`;
- `prompt/`;
- `patches/`;
- `patches/output/`.

`notes/CURRENT_HANDOFF.md` is continuation state only and must not override
current repository evidence.

Historical or exploratory notes may be kept locally under `notes/archive/` but
are not active project contracts.

Public-facing project documentation is written in English.

# 8. Release Invariants

NexRhythm has an established signed-release pipeline.

Preserve these rules:

- release tags must not be reused for different source code;
- Android `versionCode` must increase for every published Android build;
- release signing material must stay outside the repository;
- keystores, signing passwords, and private credentials must never be committed;
- the tag-driven release workflow is an active release contract;
- `.github/workflows/android-release.yml` currently reads release notes from
  `docs/CHANGELOG.md`.

Do not move or rename `docs/CHANGELOG.md` without deliberately updating and
re-verifying the release workflow.

A release is not verified until its workflow succeeds and distributed release
assets are inspected.

# 9. Roadmap and Maintenance

NexRhythm is already released as a public beta.

Do not keep an artificial roadmap alive during ordinary maintenance.

Create a new `ROADMAP.md` only when there is a meaningful multi-step product,
technical, migration, or release cycle with explicit gates and acceptance
evidence.

Small maintenance tasks can be tracked through issues, changelog entries when
release-relevant, and `notes/CURRENT_HANDOFF.md` for local continuation state.

# 10. Current State Pointer

Do not store current task progress in this file.

Use `notes/CURRENT_HANDOFF.md` when a chat or implementation handoff is needed.

Actual repository/source evidence remains authoritative for implementation
facts.
