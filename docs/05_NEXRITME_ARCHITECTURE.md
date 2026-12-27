# NexRitme — Architecture

## 1. Solution strategy

NexRitme is a single-deployable native Android application with one `ComponentActivity` (`MainActivity`) hosting a Compose UI and one composition-scoped `RhythmAudioEngine`. The current architecture is a modular monolith in a single Kotlin source package; logical responsibilities are expressed as composables and engine methods rather than Gradle modules, services or repositories. The existing runtime contract is protected; any structural refinement requires separate authorization.

## 2. Core flow

```text
MainActivity (SplashScreen, Compose root, Material 3 theme)
  -> TrainerScreen (remembered UI state, TrainerMode, playback LaunchedEffect)
    -> TempoSection / TapTempoButton / TimeSignatureDropdown
    -> Basic: SubdivisionSection + AudioControls
    -> My Exercise: MyExerciseSection + AudioControls
    -> Polyrhythm: PolyrhythmSection + PolyrhythmPracticeSection + PolyrhythmAudioControls
    -> PracticeSection / BeatWaveform / PracticeStep
    -> ModalNavigationDrawer / About dialog
  -> RhythmAudioEngine (AudioTrack, 48 kHz, WAV assets, RhythmAudioTiming)
```

This is a conceptual ownership flow, not a literal dependency graph. UI sends configuration and start/stop intents to the engine and observes timing via `RhythmPlaybackState` and frame-time progress; it must not create a second audio playback runtime.

## 3. Building blocks and ownership

| Component | Current source evidence | Contract |
| --- | --- | --- |
| Activity entry | `MainActivity.kt` (thin entry point) | Installs splash screen, enables edge-to-edge, sets `NexRitmeTheme` and hosts `TrainerScreen`. |
| UI state and orchestration | `ui/shell/TrainerScreen.kt` (`TrainerScreen`) | Single owner of `remember`-backed mode, BPM, time signature, subdivision, exercise, polyrhythm, audio-option and playback state; wires `LaunchedEffect` and `DisposableEffect` to the engine. |
| Navigation, settings, themes | `ui/shell/TrainerScreen.kt`, `ui/settings/SettingsDialog.kt`, `ui/drawer/AboutDialog.kt`, `ui/theme/NexThemes.kt` | Bottom bar selects Basic, Exercise, Polyrhythm, Analyzer; gear opens Settings (Theme dropdown, About); mode change stops playback and resets `activeStep`. |
| Tempo and meter UI | `ui/tempo/` (`TempoSection`, `TapTempoButton`, `TimeSignatureDropdown`) | BPM control, tap tempo trigger and popup modal, and time-signature selection; `TimeSignature` validation lives in `audio/RhythmAudioModels.kt` and pure tap calculation in `tempo/TapTempo.kt`. |
| Mode UI | `ui/basic/`, `ui/exercise/`, `ui/polyrhythm/` | Render mode-specific controls over one shared practice surface. |
| Practice and audio UI | `ui/practice/`, `ui/audio/` | Render frame-synchronized progress and sound option selection. |
| Playback engine and timing | `audio/` (`RhythmAudioEngine.kt`, `RhythmAudioModels.kt`, `RhythmAudioTiming.kt`, `SampleBank.kt`, `syllablesFor.kt`) | Owns `AudioTrack`, WAV asset scheduling, live option/BPM updates, release and pure timing calculations. |
| Theme | `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` | Material 3 theme `NexRitmeTheme`. |
| Bundled audio | `app/src/main/res/raw/` (32 WAV files) | Click, accent, voice counts 01–16, wood, snare, syllables, polyrhythm layers and note click. |
| Analyzer | `RhythmAnalyzer.kt`, `RhythmAnalysisEngine`, `ui/analyzer/AnalyzerSection.kt` | Fourth tab: system picker audio/video analyzed immediately, LIVE microphone estimate; accuracy pending device validation. |
| Unit tests | `app/src/test/java/com/nexritme/app/` | `RhythmAudioTimingTest`, `RhythmAnalysisEngineTest`, `TapTempoTest`. |

## 4. State, lifecycle and dependency direction

All trainer state is in-memory Compose `remember` state in `TrainerScreen`; there is no Room, DataStore, SharedPreferences, repository, or network layer. `RhythmAudioEngine` is created once with `remember(context)` using `context.applicationContext` and released through `DisposableEffect.onDispose`. Option, BPM and playback-start updates flow through `LaunchedEffect` into the engine. `MainActivity` owns the Android lifecycle; presentation invokes engine operations and renders canonical playback state. No new runtime, persistence format, service or dependency is authorized by this specification.

## 5. M02 section-decomposition (IMPLEMENTED in M02 Slices 2–3)

Historically at M01 baseline `0179a7f`, `MainActivity.kt` was a single monolithic file (superseded by M02). M02 Slices 2 and 3 extracted section composables into `ui/` (`ui/shell/TrainerScreen.kt` as sole state owner, `MainActivity.kt` as thin entry point) and audio components into `audio/` (`RhythmAudioEngine.kt`, `RhythmAudioModels.kt`, `RhythmAudioTiming.kt`, `SampleBank.kt`, `syllablesFor.kt`). The historical baseline section boundaries below are preserved for provenance:

| Source section | Observed line span | Candidate responsibility |
| --- | --- | --- |
| `MainActivity`, `TrainerMode`, `TrainerScreen` | 83–1073 | Activity shell, remembered state, playback orchestration, screen composition |
| About dialog and `DrawerTreeItem` | 587–672, 1076–1149 | About dialog and drawer row presentation |
| `TrainerHeader`, `TempoSection`, `TimeSignatureDropdown` | 1151–1630 | Header, tempo and meter controls |
| `SubdivisionSection`, `MyExerciseSection` | 1633–1935 | Basic and My Exercise configuration |
| `PolyrhythmSection`, `PolyrhythmRatioControl`, `PolyrhythmPracticeSection`, `PolyrhythmTimelineRow` | 1938–2257 | Polyrhythm configuration and timeline |
| `PracticeSection`, `BeatWaveform`, `PracticeStep` | 2260–2517 | Shared practice visualization |
| `PolyrhythmAudioControls`, `AudioControls`, `AudioControlGroup`, `SoundDropdown`, `SectionLabel`, `syllablesFor` | 2520–2795 | Audio option controls and shared helpers |

Inspect direct/transitive callers, state ownership, visibility, imports and tests before each extraction. Keep changes independently reviewable and behavior-preserving; file size is a signal, not a numerical success criterion.

## 6. Architecture concerns and decisions

- Rhythm Analyzer: promoted by USER decision on 2026-12-25 and wired as the fourth tab on 2026-12-28; LIVE accuracy and musical reliability remain pending device validation.
- Fragmentation of state across composables: keep one authoritative owner during any future split; state hoisting design is PROPOSED.
- Tap tempo: IMPLEMENTED in M03; `tempo/TapTempo.kt` holds pure interval-to-BPM calculation, `ui/tempo/TapTempoButton.kt` renders the Tap trigger and Material 3 popup modal with local dialog visibility and flash feedback, and `TrainerScreen` owns the tap session state, resets it when the modal opens and applies the result to its single BPM state. Awaiting USER validation; no second BPM state or playback runtime was introduced.
- Odd-meter grouping: deferred; separate musical concept.
- Privacy/backup and signing guard: see [document 06](06_NEXRITME_TECHNICAL_SPECIFICATION.md); changes require separate authorization.
