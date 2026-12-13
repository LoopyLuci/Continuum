# Known issues and support boundaries

This list reflects source inspection and the latest CI result found during the
2026-12-03 documentation review. It is not a complete bug tracker.

## Build and CI

The latest recorded `main` workflow run is
[38162610603](https://github.com/LoopyLuci/Continuum/actions/runs/38162610603)
on commit `c9d7d66`. The workspace check passed; Test, Clippy, Format, Doctest,
and Audit failed. No newer run was found. Re-run the workflow before using
these results as a current status.

## Security

- The server's default pairing code is `continuum`.
- The server logs its configured pairing code at startup.
- The QMP sidecar token is logged at startup.
- The `--insecure` setting currently warns but is not consumed by the
  transport, so its effective behavior does not match the warning/option name.
- TLS uses self-signed certificates and TOFU pinning; this is not a CA-backed
  server identity system.
- The project has not published a verified private vulnerability-reporting
  contact. See [SECURITY.md](../SECURITY.md).

## Feature completeness

- The `audio` feature's server handler is currently a no-op.
- The server's file-transfer handlers and protocol types exist, but the full
  user workflow and security properties need end-to-end verification.
- Relay, ICE/NAT traversal, mobile, AI, enterprise, and plugin crates are not
  evidence of complete application-level support.
- Hardware encoder feature flags and platform-specific capture/input paths
  need real hardware/OS validation.
- The RFB server is separate library functionality and is not automatically
  started by `continuum-server`.
- The QMP sidecar is a local WebSocket control path and is not the main QUIC
  remote-desktop session.

## Platform and runtime verification

- Windows is the platform used by the main CI check/test/lint/format jobs, but
  CI success alone does not verify interactive capture, input, or GUI behavior.
- macOS and Linux support is not certified.
- An interactive desktop end-to-end smoke test is still needed and is tracked
  in [TODO.md](../TODO.md).
