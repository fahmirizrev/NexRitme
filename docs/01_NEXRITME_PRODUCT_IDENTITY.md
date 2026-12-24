# NexRitme — Product Identity

## 1. Product

NexRitme — Rhythm training, made clear. A focused native Android rhythm-training application for musicians and learners to see, hear, and internalize rhythmic structure clearly. Core practice is offline, local, and does not require an account or network service.

## 2. Identity, provenance and continuity

| Item | Baseline |
| --- | --- |
| Current product name | NexRitme |
| Provenance / former product name | NexRhythm (renamed by explicit USER decision on 2026-12-24) |
| Application ID | `com.nexritme.app` (renamed from historical `com.nexrhythm.app` in M02 Slice 4) |
| Kotlin package | `com.nexritme.app` (renamed from historical `com.nexrhythm.app` in M02 Slice 4) |
| First public beta | `0.1.0-beta` / `v0.1.0-beta` / versionCode 1 at `bff467b374bcd5c9ba60b1c006ca58e25ad16b2a` |
| License | GPL-3.0-only |
| Active application directory | `nexritme_app/` |
| Platform | Android, minSdk 26, targetSdk 36, compile SDK 36.1 |
| Developer | FRIZDEV |

The historical name NexRhythm and former identifiers (`com.nexrhythm.app`, `NEXRHYTHM_RELEASE_*`, and `NEXRHYTHM_*`) are retained as provenance only; active identifiers are `com.nexritme.app`, `NEXRITME_RELEASE_*`, `NEXRITME_*` release secrets, and the NexRitme theme (`NexRitmeTheme`). Installed-app upgrade compatibility from `com.nexrhythm.app` was intentionally dropped by explicit USER decision on 2026-12-25; preserve signing continuity, existing release history, and accepted trainer behavior.

## 3. Reverse branching and development line

`main` is the sole active development line and carries NexRitme forward from `0179a7f275010c195a17265a41941c226e6fe295`. The superseded public beta is preserved on historical branch `0.1.0-beta` at the exact peeled commit of tag `v0.1.0-beta` (`bff467b374bcd5c9ba60b1c006ca58e25ad16b2a`), already present on `origin`. Historical branches are archival references; the existing tag, release, and signed artifacts remain unchanged. The technical rules and verification of this decision live in [document 06](06_NEXRITME_TECHNICAL_SPECIFICATION.md).

## 4. Product direction and technology baseline

NexRitme remains intentionally small and centered on clear rhythm concepts rather than feature expansion. Baseline technology: Kotlin, Jetpack Compose, Material 3, a custom Android `AudioTrack` engine, and native Android media APIs. Retain the native stack unless a separately accepted requirement and evidence justify change. [Document 06](06_NEXRITME_TECHNICAL_SPECIFICATION.md) owns actual version, platform, and release contracts.
