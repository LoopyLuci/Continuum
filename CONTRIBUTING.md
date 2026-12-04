# Contributing

Thanks for contributing. Continuum is an early-stage prototype, so please
confirm current implementation and test coverage rather than relying on
aspirational design documents.

## Before making a change

1. Read [AGENTS.md](AGENTS.md), [HANDOVER.md](HANDOVER.md), and the affected
   crate's `Cargo.toml`.
2. Check callers and tests for the behavior you plan to change.
3. Keep changes scoped, document user-visible or security-relevant behavior,
   and avoid adding credentials or other sensitive values.

## Build and checks

Install a stable Rust toolchain. The workspace declares edition 2021 and
`rust-version = "1.75"`; CI currently uses stable Rust, so the declared minimum
is not a substitute for an MSRV CI result.

```powershell
cargo check --workspace
cargo test --workspace --quiet --tests -- --skip continuum_ai
cargo clippy --workspace --quiet -- -D warnings
cargo fmt --all -- --check
cargo test --workspace --doc -- --skip continuum_ai
cargo deny check
```

Run the narrowest relevant test while iterating, then run the checks that cover
your change. The latest known CI results are in [HANDOVER.md](HANDOVER.md);
do not assume the baseline is green.

## Pull requests

- Explain the behavior change and its motivation.
- List the tests and tools actually run, including failures or skipped checks.
- Update relevant user, security, architecture, and troubleshooting docs.
- Do not claim support for a feature or platform based only on compiling a
  crate.
- Do not include real pairing codes, keys, tokens, or private user data.

## Security issues

Do not report suspected vulnerabilities in a public issue. See
[SECURITY.md](SECURITY.md) for the current reporting guidance.

## License

The repository is MIT-licensed. Contributions are submitted under the
repository's [LICENSE](LICENSE).
