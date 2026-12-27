# NexRitme engineering guide

## Identity and workflow

Tools v4.2 governs: its README is the always-active work contract and its working-method skills in `skills/` load on demand. A chat AI has no HOST access and works by manual workflow, with mandatory `.inspect`/`.patch` transport for extensive or complex work; a terminal agent has direct HOST access and works by agent delegation. This document adds project contracts only; it does not copy or override Tools.

NexRitme is a released native Android rhythm trainer, rebranded from NexRhythm by explicit USER decision on 2026-12-24. The active application is `nexritme_app/`, implemented in Kotlin with Jetpack Compose, Material 3 and a custom `AudioTrack` engine. Resolve and verify the active Git checkout before working. Run project commands from that repository root.

Follow [Tools](https://github.com/fahmirizrev/Tools) v4.2 for the universal workflow and authorization boundaries through its canonical README and skills.

```text
DISCUSS → INSPECT → PATCH → USER VALIDATE → CLOSEOUT
```

Use the required reading and reanchor rules in [AGENTS.md](AGENTS.md). The USER controls scope, change authorization, acceptance and publication. Technical verification and USER acceptance are separate decisions. If an authority is unavailable, report the missing evidence and block only the actions that depend on it.

## Product direction

NexRitme follows the documented scope in [document 02](docs/02_NEXRITME_PRODUCT_SCOPE.md) and the current milestone sequence in [CURRENT_HANDOFF.md](CURRENT_HANDOFF.md). Preserve Basic, My Exercise and Polyrhythm, fit-to-screen training UI, timing accuracy, stable terminology, application ID `com.nexritme.app` and production signing identity unless an explicit USER decision changes them.

Rhythm Analyzer is user-facing as the fourth tab since the 2026-12-28 shell wiring (file analysis plus LIVE microphone estimate, accuracy pending device validation); keep odd-meter grouping deferred. Tap tempo was implemented in M03 and accepted by the USER. Require validation before exposing any experimental, deferred, or promoted-but-unbuilt functionality in the released product. An existing implementation alone is insufficient.

Development is documentation-first and specification-driven. Establish accepted product requirements, architecture boundaries, technical contracts and verification criteria before dependent implementation. Use responsibility-based modular architecture with explicit ownership and minimal necessary abstraction. Do not introduce additional modules, services, runtimes, dependencies or technology stacks without a demonstrated engineering need and applicable USER authorization.

## Sources of truth

Resolve NexRitme product intent and USER authorization according to Tools v4.2; active project documentation defines its owned product contracts, and `CURRENT_HANDOFF.md` records current state, not independent policy. Preserve accepted project decisions outside the changed scope.

For implementation facts, use the current repository and source, current terminal/build/test evidence, current runtime evidence, current screenshots and reports, active documentation assumptions, and historical development material, in that order. Match the evidence to the claim. Effective build and runtime behavior require direct evidence for the specific configuration or scenario. Local notes never override repository or source evidence.

## Architecture and ownership

One `MainActivity` hosts the Compose root and one composition-scoped `RhythmAudioEngine` owns `AudioTrack` playback and timing; trainer state is in-memory Compose `remember` state in `TrainerScreen`. The numbered [architecture specification](docs/05_NEXRITME_ARCHITECTURE.md) owns component responsibilities, current source evidence and the PROPOSED M02 per-section split of `MainActivity.kt`. Do not create hidden state owners or a second playback runtime.

## Engineering and evidence

- Inspect current repository evidence before changing source. Preserve unrelated user changes and prefer the smallest change that correctly solves the task.
- Obtain approval before adding dependencies or replacing architecture or state management. Perform large refactors only when explicitly requested.
- Keep audio, timing, presentation and lifecycle ownership explicit. Do not silently change unrelated UI, interaction or behavior. Record unrelated findings as concerns for separate decisions.
- If implementation evidence is insufficient, perform one scoped discovery from the relevant entry point through direct callers, consumers, boundaries, tests and configuration. Keep project-local temporary evidence under `temp/`. Keep temporary findings out of permanent project rules.

### Manual patches

Use Tools' manual FIND/REPLACE format when a manual source patch is requested. Each independent patch uses `FILE`, `SECTION`, `FIND`, `REPLACE`, and `EFEK`, in order. Put FIND and REPLACE in separate plaintext fenced code blocks. FIND must match the exact current source at one sufficiently anchored location. Preserve indentation, whitespace and literal source. Provide the complete replacement block and keep ellipses, illustrative placeholders and directions out of both exact blocks. Put the intended effect and relevant regression risk under EFEK, outside the code fences.

## Verification

Select checks proportionate to the change and add release-specific checks when release configuration or artifacts are involved. These are the standard NexRitme commands from the verified repository root. See the [technical specification](docs/06_NEXRITME_TECHNICAL_SPECIFICATION.md) for the corresponding gates.

```powershell
& {
    git diff --check
    if ($LASTEXITCODE -ne 0) { throw "git diff --check failed ($LASTEXITCODE)" }

    .\nexritme_app\gradlew.bat -p nexritme_app test
    if ($LASTEXITCODE -ne 0) { throw "Gradle test failed ($LASTEXITCODE)" }

    .\nexritme_app\gradlew.bat -p nexritme_app assembleDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle assembleDebug failed ($LASTEXITCODE)" }
}
```

When device installation and launch are required and authorized, use the following commands from the same root with one intended, authorized device or emulator attached.

```powershell
& {
    adb devices
    if ($LASTEXITCODE -ne 0) { throw "adb devices failed ($LASTEXITCODE)" }

    .\nexritme_app\gradlew.bat -p nexritme_app installDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle installDebug failed ($LASTEXITCODE)" }

    adb shell am force-stop com.nexritme.app
    if ($LASTEXITCODE -ne 0) { throw "adb force-stop failed ($LASTEXITCODE)" }

    adb shell monkey -p com.nexritme.app -c android.intent.category.LAUNCHER 1
    if ($LASTEXITCODE -ne 0) { throw "adb launch failed ($LASTEXITCODE)" }
}
```

On Ubuntu use the native NexDroid build mirror via `nexdroid build nexrhythm`; execute other authorized wrapper tasks in the synchronized native workspace using Bash, with native SDK configuration, and deploy an authorized standalone APK with `nexdroid install`. Do not share build intermediates between OSes.

Use the shared [NexDroid](https://github.com/fahmirizrev/NexDroid) environment as the primary development and interactive verification target. Resolve the exact online ADB transport before every device-specific operation. Changes affecting UI, audio, timing, interaction or device behavior require runtime validation. Automated checks provide static, test or build evidence only. Report `IMPLEMENTED`, `VERIFIED`, `RUNTIME_VALIDATED`, `CONCERN`, `KNOWN_LIMITATION`, `OUT_OF_SCOPE` and `BLOCKED` distinctly, as applicable.

## Documentation and repository policy

- Write active and public documentation in English with one physical line per paragraph or list item. Mark proposed behavior and unresolved decisions explicitly.
- Public file scope: `docs/`, `nexritme_app/`, `notes/`, `temp/`, `.gitignore`, `AGENTS.md`, `CURRENT_HANDOFF.md`, `GUIDE.md`, `README.md`, plus the approved exceptions `LICENSE` and `.github/`.
- Keep `notes/` and `temp/` ignored and local-only; use `temp/` for temporary project-local evidence and implementation artifacts. `docs/history/` is local-only ignored provenance and never published. Never commit local-only evidence, secrets or signing material.
- Before an authorized commit, verify the relevant change, run `git diff --check`, inspect `git status`, stage only relevant files, confirm local-only evidence is excluded and inspect the staged file list. Do not use `git add .` for controlled NexRitme closeout.

## Branching policy

Use mainline development with historical branches. `main` is the sole active development branch; preserve the superseded public release on historical branch `0.1.0-beta` at `bff467b374bcd5c9ba60b1c006ca58e25ad16b2a`, the exact peeled commit of `v0.1.0-beta`, already on `origin`. Historical branches are archival references, not parallel development branches. Follow the [branching and versioning contract](docs/06_NEXRITME_TECHNICAL_SPECIFICATION.md#2-verify-versioning) for technical rules and verification. Branch creation, commit, push and release publication remain separately authorized operations under Tools.

## Release and maintenance

Follow the [release contract](docs/06_NEXRITME_TECHNICAL_SPECIFICATION.md#release-contract). Freeze the accepted candidate before release work. Verify identity, versioning, stable production signing, the actual signed artifact, installation, supported-device runtime behavior, documentation and repository hygiene. Update [release history](CHANGELOG.md) with factual entries. Tag only after release acceptance and with publication authorization. Keep unrelated features out of release cutover and stabilization.

Use GitHub Issues, changelog entries, release notes and the root `CURRENT_HANDOFF.md` for normal maintenance. Keep temporary task progress out of this guide and the agent entry point.
