# Repository instructions

These instructions apply throughout the repository. If a nested `AGENTS.md` is
added later, follow the more-specific instructions for its directory as well.

## Establish facts before changing code or docs

- Treat the Rust source, tests, manifests, and CI workflows as authoritative.
  Crate names, feature flags, protocol structs, and design documents do not by
  themselves prove a feature is integrated or usable.
- Read the affected crate and its tests before changing behavior. Search for
  callers and related implementations before adding another abstraction.
- Keep claims in documentation proportional to evidence. Label code that is
  experimental, a stub, or not connected to the primary binaries.
- Keep `HANDOVER.md`, `PLAN.md`, and `TODO.md` focused on the current state;
  archive old proposals instead of treating them as commitments.

## Workspace and dependency rules

- The workspace root is `Cargo.toml`; crates live under `src/` and
  `vendor/aurora-vnc/`.
- The vendored Aurora crates are workspace members so CI can build without a
  checkout-specific absolute path. Preserve the rationale and constraints in
  `Cargo.toml` and `vendor/aurora-vnc/README.md` when changing that integration.
- Do not add a dependency or change `Cargo.lock` unless the implementation
  requires it. Prefer workspace dependencies where they fit existing patterns.
- The declared Rust edition is 2021 and the workspace declares Rust 1.75 as
  `rust-version`; CI uses stable Rust. Do not imply the minimum version is
  continuously tested unless a corresponding CI job exists.

## Security-sensitive code

- This software can stream screens and inject input. Treat authentication,
  pairing, input, clipboard, file transfer, QMP, VNC, and debug paths as
  security-sensitive.
- Never add real credentials, private keys, access tokens, or pairing codes to
  source, tests, examples, logs, or documentation.
- Avoid logging secrets. Be especially careful with pairing codes and the QMP
  sidecar token; see [HANDOVER.md](HANDOVER.md) and
  [the security notes](docs/SECURITY.md).
- Do not describe a prototype security control as a guarantee. Keep behavior
  and limitations explicit, and update the security documentation when a
  security-relevant flow changes.

## Validation

Run the narrowest relevant check first. CI currently defines:

```text
cargo check --workspace
cargo test --workspace --quiet --tests -- --skip continuum_ai
cargo clippy --workspace --quiet -- -D warnings
cargo fmt -- --check
cargo test --workspace --doc -- --skip continuum_ai
cargo deny check
```

Run Rust formatting after Rust edits with `cargo fmt --all`; verify with
`cargo fmt --all -- --check`. Do not claim checks passed unless they were run
against the changes being reported. The latest known CI results are summarized
in [HANDOVER.md](HANDOVER.md).

## Documentation

- Use relative Markdown links for repository files.
- State platform and test limitations beside setup or feature claims.
- Keep the documentation index in `docs/README.md` current when adding or
  renaming user-facing documents.
- Clearly mark historical specifications and transcripts as non-authoritative.
