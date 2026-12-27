<p align="center">
  <img src="docs/assets/banner.png" alt="NexRitme — Rhythm training, made clear.">
</p>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-native-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-blue">
</p>

## Overview

NexRitme is a focused rhythm-training application for Android, built to help musicians and learners see, hear, and internalize rhythmic structure clearly.

The current product is intentionally small and centered on three training modes:

- **Basic** — manual subdivision practice;
- **My Exercise** — custom continuous subdivision sequences;
- **Polyrhythm** — two pulse layers over the same metronome beat.

## Screenshots

<table>
  <tr>
    <th>Basic</th>
    <th>My Exercise</th>
    <th>Polyrhythm</th>
    <th>Navigation</th>
  </tr>
  <tr>
    <td><img src="docs/assets/screenshots/basic.png" alt="Basic mode" width="220"></td>
    <td><img src="docs/assets/screenshots/my-exercise.png" alt="My Exercise mode" width="220"></td>
    <td><img src="docs/assets/screenshots/polyrhythm.png" alt="Polyrhythm mode" width="220"></td>
    <td><img src="docs/assets/screenshots/drawer.png" alt="NexRitme navigation drawer" width="220"></td>
  </tr>
</table>

## Training Modes

### Basic

Practice subdivisions from **1 to 8** with visual timing feedback and optional audio guidance.

Metronome options:
- Click
- Voice Count

Guide options:
- Wood
- Snare
- Syllables

The metronome supports a distinct first-beat accent.

### My Exercise

Build a continuous exercise from selected subdivisions.

Example:

`1 → 2 → 3 → 4 → 3 → 2 → 1 → ...`

Users can:
- choose any subdivision from 1 to 8;
- configure the number of measures for each subdivision;
- run the selected sequence continuously.

### Polyrhythm

Practice two independent pulse layers over the same metronome beat.

Current ratio range:
- Layer A: **2–8**
- Layer B: **2–8**

Current sound identity:
- Metronome: Click
- Layer A: Wood
- Layer B: Block

Metronome, Layer A, and Layer B can be enabled or disabled independently.

## Time Signature

Supported numerator:

`2–24`

Supported denominator:

`2, 4, 8, 16`

BPM uses the quarter note as the reference unit and supports 40–240.

Beat duration follows:

`beat duration = quarter-note duration × 4 / denominator`

## Product Principles

NexRitme prioritizes:

- accurate rhythm practice;
- clear musical concepts;
- fit-to-screen training UI;
- immediate visual and audio feedback;
- small and maintainable native Android architecture;
- evidence-based promotion of experimental features.

## Technical Stack

- Kotlin
- Jetpack Compose
- Material 3
- Android `AudioTrack`
- Native Android media APIs
- No Navigation Compose
- No third-party audio playback dependency

## Build from Source

The Android application is located in:

`nexritme_app/`

From the repository root:

```powershell
git diff --check
.\nexritme_app\gradlew.bat -p nexritme_app test
.\nexritme_app\gradlew.bat -p nexritme_app assembleDebug
```

To install a debug build on a connected Android device:

```powershell
adb devices
.\nexritme_app\gradlew.bat -p nexritme_app installDebug
adb shell am force-stop com.nexritme.app
adb shell monkey -p com.nexritme.app -c android.intent.category.LAUNCHER 1
```

## Installation

The first release was v1.0.0, mistakenly written v0.1.0-beta in the historical tag and release, which remain unchanged; branch `1.0.0` marks that release commit. The current line on `main` is **2.0.0-dev** (not yet released): new four-tab shell (Basic, Exercise, Polyrhythm, Analyzer), six Greek-named themes (Nyx, Thalassa, Chloris, Helios, Selene, Eos), and a background updater. The application ID is `com.nexritme.app`.

NexRitme can also be built and installed from source using the commands above.

## Experimental / Deferred

### Tap Tempo

Tapping the hero BPM number or TAP TEMPO opens a Material 3 modal dialog with a large tap area, large live BPM readout, running tap count and a Done button. It derives BPM from the last six tap intervals with a 2-second session reset and 40–240 BPM clamping, applied live to the shared BPM state while the dialog is open and preserved when it closes. Opening the dialog starts a fresh tap session.

### Rhythm Analyzer

Analyzer is the fourth bottom-bar tab. SELECT FILE opens the system picker for audio and video; selecting a file analyzes its audio track immediately and shows segments with time range, BPM, meter and confidence, and USE applies the result to the trainer. LIVE listens through the microphone and updates the BPM estimate while listening; its accuracy on device is still pending validation.

### Odd-Meter Grouping (DEFERRED)

Odd-meter grouping is planned as a separate musical concept from time signature.

Examples:

- `7/8 = 2+2+3`
- `7/8 = 3+2+2`
- `7/8 = 2+3+2`
- `11/8 = 3+3+3+2`

It is not currently user-facing.

## Updates

NexRitme updates itself from GitHub Releases: it checks `api.github.com` once a day (with a github.com fallback when the API is rate-limited), downloads the new APK, verifies it against the release SHA-256 checksum, and installs it in the background, deferred while practice is running. A release without a checksum asset is refused.

About → Version → Updates holds one kill switch: turn automatic updates off and NexRitme never checks; Check now runs a manual check.

The update check is the only network use: GitHub sees the device IP address and app version, no account or practice data is sent, and core practice works fully offline.

## Developer

Developed by **FRIZDEV**.

For development and contributions, begin with [AGENTS.md](AGENTS.md) and follow the [engineering guide](GUIDE.md).

## License

Copyright © 2026 FRIZDEV.

NexRitme is licensed under the **GNU General Public License v3.0**.

See [LICENSE](LICENSE) for the full license text.

The sound samples in `nexritme_app/app/src/main/res/raw/` were created or generated by FRIZDEV, not sourced from third parties, and are covered by the same GPL-3.0-only license.
