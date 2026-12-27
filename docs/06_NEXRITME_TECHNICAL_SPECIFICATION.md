# NexRitme — Technical Specification

## 1. Status and baseline

Technical contract for NexRitme at M01. Existing implementation and released behavior remain protected. Version declarations below are source observations at `0179a7f`, not evidence of a fresh build. Do not change the stack solely to match another Nex project.

| ID | Item | Current configuration |
| --- | --- | --- |
| TS-PLAT-01 | Android identity | namespace/applicationId `com.nexritme.app`; minSdk 26, targetSdk 36, compile SDK 36.1 |
| TS-TOOL-01 | Build | Gradle 9.5.0, AGP 9.3.2, daemon toolchain 21, Java compatibility 11 |
| TS-TOOL-02 | Kotlin tooling | Kotlin Compose 2.2.10, Compose BOM 2026.02.01; no KSP plugin declared |
| TS-AUD-01 | Audio runtime | Custom `AudioTrack` engine at 48 kHz, 32 bundled WAV raw assets; no third-party audio dependency |
| TS-REL-01 | Historical metadata | versionName `0.1.0-beta`, versionCode 1; semantic-style `MAJOR.MINOR.PATCH[-PRERELEASE]` convention |

Version catalog `nexritme_app/gradle/libs.versions.toml`, application Gradle file and wrapper remain source authority for effective declared versions. The shared NexDroid environment is accepted as the primary development target. The 2026-12-18 scoped toolchain alignment and debug builds passed on Windows and Ubuntu; full application and release compatibility still require separate verification. M01 Slice 3 renamed the project directory from `nexrhythm_kotlin/` to `nexritme_app/` and updated path references; M02 renamed the package and application identity to `com.nexritme.app`.

## 2. Technical requirements and verification

| ID | Contract | Verification |
| --- | --- | --- |
| TS-ARCH-01 | Preserve one `AudioTrack` playback runtime and one authoritative trainer state owner. | Inspect `MainActivity.kt` and `RhythmAudioEngine.kt`; run unit tests and targeted device scenarios. |
| TS-ARCH-02 | Keep any composable decomposition behavior-preserving and reviewable; M02 split is PROPOSED. | Review diff, state ownership, imports and tests before and after each extraction. |
| TS-AUD-02 | Preserve timing calculations, denominator-aware beat duration, subdivision and polyrhythm event boundaries. | Run `RhythmAudioTimingTest`; verify audible and visual sync on device. |
| TS-TEM-01 | Tap tempo opens a Material 3 popup modal from the Tempo section and starts a fresh `TapTempo.Session()` on open. Taps inside the modal use monotonic `SystemClock.uptimeMillis()` timestamps owned by `TrainerScreen`, a pure six-interval average in `tempo/TapTempo.kt` with a 2,000 ms reset gap, integer rounding and 40–240 clamping, updating the shared BPM state live without stopping playback and keeping the last BPM on dismissal. | Run `TapTempoTest`; verify live tap behavior in the modal on device during playback, plus dismissal and fresh-session behavior. |
| TS-PRIV-01 | Maintain truthful disclosure of data handling and local-first behavior. | Inspect manifest, backup rules and data extraction rules; the only declared network use is the GitHub update check (INTERNET, REQUEST_INSTALL_PACKAGES and UPDATE_PACKAGES_WITHOUT_USER_ACTION for the background self-updater). |
| TS-VER-01 | Run proportionate automated and runtime checks; distinguish technical and USER acceptance. | Record exact revision, artifact, test results and device identity. |
| TS-ENV-01 | Use canonical NexDroid for normal development and emulator-supported runtime verification. | Verify AVD identity, online transport, boot completion, image identity and ABI. |
| TS-ENV-02 | Preserve shared host configuration, installed applications and persistent guest data. | Target-specific deployment and persistence checks; no unauthorized host or guest changes. |
| TS-REL-02 | Preserve signing identity, increment versionCode and verify exact signed artifact. | Release gate in section 8. |
| TS-REL-03 | Preserve `main` as the sole active branch and keep superseded releases on verified historical branches. | Compare exact branch and peeled tag commit IDs; verify remote refs after authorized publication. |

## 3. Open technical decisions

