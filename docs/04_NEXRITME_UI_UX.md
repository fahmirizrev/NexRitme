# NexRitme — UI/UX

## 1. Baseline

Preserve the released fit-to-screen Compose UI and interaction model. Reference the existing source and [product screenshots](assets/screenshots/) under `docs/assets/`. Screenshots provide visual evidence, not complete interaction contracts. No redesign, terminology replacement or default styling substitution is authorized in M01.

| ID | Surface | Protected contract |
| --- | --- | --- |
| UX-SPL-01 | Splash | Android Core SplashScreen installed in `MainActivity.onCreate` with the branded starting theme. |
| UX-NAV-01 | Bottom bar | Edge-to-edge Basic, Exercise, Polyrhythm, Analyzer tabs with an indicator over the selected label; Analyzer turns red while LIVE listening. |
| UX-HDR-01 | Header | Full-width header: gear opening the Settings modal (Theme dropdown, About), NexRitme title, time-signature dropdown. Six Greek-named themes (Nyx default, Thalassa, Chloris, Helios, Selene, Eos); all modals use the active theme background. |
| UX-TEM-01 | Tempo | Section label, −/BPM/+ row, time-signature dropdown aligned to the right, and 40–240 BPM slider snapped to 5 BPM steps with haptic ticks. |
| UX-BAS-01 | Basic | Subdivision selection 1–8, metronome and guide sound dropdowns, and enable switches. |
| UX-EXE-01 | My Exercise | Two-row grid of subdivision toggles 1–8, measures-per-subdivision control and current sequence progress. |
| UX-POL-01 | Polyrhythm | Layer A and Layer B ratio controls separated by `:`, ratio readout, timeline rows and independent audio toggles. |
| UX-PRC-01 | Practice area | Start/stop control, beat waveform, step indicators and active beat/step highlighting driven by frame-time progress. |
| UX-ABT-01 | About | Dialog with product identity, tagline, version, FRIZDEV credit and Close action. |
| UX-LAY-01 | Layout | Fit-to-screen vertical column inside a `Scaffold` with `enableEdgeToEdge()`, dividers and compact spacing; no independent scroll redesign. |

## 2. Component decomposition

Presentation may be separated into cohesive screen, component, formatting and interaction units without visual or semantic change. Preserve accessibility behavior, touch targets, state restoration, haptics, animations, system bars and orientation handling. Do not infer new UX from source-file boundaries. See [document 05](05_NEXRITME_ARCHITECTURE.md) for the PROPOSED M02 per-section split of `MainActivity.kt`.

## 3. Verification

Use baseline screenshots, source and device observations to compare affected screens and interaction paths. Drawer transitions, playback start/stop, active-step highlighting, tempo changes, haptics and fit-to-screen behavior on different display sizes require targeted verification. Exact spacing, font and color values remain source-owned until extracted for a scoped change. Unobserved device behavior is not considered validated.

## 4. M03 tap tempo presentation (IMPLEMENTED; AWAITING USER VALIDATION)

UX-TEM-02: a compact Tap trigger below the BPM slider inside `TempoSection` opens a Material 3 popup modal following `NexRitmeTheme`, reachable from Basic, My Exercise and Polyrhythm without a new screen or navigation entry. The modal shows a centered circular tap area (1:1 aspect ratio, `CircleShape`, 180 dp) with the "Tap" label in the middle and sized for repeated thumb taps, the live BPM in large type, the running tap count for the current session and a Done button; outside tap and back also dismiss it. Each tap gives circular visual flash feedback and haptics inside the modal, and no tap count row appears on the main screen. UX-TEM-01 remains unchanged.
