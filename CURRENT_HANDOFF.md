# NexRitme — Current Handoff

## Current direction

The USER decided on 2026-12-24 to rebrand NexRhythm to NexRitme and to align this repository's documentation structure with NexPlay's numbered docs 00–06 and clean root template. M01 is a documentation, provenance and repository-structure milestone; application behavior is unchanged. Universal authority is `fahmirizrev/Tools` v4.1 at `d03e41ced8f42f5ca0ea4786c6a4cdd936685fc5`. Structural reference is NexPlay numbered docs 00–06. Source baseline is `main` at `0179a7f275010c195a17265a41941c226e6fe295`, clean at start of work.

## Branching and versioning decision (LOCKED)

Reverse branching is already complete and published on `origin`: historical branch `0.1.0-beta` and tag `v0.1.0-beta` point to the exact peeled commit `bff467b374bcd5c9ba60b1c006ca58e25ad16b2a`. `main` is the sole active development branch and carries NexRitme forward from `0179a7f`. Do not move, delete or rewrite the historical branch, tag, existing GitHub Release or signed v0.1.0-beta artifacts. See [document 06](docs/06_NEXRITME_TECHNICAL_SPECIFICATION.md#2-verify-versioning) for the technical contract.

## M01 slice sequence

| Slice | Scope | Status |
| --- | --- | --- |
| Slice 1 | Write docs 00–06, README, GUIDE, AGENTS and root CURRENT_HANDOFF in English, Tools v4.1 style; document baseline honestly | ACCEPTED by USER 2026-12-24 |
| Slice 2 | `git mv assets/` to `docs/assets/` with icon foreground renamed to `nexritme`; move CONTRIBUTING/SECURITY/CODE_OF_CONDUCT to `.github/`; fold RELEASING.md into docs 06 and delete it; add unreleased rebrand entry to `docs/CHANGELOG.md`; update `.gitignore` (`/temp/`, `/docs/history/`); create local `temp/` and `docs/history/`; update name references in `.github/` | ACCEPTED by USER 2026-12-24 |
| Slice 3 | `git mv nexrhythm_kotlin` to `nexritme_app`; update all path references (workflows, `.gitignore`, docs); verify `test` and `assembleDebug` and report exact results | ACCEPTED by USER 2026-12-24; GRADLE TEST PASS (26 tasks, 26 executed), GRADLE ASSEMBLEDEBUG PASS (38 tasks, 18 executed), debug APK produced. |

Work stops and reports a concise diff after each slice for USER validation. No commit or push without an explicit closeout instruction from the USER.

## M02 slice sequence (complete; slices 1–5 closed out)

M02 is the behavior-preserving split milestone approved by the USER on 2026-12-24. Slices 1–2 were inspected, fixed (excess-import cleanup and handoff repair) and accepted by the USER on 2026-12-24, then closed out on explicit USER instruction. Verification at closeout: clean `test` + `assembleDebug` + `lintDebug` PASS with 54/54 tasks executed; device runtime was not run. Owning-document synchronization remains Slice 5. Slice 3 was executed by the HOST agent, reviewer-inspected and accepted by the USER on 2026-12-25, then closed out on explicit USER instruction; verification was clean `test` + `assembleDebug` + `lintDebug` PASS with 54/54 tasks executed, device runtime not run. Slice 4 passed the USER decision gate on 2026-12-25: package and `applicationId` renamed to `com.nexritme.app` (no upgrade continuity from `com.nexrhythm.app`, accepted by the USER), theme and internal identifiers renamed to NexRitme including user-visible text, signing properties and workflow secret references renamed to `NEXRITME_*` (the USER creates the new GitHub secrets himself before the next release), and the Rhythm Analyzer is promoted to a feature with implementation as its own milestone after M02, staying hidden until then. Slice 4 was executed by the HOST agent with two reviewer correction rounds, reviewer-inspected, verified with clean `test` + `assembleDebug` + `lintDebug` PASS at 54/54 tasks executed and debug APK `applicationId` proven as `com.nexritme.app`, accepted by the USER on 2026-12-25, then closed out on explicit USER instruction; device runtime was not run. The Tools v4.2 synchronization in `AGENTS.md`/`GUIDE.md` is kept in this slice by USER decision; remaining document inconsistency is Slice 5 work. Slice 5 (document and handoff synchronization) was executed by the HOST agent with two reviewer correction rounds, reviewer-inspected against a stale-fact grep audit, accepted by the USER on 2026-12-25, then closed out on explicit USER instruction. M02 is complete.

| Slice | Scope | Status |
| --- | --- | --- |
| Slice 1 | Update `app_name` in `strings.xml` to NexRitme, `rootProject.name` to NexRitme, `versionName` to `0.2.0-dev` (`versionCode` remains 1); delete ExampleUnitTest/ExampleInstrumentedTest templates | ACCEPTED by USER 2026-12-24 |
| Slice 2 | Split `MainActivity.kt` per section into `ui/` (`TrainerScreen` as sole state owner, `MainActivity` reduced to entry point) | ACCEPTED by USER 2026-12-24 |
| Slice 3 | Split `RhythmAudioEngine.kt` into `audio/`; move `syllablesFor` to the audio side so the engine no longer imports from `ui.audio` | ACCEPTED by USER 2026-12-25 |
| Slice 4 | USER decision gate: package/`applicationId`, theme rename, signing properties/secrets, Rhythm Analyzer fate | ACCEPTED by USER 2026-12-25 |
| Slice 5 | Synchronize docs and this handoff | ACCEPTED by USER 2026-12-25 |

## Protected baseline and declared status

- Released modes: Basic, My Exercise, Polyrhythm; BPM 40–240; time signature numerator 2–24 with denominators 2, 4, 8, 16; custom `AudioTrack` engine with 32 bundled WAV assets.
- `MainActivity.kt` is 2,805 lines as-is at `0179a7f`; splitting it per section is PROPOSED for M02, not authorized in M01.
- Tap tempo is IMPLEMENTED in M03 as a Material 3 popup modal (`tempo/TapTempo.kt` pure calculation, `ui/tempo/TapTempoButton.kt` Tap trigger and modal, `TrainerScreen` tap session state and live shared BPM wiring), accepted by the USER on 2026-12-25 after reviewer inspection, clean verification and NexDroid runtime validation of the popup modal with perfect-circle tap area.
- Rhythm Analyzer (`RhythmAnalyzer.kt`, `RhythmAnalyzerActivity.kt`) is promoted to a feature by USER decision on 2026-12-25, with implementation in its own milestone after M02; it remains hidden until then.
- Odd-meter grouping remains deferred and is separate from basic time-signature support.
- No application source, audio behavior, timing, UI, dependencies, signing configuration, tag or release was changed by M01 Slice 1.

## Leftovers and out-of-scope items

- Package, Kotlin namespace and `applicationId` remain `com.nexrhythm.app` in M01 for installed-app upgrade continuity; changing them requires separate authorization.
- Gradle signing properties `NEXRHYTHM_RELEASE_*` and GitHub Actions secrets `NEXRHYTHM_*` are deliberately unchanged in M01 and are recorded as signing leftovers; renaming requires separate authorization and CI secret migration.
- Theme name `NexRitmeTheme`, launcher resource names and internal identifiers remain unchanged in M01; theme name was renamed in M02.
- Updating the external NexDroid project outside this repository is noted here but not performed in M01.
- Display name in `strings.xml` and Gradle `rootProject.name` now say NexRitme (M02 Slice 1, accepted 2026-12-24); package/`applicationId` rename remains a separate USER decision at the M02 Slice 4 gate.
- The ignored local `notes/CURRENT_HANDOFF.md` is superseded by this root handoff; its historical evidence is preserved locally and is not active instruction.

## Evidence and verification

M01 was implemented in three USER-validated slices on 2026-12-24 and closed out the same day on explicit USER instruction. Slice 1 changed documentation only. Slice 3 verification after the directory rename: GRADLE TEST PASS (26 tasks, 26 executed) and GRADLE ASSEMBLEDEBUG PASS (38 tasks, 18 executed), debug APK produced under `nexritme_app/app/build/outputs/apk/debug/`. All application files moved as pure renames with zero content diff; application behavior is unchanged. Lint and device runtime were not run in M01.

## M03 implementation (ACCEPTED by USER 2026-12-25)

M03 tap tempo was implemented from clean `main` at `64736e6` and left uncommitted for reviewer inspection. A Tap trigger in the Tempo section opens a Material 3 popup modal with a large labeled tap area, large live BPM readout, running tap count, Done button and outside-tap/back dismissal; opening it resets the tap session to zero. `TrainerScreen` owns the tap session state built from monotonic `SystemClock.uptimeMillis()` timestamps, uses a six-interval average window, a 2,000 ms session reset gap, integer rounding and 40–240 BPM clamping, and writes the result into its single BPM state so playback continues live without stop or restart and the last BPM remains after dismissal. `TapTempoTest` covers stable taps, window average, gap reset, lower/upper clamping and the first tap with no BPM change. Reviewer inspection confirmed scope and wiring; clean `test` + `assembleDebug` + `lintDebug` PASS with 54/54 tasks executed; the USER runtime-validated the modal in NexDroid (perfect-circle tap area by USER decision) and accepted M03 on 2026-12-25, then authorized closeout.

## Continuation

M02 is complete: Slices 1–5 are accepted by the USER and closed out. M03 tap tempo is accepted by the USER and closed out. Sound-sample provenance was recorded in the README License section on 2026-12-27 (samples created or generated by FRIZDEV, GPL-3.0-only), accepted and closed out by the USER on 2026-12-27. A Maglev-style self-updater was implemented on 2026-12-27 by USER decision (daily GitHub check that can be turned off, Tell me / download-on-Wi-Fi-then-ask / auto-install modes, SHA-256 verification, github.com fallback), closed out by the USER on 2026-12-27; phone runtime validation of the install chain remains pending. About dialog restyled 2026-12-27 on the NexPlay baseline by USER decision: custom dialog surface, logo header, divider-separated info rows; Version chevron opens the Updates modal (segmented Tell me / Wi-Fi first / Auto, daily check, Check now), Developed by chevron opens the Support modal (Saweria, Trakteer, Ko-fi, all fhmrzrv), License chevron opens the bundled GPL-3.0 text. A first build crashed on open because the header used the adaptive-icon mipmap as an image; fixed with a drawable logo copy. Typography then matched 1:1 to NexPlay (Manrope, headlineSmall 22sp, titleMedium 15sp, bodyLarge 13sp) scoped to About and its modals only by USER decision, the rest of the app keeps its own type; validated by the USER on device before closeout. Next in queue after M03: the dedicated Rhythm Analyzer promotion milestone, and M04 for the next release.
