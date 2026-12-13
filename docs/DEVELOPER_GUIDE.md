# Developer guide

Read [AGENTS.md](../AGENTS.md) for repository-wide contribution instructions,
[HANDOVER.md](../HANDOVER.md) for the current verification state, and
[ARCHITECTURE.md](ARCHITECTURE.md) before changing a cross-crate flow.

## Workspace layout

- `src/continuum-core`: shared domain types and errors.
- `src/continuum-transport`: QUIC server/client, stream types, capture,
  encoding, input, TLS, QMP, RFB, recording, and sidecar code.
- `src/continuum-server`: server binary entry point.
- `src/continuum-client`: GUI client and network worker.
- `src/continuum`: combined GUI/server binary.
- `src/continuum-security`: pairing and cryptographic primitives used by
  transport flows.
- `src/continuum-observability`: metrics, audit, and health components.
- `vendor/aurora-vnc`: portable vendored protocol/TLS/client crates.
- Other workspace crates are experimental unless verified as integrated.

## Build and validate

```powershell
cargo check --workspace
cargo test -p continuum-transport
cargo fmt --all -- --check
cargo clippy --workspace --all-targets -- -D warnings
```

The CI workflow is authoritative for required checks. It also runs workspace
tests, doctests, and `cargo deny check`; see [the workflow](../.github/workflows/ci.yml)
and [HANDOVER.md](../HANDOVER.md). Current CI is not known to be green.

## Change workflow

1. Identify the owning crate and inspect its manifest, public types, callers,
   tests, and feature gates.
2. Keep transport wire changes versioned and update the code-level protocol
   tests and [TRANSPORT.md](TRANSPORT.md).
3. Add focused tests for new behavior and failure cases.
4. Update docs only to describe behavior implemented and exercised by the
   application path.
5. Run relevant checks and report exact commands and outcomes.

## Feature integration

Adding a crate or public type does not integrate a feature. For any proposed
user-facing capability, verify the full path:

1. configuration and entry point,
2. client/server message or API flow,
3. authorization and error behavior,
4. platform-specific implementation,
5. integration test,
6. user and security documentation.

Hardware encoder features and optional platform features require real platform
validation; a feature flag or type name is not evidence that the hardware path
is implemented.

## Vendored crates

The Aurora protocol crates are vendored so workspace builds do not depend on a
machine-specific checkout. Keep their origin, scope, platform exclusions, and
local modifications documented in `Cargo.toml` and
`vendor/aurora-vnc/README.md`. Do not replace these paths with absolute local
paths.
