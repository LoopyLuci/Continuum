# Rust toolchain policy

The workspace declares Rust edition 2021 and `rust-version = "1.75"`.
GitHub Actions currently installs stable Rust; the minimum declared version is
not continuously tested by the workflow.

Use Rust 2021-compatible syntax and the existing async/runtime patterns. There
is no policy against `async fn main` or other valid Rust 2021 constructs.
Changing the edition or minimum toolchain requires updating workspace metadata,
CI, dependency compatibility, and contributor documentation together.
