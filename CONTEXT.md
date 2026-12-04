# Project context

Continuum is an early-stage Rust workspace for remote desktop and QEMU/VNC
experimentation. Its aspirational specifications are not an accurate feature
list for the current code.

## Start here

1. [README.md](README.md) - project status and local smoke test.
2. [docs/README.md](docs/README.md) - current documentation index and archive
   notes.
3. [HANDOVER.md](HANDOVER.md) - checked-out baseline, CI status, and cautions.
4. [AGENTS.md](AGENTS.md) - repository instructions for code and documentation
   changes.
5. [PLAN.md](PLAN.md) and [TODO.md](TODO.md) - sequencing and active work.

The authoritative project structure is the root `Cargo.toml` workspace and the
crate manifests. The primary QUIC server/client path is in
`src/continuum-transport`; the GUI binaries are under `src/continuum-client`
and `src/continuum`. The `continuum-security`, AI, ICE, mobile, enterprise, and
other crates must be checked for actual call sites before describing them as
integrated product features.

`docs/IMPLEMENTATION_PLAN.md`, `docs/PAIRING_SYSTEM.md`, `docs/API.md`,
`docs/COMPARISON.md`, `docs/Continuum.txt`, and `docs/Chat.txt` contain
historical design material, drafts, or transcripts. They are not
implementation specifications.
