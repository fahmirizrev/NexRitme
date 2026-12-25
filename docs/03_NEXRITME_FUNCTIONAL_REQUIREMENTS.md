# NexRitme — Functional Requirements

## 1. Baseline and acceptance

The following requirements consolidate the documented public beta and static source at `0179a7f`. They are candidate regression contracts, not claims of current runtime verification. Detailed edge cases not established by evidence remain TBD and must be inspected before changing the corresponding behavior.

| ID | Requirement | Verification scenario |
| --- | --- | --- |
| FR-TEM-01 | Set tempo in the range 40–240 BPM using ±1 buttons or a slider snapped to 5 BPM steps with haptic feedback. | Exercise both controls and boundaries; check live BPM update while running. |
| FR-SIG-01 | Select time signatures with numerator 2–24 and denominator in 2, 4, 8, 16; treat BPM as quarter-note reference with beat duration `quarter-note duration × 4 / denominator`. | Select representative meters including 7/4, 23/8 and 12/16; compare timing and beat wrap. |
| FR-BAS-01 | Practice a chosen subdivision from 1 to 8 in Basic mode with visual step feedback. | Start, change subdivision within the supported range, stop and reset. |
| FR-BAS-02 | Provide metronome Click or Voice Count with a distinct first-beat accent, and guide Wood, Snare or Syllables with independent enable toggles. | Exercise every metronome and guide combination, including the first-beat accent. |
| FR-EXE-01 | In My Exercise, select any subset of subdivisions 1–8 and configure measures per subdivision. | Toggle selections, adjust measures, inspect generated sequence and start. |
| FR-EXE-02 | Run the selected subdivisions continuously as an ascending pass followed by a descending pass without repeating the peak, looping back to ascending at the lowest selected subdivision; a single selected subdivision repeats indefinitely. | Run multi-subdivision and single-subdivision exercises through turn points and loop boundary. |
| FR-POL-01 | In Polyrhythm, set Layer A and Layer B independently in 2–8 over the shared metronome beat. | Exercise boundary ratios such as 2:2, 3:2, 4:3 and 8:7; inspect timeline rows. |
| FR-POL-02 | Provide Metronome Click, Layer A Wood and Layer B Block with independent enable toggles and an accented metronome beat. | Toggle each layer on and off while running and verify audio/visual state. |
| FR-AUD-01 | Schedule audio through the custom `AudioTrack` engine at 48 kHz using bundled WAV assets, with live option, BPM and tempo updates. | Start playback, toggle sounds, change BPM during playback and verify continuity and clean release. |
| FR-NAV-01 | Switch Basic, My Exercise and Polyrhythm through the navigation drawer, stopping playback and resetting active step on mode change. | Open drawer during playback; select another mode; confirm stop and clean state. |
| FR-ABT-01 | Show an About dialog with the product name, tagline, description, `BuildConfig.VERSION_NAME`, FRIZDEV credit and Kotlin/Jetpack Compose note. | Open About from the drawer and close it. |
| FR-ERR-01 | Handle audio/resource failure without inventing playback progress or leaving `AudioTrack` unreleased. | Exercise disposal and failure fixtures when available; TBD exact failure policy. |

## 2. Proposed and deferred behavior

| ID | Status | Contract |
| --- | --- | --- |
| FR-TEM-02 | IMPLEMENTED IN M03; AWAITING USER VALIDATION | Tap tempo: a Tap trigger in the shared Tempo section opens a Material 3 popup modal and starts a fresh tap session with the count at zero. Taps inside the modal record monotonic timestamps and derive BPM from the average of the last six intervals; the first tap of a session does not change BPM, a gap over 2,000 ms starts a new session, and integer rounding with 40–240 clamping applies the result to the shared BPM state live while the modal is open, including during playback. Closing the modal via Done, outside tap or back keeps the last BPM. `TapTempoTest` covers the pure calculation; device validation is pending USER review. |
| FR-ANA-01 | ACCEPTED | Rhythm Analyzer for imported audio exists in source (`RhythmAnalyzer.kt`, `RhythmAnalyzerActivity.kt`, `RhythmAnalysisEngine`) with a wired activity-result launcher but currently no user-facing entry point. Promotion to a feature was decided by the USER on 2026-12-25, with implementation scheduled for its own post-M02 milestone; it remains hidden until then. |
| FR-MET-01 | DEFERRED | Odd-meter grouping (for example `7/8 = 2+2+3`, `7/8 = 3+2+2`, `11/8 = 3+3+3+2`) is planned separately from basic time-signature support and is not user-facing. |

## 3. Open behavior questions

TBD: exact Voice Count behavior beyond count_16 assets; exact My Exercise controls and bounds for measures per subdivision; long-session timing drift and hot-plug audio routing; audio initialization failure messaging; Rhythm Analyzer musical reliability for complex full-mix audio, tempo ambiguity and meter estimation. Establish reproducible scenarios and compare the protected baseline before changing these contracts.

## 4. Traceability

Use UX identifiers for presentation and TS identifiers for technical constraints. Existing unit tests cover `RhythmAudioTiming`, `RhythmAnalysisEngine` and `TapTempo`; test presence does not establish execution success or complete coverage. Document 05 owns source structure and decomposition proposals.
