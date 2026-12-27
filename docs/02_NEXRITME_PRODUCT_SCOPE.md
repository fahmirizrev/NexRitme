# NexRitme — Product Scope

## 1. Protected capabilities

| Domain | Included baseline |
| --- | --- |
| Tempo and meter | BPM 40–240 with slider and ±1 controls; time signature numerator 2–24 and denominators 2, 4, 8, 16; quarter-note BPM reference |
| Basic | Manual subdivision practice 1–8; metronome Click or Voice Count; guide Wood, Snare or Syllables; distinct first-beat accent |
| My Exercise | Continuous ascending-then-descending sequence of selected subdivisions 1–8 with configurable measures per subdivision |
| Polyrhythm | Two independent pulse layers (2–8 each) over one shared metronome beat; Metronome Click, Layer A Wood, Layer B Block; independent layer toggles |
| Feedback | Frame-synchronized visual beat/step progress and audio playback through the custom `AudioTrack` engine |
| Navigation and identity | Bottom bar with Basic, Exercise, Polyrhythm and Analyzer tabs; Settings modal with Theme dropdown and About dialog (`BuildConfig.VERSION_NAME`, FRIZDEV identity); branded splash and launcher icon |

These are baseline capabilities evidenced by release documentation and static source at `0179a7f`. Device-specific behavior and edge cases remain subject to verification.

## 2. Included M01 work

Rebrand documentation and repository presentation from NexRhythm to NexRitme, align root and numbered documentation to Tools v4.1 and the NexPlay 00–06 structure, move public assets and community files, fold the release process into document 06, rename the application directory to `nexritme_app/` with path updates, and record continuation state in the root handoff. Application behavior remains unchanged.

## 3. Exclusions

Application behavior changes; package, Kotlin namespace, and `applicationId` changes; signing property or secret renames; tap tempo implementation; promotion of Rhythm Analyzer; odd-meter grouping; navigation or appearance redesign; architectural or state-management rewrites; dependency upgrades; historical branch, tag, or release rewriting; and unapproved commit or publication are outside M01.

## 4. Acceptance boundary

Functional behavior belongs to document 03, presentation to 04, architecture to 05 and technical contracts to 06. Distinguish protected behavior from a known defect; do not preserve a defect by silently declaring it a requirement. A defect correction requires evidence, expected behavior and USER authorization. No proposed or TBD item authorizes source implementation by itself.

## 5. M03 addition (IMPLEMENTED; AWAITING USER VALIDATION)

Tap tempo is implemented in M03 as a Tap trigger in the shared Tempo section that opens a Material 3 popup modal with a large tap area, live BPM readout, running tap count and Done action. It derives BPM from the last six tap intervals with a 2-second session reset and 40–240 BPM clamping, and applies the result live to the single BPM state in Basic, My Exercise and Polyrhythm while the modal is open, keeping the last BPM after dismissal and starting a fresh session each time the modal opens. The M01 exclusion in section 3 remains historical; USER validation of the M03 implementation is pending.
