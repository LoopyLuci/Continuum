# Active work

This list contains follow-up work grounded in the current repository. Feature
ideas and sequencing belong in [PLAN.md](PLAN.md); the verified baseline and
handoff notes belong in [HANDOVER.md](HANDOVER.md).

## P0 - Before calling the repository healthy

- [ ] Re-run CI on current `main` and fix or explicitly triage the failing
  Test, Clippy, Format, Doctest, and Audit jobs.
- [ ] Remove pairing-code and QMP sidecar-token values from startup logs.
- [ ] Implement or remove the `--insecure` option; currently it warns but the
  transport does not consume the setting.
- [ ] Configure a usable private vulnerability-reporting path and remove
  placeholder contact details.
- [ ] Complete an interactive Windows client/server smoke test and record the
  exact verified steps.

## P1 - Establish honest feature boundaries

- [ ] Add integration tests for pairing, SAS handling, authorization, media
  encryption, reconnect/resume, and disconnect cleanup.
- [ ] Verify file transfer and relay/NAT paths end to end; correct or disable
  paths that are incomplete.
- [ ] Decide whether the audio handler remains experimental or is completed;
  the current server handler is a no-op.
- [ ] Record tested OS/toolchain support and check the declared Rust 1.75
  minimum in CI.

## P2 - Maintainability

- [ ] Review experimental workspace crates and label, integrate, or defer each.
- [ ] Replace or clearly mark aspirational API, pairing, and implementation
  documents so they cannot be mistaken for current behavior.
- [ ] Add a lightweight check for broken local documentation links.
