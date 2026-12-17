# NexRhythm engineering guide

## Authority and workflow

Follow the universal workflow defined in [Tools](https://github.com/fahmirizrev/Tools) and the reading order in [AGENTS.md](AGENTS.md). The USER determines scope, authorization, acceptance, and publication.

```text
DISCUSS → INSPECT → PATCH → USER VALIDATE → CLOSEOUT
```

Use the current repository and source as evidence for implementation facts. Consult historical or archived material only when it supplies evidence needed for the task.

## Product identity and invariants

NexRhythm is a native Android rhythm learning and practice application. The active Android project is [nexrhythm_kotlin/](nexrhythm_kotlin/). The product is intentionally small and focused on clear, accurate rhythm training.

The released trainer modes are **Basic**, **My Exercise**, and **Polyrhythm**. Preserve clear rhythm-training concepts, fit-to-screen practice UI, accurate audio and timing, and released terminology unless an explicit product decision changes it.

- Keep **Rhythm Analyzer** hidden until its musical interpretation is sufficiently reliable and validated.
- Keep **odd-meter grouping** deferred and treat it separately from basic time-signature support.
- Require validation before promoting any experimental or deferred functionality to the released product. An existing implementation alone is insufficient.

## Technical baseline and engineering constraints

Use Kotlin, Jetpack Compose, Material 3, the custom Android `AudioTrack` engine, and native Android media APIs.

- Introduce Navigation Compose only when there is a concrete need and explicit architectural justification.
- Add third-party audio playback dependencies only when there is a concrete need.
- Preserve the current architecture and state approach when the motivation for replacement is stylistic consistency.
- Preserve stable rhythm and audio behavior in work unrelated to timing.
- Prefer the smallest safe change that solves the problem. Preserve unrelated user work and report unrelated findings separately.
- Avoid speculative refactoring and unnecessary abstraction. Require material justification for dependency changes.
- Keep the authorized product scope and use consistent released terminology.

## Development environment

Use the canonical [NexDroid](https://github.com/fahmirizrev/NexDroid) Google Play API 36 x86_64 guest on Windows or Ubuntu, with independent OS-local userdata and native toolchains. The accepted debug build baseline uses JDK 21, Gradle 9.5.0, AGP 9.3.2 and Kotlin Compose 2.2.10; compile SDK 36.1, target 36 and min 26 remain unchanged. Build with the project wrapper on Windows or `nexdroid build nexrhythm` on Ubuntu, which synchronizes source to a native build mirror. On Ubuntu execute other authorized wrapper tasks in that synchronized native workspace, not the shared Windows build directories. Use `nexdroid install` with an authorized standalone APK on Ubuntu, and resolve the exact online ADB target before any device-specific operation. No product, timing, release or signing change is implied.

## Project verification

Run the following checks as applicable from the verified Git repository root. The checkout location is HOST-local. The paths below are relative repository contracts.

```powershell
& {
    git diff --check
    if ($LASTEXITCODE -ne 0) { throw "git diff --check failed ($LASTEXITCODE)" }

    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin test
    if ($LASTEXITCODE -ne 0) { throw "Gradle test failed ($LASTEXITCODE)" }

    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin assembleDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle assembleDebug failed ($LASTEXITCODE)" }
}
```

When device installation and launch are required and authorized, use the following commands from the same root with one intended, authorized device or emulator attached.

```powershell
& {
    adb devices
    if ($LASTEXITCODE -ne 0) { throw "adb devices failed ($LASTEXITCODE)" }

    .\nexrhythm_kotlin\gradlew.bat -p nexrhythm_kotlin installDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle installDebug failed ($LASTEXITCODE)" }

    adb shell am force-stop com.nexrhythm.app
    if ($LASTEXITCODE -ne 0) { throw "adb force-stop failed ($LASTEXITCODE)" }

    adb shell monkey -p com.nexrhythm.app -c android.intent.category.LAUNCHER 1
    if ($LASTEXITCODE -ne 0) { throw "adb launch failed ($LASTEXITCODE)" }
}
```

Changes affecting UI, audio, timing, interaction, or device behavior require runtime validation. Automated checks provide static, test, or build evidence. Record `RUNTIME_VALIDATED` only for behavior actually observed at runtime. Use Tools' evidence and USER VALIDATE conventions and report the applicable project status, such as `IMPLEMENTED`, `VERIFIED`, `RUNTIME_VALIDATED`, `CONCERN`, `KNOWN_LIMITATION`, `OUT_OF_SCOPE`, `HUMAN_REVIEW_REQUIRED`, or `BLOCKED`.

## Documentation and local workspace

Keep durable project information in source, [AGENTS.md](AGENTS.md), this guide, [README.md](README.md), and active [docs/](docs/). Write public-facing project documentation in English. A root `ROADMAP.md` is conditional on the maintenance policy below.

Keep local engineering context under ignored `notes/`, `prompt/`, `patches/`, and `patches/output/`. Use `notes/CURRENT_HANDOFF.md` for chat or implementation continuation when needed. Keep current task progress there and resolve implementation facts against the current source. Historical or exploratory notes belong in `notes/archive/` and serve as historical evidence.

## Release invariants

[docs/RELEASING.md](docs/RELEASING.md) defines the signed-release process. Preserve the tag-driven contract in [.github/workflows/android-release.yml](.github/workflows/android-release.yml), including its extraction of release notes from [docs/CHANGELOG.md](docs/CHANGELOG.md).

- Use each release tag for a single source revision. Increase Android `versionCode` for every published Android build.
- Keep release signing material outside the repository. Never commit keystores, signing passwords, or private credentials.
- If the changelog must move or be renamed, update the release workflow deliberately and re-verify it.
- Mark a release as verified only after the workflow succeeds and the distributed release assets are inspected.

## Roadmap and maintenance

NexRhythm is a released public beta. Ordinary maintenance does not require an active roadmap. Create a root `ROADMAP.md` only for a meaningful multi-step product, technical, migration, or release cycle with explicit gates and acceptance evidence.

Track smaller maintenance work through issues, release-relevant changelog entries, and local continuation state in `notes/CURRENT_HANDOFF.md` when needed.
