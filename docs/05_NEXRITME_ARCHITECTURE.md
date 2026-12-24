# NexRitme — Architecture

## 1. Solution strategy

NexRitme is a single-deployable native Android application with one `ComponentActivity` (`MainActivity`) hosting a Compose UI and one composition-scoped `RhythmAudioEngine`. The current architecture is a modular monolith in a single Kotlin source package; logical responsibilities are expressed as composables and engine methods rather than Gradle modules, services or repositories. The existing runtime contract is protected; any structural refinement requires separate authorization.

## 2. Core flow

```text
MainActivity (SplashScreen, Compose root, Material 3 theme)
  -> TrainerScreen (remembered UI state, TrainerMode, playback LaunchedEffect)
    -> TempoSection / TimeSignatureDropdown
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
| Activity entry | `MainActivity.kt` (`MainActivity`, 2,805 lines at `0179a7f`) | Installs splash screen, enables edge-to-edge, sets `NexRhythmTheme` and hosts `TrainerScreen`. |
| UI state and orchestration | `MainActivity.kt` (`TrainerScreen`, lines 113–1073) | Single owner of `remember`-backed mode, BPM, time signature, subdivision, exercise, polyrhythm, audio-option and playback state; wires `LaunchedEffect` and `DisposableEffect` to the engine. |
| Navigation and About | `MainActivity.kt` (`DrawerTreeItem`, `TrainerHeader`, About dialog) | Drawer selects Basic, My Exercise, Polyrhythm and About; mode change stops playback and resets `activeStep`. |
| Tempo and meter UI | `TempoSection`, `TimeSignatureDropdown` | BPM control and time-signature selection; `TimeSignature` validation lives in `RhythmAudioEngine.kt`. |
| Mode UI | `SubdivisionSection`, `MyExerciseSection`, `PolyrhythmSection`, `PolyrhythmRatioControl`, `PolyrhythmPracticeSection`, `PolyrhythmTimelineRow` | Render mode-specific controls over one shared practice surface. |
| Practice and audio UI | `PracticeSection`, `BeatWaveform`, `PracticeStep`, `AudioControls`, `PolyrhythmAudioControls`, `SoundDropdown` | Render frame-synchronized progress and sound option selection. |
| Playback engine and timing | `RhythmAudioEngine.kt` (`RhythmAudioEngine`, `RhythmAudioTiming`, `TimeSignature`, option/state models) | Owns `AudioTrack`, WAV asset scheduling, live option/BPM updates, release and pure timing calculations. |
| Theme | `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` | Material 3 theme `NexRhythmTheme`; resource names unchanged in M01. |
| Bundled audio | `app/src/main/res/raw/` (32 WAV files) | Click, accent, voice counts 01–16, wood, snare, syllables, polyrhythm layers and note click. |
| Hidden analyzer | `RhythmAnalyzer.kt`, `RhythmAnalyzerActivity.kt`, `RhythmAnalysisEngine` | Imported-audio analysis with an activity-result launcher but no drawer entry; hidden/deferred with fate TBD. |
| Unit tests | `app/src/test/java/com/nexrhythm/app/` | `RhythmAudioTimingTest`, `RhythmAnalysisEngineTest`, `ExampleUnitTest`; instrumentation template `ExampleInstrumentedTest`. |

## 4. State, lifecycle and dependency direction

All trainer state is in-memory Compose `remember` state in `TrainerScreen`; there is no Room, DataStore, SharedPreferences, repository, or network layer. `RhythmAudioEngine` is created once with `remember(context)` using `context.applicationContext` and released through `DisposableEffect.onDispose`. Option, BPM and playback-start updates flow through `LaunchedEffect` into the engine. `MainActivity` owns the Android lifecycle; presentation invokes engine operations and renders canonical playback state. No new runtime, persistence format, service or dependency is authorized by this specification.

## 5. M02 section-decomposition proposal (PROPOSED)

`MainActivity.kt` is 2,805 lines as-is at `0179a7f` and is the single largest source file. Splitting it per section is PROPOSED for M02, not authorized in M01. Candidate boundaries follow existing section composition rather than arbitrary line-count targets:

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

- Rhythm Analyzer: hidden/deferred; fate TBD by USER decision. Do not promote or delete without authorization.
- Fragmentation of state across composables: keep one authoritative owner during any future split; state hoisting design is PROPOSED.
- Tap tempo: PROPOSED in document 03; no architecture commitment is made before acceptance.
- Odd-meter grouping: deferred; separate musical concept.
- Privacy/backup and signing guard: see [document 06](06_NEXRITME_TECHNICAL_SPECIFICATION.md); changes require separate authorization.
