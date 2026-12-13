# Continuum Mobile (Android) v1.0.0 — Milestone 1

A Kotlin/Android client that mirrors the Continuum desktop GUI (`continuum-client`
+ `continuum-ui`) onto mobile, with Clean Architecture (Compose + Koin + Ed25519
pairing + encrypted prefs).

## Desktop GUI features -> mobile mapping
- Connection/pairing wizard (wizard.rs/connection.rs) -> Remote "Pair & connect" (host:port + pairing code; `continuum://pair` deep link)
- Remote screen rendering (rendering.rs) + input injection (input.rs) -> Remote screen (simulated transport M1; real QUIC = follow-on)
- Clipboard sync (clipboard.rs) -> Remote screen input/clipboard surface
- Address book (continuum-ui address_book.rs) -> Address Book tab (status Online/Offline/Away/Busy, add/remove)
- Connection history (continuum-ui history.rs) -> History tab (direction/duration/bytes + totals)
- Settings (settings.rs / continuum-ui settings.rs) -> Settings tab (General/Video/Security; Network status)
- Ed25519 pairing tokens + Android Keystore-encrypted prefs (per kotlin-android-app SKILL)

## Build
- Gradle 8.11.1, AGP 8.2.2, Kotlin 1.9.22, Compose BOM 2024.01.00, minSdk 26, targetSdk 34.
- Unit tests: 5 passing (address book, history totals, settings defaults, simulated transport, Ed25519 sign/verify roundtrip).

## Verified on device
- Nokia 7.2 (N0AA002607K22200158): signed release APK installed, launched, main screen renders, no crash.

## Note
Milestone 1 uses a simulated transport adapter; the real QUIC/APQ streaming
transport is the follow-on phase (wired via the Transport interface).

SHA-256: 07014da56c415c4b84defaa0e4c1a430f6ad8034f4fcff05df03a334826912ab
