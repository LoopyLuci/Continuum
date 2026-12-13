# API and protocol stability

Continuum is pre-release software. The workspace version is currently `0.2.0`;
the repository does not yet publish a supported-version or compatibility
guarantee.

- Public Rust APIs may change between commits.
- Configuration files may change without migration support.
- The QUIC wire protocol uses an ALPN and version field, but that does not
  promise backward compatibility.
- Vendored crate APIs follow the local repository's integration needs and are
  not a separate Continuum compatibility promise.

Update this policy only when the project adopts and tests a concrete release
and deprecation policy.
