# Handover

Last reviewed: 2026-12-03

## Current repository state

- The checked-out branch is `main`, at `c9d7d6621419910fbd842e7216bf4fc6c7b5ceb2`
  (`Make aurora-vnc part of this repository, and make CI able to build it`).
- The workspace contains the Continuum application crates and three vendored
  Aurora crates: `rfb-proto`, `rfb-tls`, and `vnc-client`.
- The vendored crates are part of the workspace. Do not restore dependencies on
  machine-specific paths.
- `continuum-server` and `continuum-client` are separate binaries;
  `continuum` is the combined GUI/server application.
- `continuum-transport` contains the main QUIC path, plus RFB, QMP, and sidecar
  code. The existence of those modules does not mean every path is launched by
  the default application.

## Verification baseline

The latest CI run found for `main` is
[run 38162610603](https://github.com/LoopyLuci/Continuum/actions/runs/38162610603),
for this commit on 2026-10-11. `cargo check --workspace` passed. The Test,
Clippy, Format, Doctest, and Audit jobs failed. No newer run was found during
this review. Re-run the workflow and diagnose each failure before describing
the branch as green.

No GUI smoke test or full CI run was performed as part of this documentation
work.

## Important implementation cautions

- `ServerConfig` defaults the pairing code to `continuum`. The server entry
  point also logs the configured pairing code at startup. Do not expose a
  server using this default to an untrusted network; removing secret logging is
  a high-priority follow-up.
- The QMP sidecar binds to loopback and authenticates a local WebSocket client,
  but the server currently logs its sidecar token. Avoid treating logs as
  secret-free until this is addressed.
- QUIC uses TLS and the transport code includes PAKE/X25519-derived media
  encryption. `--require-pake` is available on the server. Review the actual
  pairing configuration and trust behavior before making broader security
  claims.
- The `--insecure` setting currently produces a warning in the binaries but is
  not read by the transport implementation. Do not rely on it to disable or
  otherwise change encryption behavior.
- The `audio` feature's server handler is currently a no-op. File-transfer,
  relay, ICE, mobile, AI, enterprise, and plugin crates require feature-by-
  feature verification before being presented as supported product features.
- The RFB server has its own VNC authentication and loopback-oriented defaults.
  It is distinct from the QUIC application server.

## Recommended next actions

1. Re-run and repair the failing CI jobs; start with formatting and inspect the
   full logs for Test, Clippy, Doctest, and Audit.
2. Remove secret values from startup logs and define a real private
   vulnerability-reporting contact.
3. Verify the supported Windows GUI flow against a real server in an
   interactive desktop session; record exact steps and limitations.
4. Audit feature claims against integration tests and either wire up,
   explicitly mark, or defer incomplete paths.
5. Keep the active task list in [TODO.md](TODO.md) and sequencing in
   [PLAN.md](PLAN.md).

## Starting commands

```powershell
cargo check --workspace
cargo test --workspace --quiet --tests -- --skip continuum_ai
cargo clippy --workspace --quiet -- -D warnings
cargo fmt -- --check
cargo test --workspace --doc -- --skip continuum_ai
cargo deny check
```