- Signing and secrets: Gradle signing properties were renamed to `NEXRITME_RELEASE_*` and GitHub Actions secret references to `NEXRITME_*` in M02 Slice 4 (replacing historical `NEXRHYTHM_*`). The USER will create the new `NEXRITME_*` GitHub secrets before the next release, and release signing remains conditional on those environment variables.
- Backup: source manifest enables `allowBackup` with sample `backup_rules.xml` and `data_extraction_rules.xml` containing no active exclusions. Actual Android backup behavior is not verified; disclosure and policy require review. The source manifest declares INTERNET, REQUEST_INSTALL_PACKAGES and UPDATE_PACKAGES_WITHOUT_USER_ACTION solely for the background self-updater (daily GitHub Releases check behind a kill switch, SHA-256 verification before install, install deferred while practice is running); merged manifest and actual network behavior are not yet verified.
- Signing guard: release signing is conditional on four environment variables; absence does not explicitly fail the build. Fail-closed policy is a candidate correction, not implemented.
- Analyzer: promoted by USER decision on 2026-12-25 and user-facing since 2026-12-28; musical reliability for complex full-mix audio, tempo ambiguity, meter estimation and LIVE microphone accuracy remains pending device validation.
- Tap tempo: IMPLEMENTED in M03 as a popup modal with pure interval-to-BPM calculation in `tempo/TapTempo.kt` (six-interval window, 2,000 ms reset gap, integer rounding and 40–240 clamp) and `TapTempoTest`; awaiting USER validation. Odd-meter grouping remains DEFERRED in document 03.
- NexDroid maintenance and any change outside this repository are separate work, recorded in [CURRENT_HANDOFF.md](../CURRENT_HANDOFF.md) and not performed in M01.

## 4. Existing verification and distribution contracts

The following sections fold the previously standalone release contract into this document. Apply Tools command preflight and explicit native exit-code checks for operational execution; command examples are references, not authorization.

## Build and device contract

### Requirements

You need: a supported JDK 21 toolchain, Android SDK 36.1 with build tools required by the project, Git, and ADB for explicitly targeted NexDroid deployment or physical-device verification. Android Studio is recommended but not required for command-line builds.

### Development Environment

