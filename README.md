# Continuum

Continuum is an early-stage Rust remote-desktop and QEMU/VNC experimentation
workspace. It is a prototype, not a production-ready remote-access product.
Features and APIs may change, and the repository's current CI is not fully
green.

## What is implemented

- QUIC client/server code for screen streaming, pairing, input, and related
  session messages.
- A GUI client (`continuum-client`) and a combined GUI/server application
  (`continuum`).
- RFB 3.8 server and VNC client components in `continuum-transport`, with
  portable protocol crates vendored under `vendor/aurora-vnc`.
- A loopback WebSocket sidecar for QEMU guests, configured through environment
  variables.

Some workspace crates and feature flags are experimental or not wired into the
main application. In particular, do not infer user-facing support from a crate
or protocol type existing. See [Known Issues](docs/KNOWN_ISSUES.md) and the
[project plan](PLAN.md) before relying on a feature.

## Quick local smoke test

Requirements: a stable Rust toolchain and a graphical desktop for the GUI
client. The default screen-capture/input path is Windows-oriented; other
platforms are not currently certified.

In one terminal, start a loopback-only server:

```powershell
cargo run --bin continuum-server -- --listen 127.0.0.1:4433
```

In another terminal, launch the GUI client:

```powershell
cargo run --bin continuum-client
```

In the client, enter `127.0.0.1:4433` as the address and `continuum` as the
pairing code. This uses the prototype's default pairing code and is suitable
only for a loopback smoke test. Do not expose this setup to a network: the
default code is weak, and the server currently writes its configured pairing
code to its logs.

To build the workspace:

```powershell
cargo build --workspace
```

## Development checks

These are the checks configured by [GitHub Actions](.github/workflows/ci.yml):

```powershell
cargo check --workspace
cargo test --workspace --quiet --tests -- --skip continuum_ai
cargo clippy --workspace --quiet -- -D warnings
cargo fmt -- --check
cargo test --workspace --doc -- --skip continuum_ai
cargo deny check
```

The latest observed CI run is recorded in [HANDOVER.md](HANDOVER.md); check
current Actions results before treating any check as passing.

## Documentation

- [Documentation index](docs/README.md)
- [User guide](docs/USER_GUIDE.md)
- [Developer guide](docs/DEVELOPER_GUIDE.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Transport notes](docs/TRANSPORT.md)
- [Security posture](docs/SECURITY.md)
- [Known issues](docs/KNOWN_ISSUES.md)
- [Contributing](CONTRIBUTING.md)
- [Agent instructions](AGENTS.md)
- [Handover](HANDOVER.md)
- [Plan](PLAN.md) and [TODO](TODO.md)

The older design documents and transcripts are useful historical context, not
proof that a feature exists in the current implementation.
