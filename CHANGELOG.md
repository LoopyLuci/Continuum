# Changelog

All notable changes to Continuum will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

These are draft notes for unreleased development. Workspace crate manifests
currently declare version `0.2.0`; this file does not establish a release date
or compatibility promise.

## [0.3.0] - Unreleased

### Added
- Standalone relay-server prototype with register/connect messages and
  bidirectional stream forwarding; end-to-end NAT traversal is not certified.
- Clipboard and file transfer stream handlers on the server side, gated by paired session state.
- Resume-token eviction and periodic cleanup on the server to prevent unbounded growth.
- `--require-pake` CLI flag to enforce PAKE-based pairing only.
- Non-Windows capture/input scaffolding:
  - macOS capture via `scrap` + optional `core-graphics`
  - Linux capture via `scrap` + optional `libxdo`
- Workspace-level metadata: `rust-version`, `license`, `repository`.

### Changed
- Workspace metadata standardized across crates via `workspace.package`.
- `continuum-ai` marked deprecated until it is wired into runtime and Windows rustdoc toolchain issue is resolved.

### Fixed
- Client app struct initialization now matches declared fields after feature additions.
- Upgraded the TransferDaemon gRPC client to tonic 0.12 and removed the h2 0.3.27 advisory exception.

## [0.2.0] - 2026-08-28

### Added
- Initial public release candidate with transport, client, server, security, observability, test harness, and CI tooling.