The accepted development environment is the shared [NexDroid](https://github.com/fahmirizrev/NexDroid) Google Play guest on Windows or Ubuntu, with independent OS-local userdata and native toolchains. NexDroid owns environment configuration and startup policy; NexRitme owns its application source, build artifacts, deployment and verification.

| Parameter | Accepted environment |
| --- | --- |
| Android | Android 16 / API 36 |
| System image | Official Google Play x86_64 |
| ABI | x86_64 |
| Global launcher | `nexdroid` |
| Startup policy | Cold Boot |
| Persistent userdata | Preserved |
| Ubuntu build mirror | `~/.local/share/nexdroid/builds/nexrhythm` via `nexdroid build nexrhythm` |

Configuration values describe the accepted NexDroid reference, not a fresh host inspection. Follow canonical NexDroid documentation for environment operations and verify effective values when relevant. Use the canonical OS-local guest; concurrent operation is not validated. Do not restore Quick Boot, remove residual snapshots, wipe guest data or modify shared environment settings without separate authorization. Verify the actual JDK, Gradle wrapper, Android SDK, build tools, emulator and ADB before dependent operations. Preserve declared minimum, target and compile SDK configuration unless separately authorized. The API 36 development guest does not establish compatibility with other Android versions. On Ubuntu execute other authorized wrapper tasks in the synchronized native workspace, not shared Windows build directories.

### Verification Targets

| Verification | Target |
| --- | --- |
| Build and unit tests | Native Windows or Ubuntu workspace |
| Interactive development and UI/UX | NexDroid |
| Audio timing and interaction regression | NexDroid where supported; physical device for hardware-specific audio routing |
| Older Android compatibility | Appropriate supported Android devices |
| Signed release verification | Representative physical devices under the release contract |

Emulator verification does not substitute for untested physical-device behavior, hardware audio routing, Bluetooth, headset controls or supported-version compatibility.

### Repository Root

Run project commands from the root of your NexRitme checkout, the directory containing `README.md` and `nexritme_app/`. In PowerShell, use `git rev-parse --show-toplevel` to identify the root of your current Git checkout.

### Standard Verification

#### Git Diff Validation

```powershell
git diff --check
```

#### Unit Tests

```powershell
.\nexritme_app\gradlew.bat -p nexritme_app test
```

#### Debug APK

```powershell
.\nexritme_app\gradlew.bat -p nexritme_app assembleDebug
```

### Debug APK Location

```text
nexritme_app/app/build/outputs/apk/debug/app-debug.apk
```

### Connected Device

Start or reuse canonical NexDroid using the existing `nexdroid` launcher. Resolve the exact current online ADB transport using `adb devices -l` and verify the AVD identity before any device-specific operation. Require one unique online canonical NexDroid target, boot completion, API 36 and x86_64 support. Reject missing, offline, ambiguous or mismatched targets. Use the explicitly verified transport for every installation, launch and device-specific operation. On Ubuntu use `nexdroid install` with an authorized standalone APK. Before installing, inspect application identity, version metadata, ABI compatibility and signing compatibility with any installed instance. Do not automatically uninstall, clear data or replace a differently signed installation. Launch `com.nexritme.app` on the verified target and record the exact artifact SHA-256, target identity and observed result.

## Privacy contract

### Local-First Design

NexRitme is designed primarily for rhythm practice with bundled local audio assets. Core practice does not require an account, cloud library or network access; the only network use is the optional GitHub update check, which sends no practice data.

### Local Persistence

Trainer state is in-memory Compose state and is not automatically equivalent to persistent history or user data. No application database, preferences store or analytics collection is declared in the inspected source.

### Imported Audio

The Rhythm Analyzer tab decodes a user-selected local audio or video URI through `MediaExtractor` and `MediaCodec`, analyzing immediately on selection; media stays on device. LIVE mode uses the microphone (`RECORD_AUDIO`) for a rolling BPM estimate; audio is not stored or sent.

### User Control

Users can remove NexRitme application data using normal Android application-management controls. Uninstalling removes application-private local data according to Android platform behavior; Android-managed backup or restore may retain or restore eligible data independently, and actual behavior is unverified.

### Documentation Policy

This document describes current NexRitme behavior and must be updated whenever application data handling or network behavior changes.

## Release contract

### Purpose

This contract defines the ongoing release process for NexRitme. Release work must remain conservative, evidence-driven, and limited to the accepted candidate. Do not mix unrelated features or speculative refactors into release cutover or stabilization.

### 1. Freeze the Release Candidate

Before release work begins: freeze the approved source candidate; stop unrelated feature work; confirm the working tree is clean; confirm the target version and release scope; review known limitations and release blockers; confirm the application identity remains `com.nexritme.app`. Any source change after the freeze invalidates affected verification and must be reviewed before the candidate proceeds.

### 2. Verify Versioning

NexRitme uses a semantic-style public version name `MAJOR.MINOR.PATCH[-PRERELEASE]`. The first public beta is `0.1.0-beta`, tagged `v0.1.0-beta` at `bff467b374bcd5c9ba60b1c006ca58e25ad16b2a`. Android `versionName` matches the Git tag without the leading `v`; `versionCode` is an integer and must increase for every published Android build; a release tag must never be reused for different source code. The version in the built artifact, Git tag, changelog and GitHub Release must agree.

#### Mainline development with historical branches

- `main` is the sole active development branch and remains the default branch across version transitions. Development checkpoints are ordinary commits on `main`; no per-version development branches or merge-back workflow are required.
- Before development of a subsequent version proceeds, create a historical branch for the superseded public release from the exact commit resolved by its existing public release tag. Do not use the current `main` HEAD unless it is that exact release commit. Verify the local tag and its remote counterpart before creating the branch.
- Historical branch names use the actual published version without a `v` prefix; release tags use the `v` prefix. Preserve the original `0.1.0-beta` spelling for the historical branch and existing `v0.1.0-beta` tag; later versions follow the same rule.
- Historical branches are archival references. Do not routinely commit to, merge into, move, delete or repurpose them. Any exceptional change requires explicit USER authorization. This policy is a governance convention, not a claim of configured GitHub branch protection.
- Branch creation does not replace tags, GitHub Releases or signed artifacts. Existing release tags and assets remain unchanged. Verify exact ref identity before local branch creation and independently after authorized remote publication. Never overwrite an existing mismatched ref.
- Branch creation and publication require applicable USER authorization. Commit, push, tagging and release acceptance remain separate gates under Tools.

| Version transition | Historical branch | Existing release tag | Active branch |
| --- | --- | --- | --- |
| `0.1.0-beta` to NexRitme development | `0.1.0-beta` | `v0.1.0-beta` | `main` |
| A later release to a subsequent release | `<published-version>` | `v<published-version>` | `main` |

The first row is locked and already published on `origin` at `bff467b374bcd5c9ba60b1c006ca58e25ad16b2a`; the second row is illustrative, not an existing ref.

### 3. Configure Signing Safely

Release APKs must be signed with the FRIZDEV NexRitme release key, preserving the historical signing identity. The keystore must remain outside the repository and be backed up securely. Never commit `.jks` or `.keystore` files, keystore passwords or private signing credentials. The Gradle release build reads `NEXRITME_RELEASE_STORE_FILE`, `NEXRITME_RELEASE_STORE_PASSWORD`, `NEXRITME_RELEASE_KEY_ALIAS` and `NEXRITME_RELEASE_KEY_PASSWORD`, using Gradle's `ORG_GRADLE_PROJECT_` prefix for environment variables (renamed from historical `NEXRHYTHM_RELEASE_*` in M02 Slice 4; release signing remains conditional on these variables). Run production signing tasks with Gradle configuration cache disabled so signing secrets are not persisted in the configuration cache, and clear signing-password environment variables from the active shell after the build.

### 4. GitHub Actions Secrets

The release workflow expects `NEXRITME_KEYSTORE_BASE64`, `NEXRITME_KEYSTORE_PASSWORD`, `NEXRITME_KEY_ALIAS` and `NEXRITME_KEY_PASSWORD` (renamed from historical `NEXRHYTHM_*` in M02 Slice 4; the USER creates the new GitHub secrets before the next release). `NEXRITME_KEYSTORE_BASE64` is the Base64-encoded release keystore; the raw keystore must not be committed to the repository.

### 5. Local Release Verification

Before creating a tag: confirm the working tree is clean; run unit tests; build the signed release APK with the release signing properties; verify the APK signature; confirm `versionName` matches the planned tag; confirm `CHANGELOG.md` contains a section for that version. Expected APK output: `nexritme_app/app/build/outputs/apk/release/app-release.apk`. Release builds should run with configuration cache disabled.

### 6. Tagging and Automated GitHub Release

For a new version, create and push the approved tag only after local signed-artifact verification; do not push the tag early. Pushing a `v*` tag triggers `.github/workflows/android-release.yml`, which verifies that the tag matches Android `versionName`, restores the temporary release keystore from GitHub Actions secrets, runs unit tests, builds the signed release APK, verifies the APK signature, generates a SHA-256 checksum, extracts release notes from the matching `CHANGELOG.md` section, creates the GitHub Release, marks prerelease versions as prereleases, and removes the temporary keystore from the runner. A release is not considered verified until the workflow succeeds and the GitHub Release assets have been inspected.

### 7. Release Gate and Signed Artifact Verification

Run from the repository root:

```powershell
.\nexritme_app\gradlew.bat -p nexritme_app test
.\nexritme_app\gradlew.bat -p nexritme_app assembleDebug
git diff --check
```

Verify the production signing configuration and build the signed release APK with configuration cache disabled:

```powershell
.\nexritme_app\gradlew.bat -p nexritme_app signingReport --no-configuration-cache
.\nexritme_app\gradlew.bat -p nexritme_app assembleRelease --no-configuration-cache
```

A failed check blocks publication until understood and the candidate is verified again. Verify the actual signed release artifact rather than inferring properties from a debug build: package identity, version code and name, production signature and certificate identity, installability on supported Android versions, upgrade behavior from the previous public release, artifact file size and SHA-256 checksum, and representative physical-device runtime behavior covering Basic, My Exercise, Polyrhythm, tempo/time-signature changes, audio routing, theme/splash and About. Record the exact artifact and checksum selected for publication; do not publish an unverified rebuild under the same release evidence.

### 8. Public Documentation, Hygiene and Publication

Before publication: add a factual entry to `CHANGELOG.md`; verify `README.md` requirements and download links; update affected active documents under `docs/`; prepare GitHub Release notes matching the accepted scope; confirm version, tag and artifact names are consistent; ensure notes do not claim unverified behavior. `CHANGELOG.md` is cumulative release history and is read by `.github/workflows/android-release.yml`; update it for every public release without recreating earlier entries. Audit the tracked tree and relevant Git history for API keys, passwords, tokens, keystores, signing configuration, private personal information, local development context, generated output, licensing issues and unexpected files. Confirm `notes/` and `temp/` remain local-only and untracked. A security or privacy concern blocks publication until resolved. Only after release acceptance: verify the final working tree and staged file list; create the approved release commit; create the version tag from the accepted commit; push the commit and tag; publish the GitHub Release; attach the exact approved signed APK and its SHA-256 checksum; verify the public tag, source archive, release notes, APK and checksum; download the published APK and confirm it matches the approved artifact. Do not move or recreate an accepted public tag silently. After publication, test the public download path, verify the published checksum and installation, confirm the latest-release destination, verify README and changelog links, and record any confirmed release issue for stabilization. Stabilization changes must address reproducible regressions, security/privacy issues, compatibility failures or a broken release promise, with proportionate automated, signed-artifact and physical-device verification before any maintenance release.
