# Security policy

Continuum is pre-release software and has not undergone a security audit. Do
not rely on it to protect sensitive remote access.

## Reporting a vulnerability

Do not post exploit details in a public issue or pull request. Use GitHub's
private vulnerability reporting for this repository if the feature is enabled:

<https://github.com/LoopyLuci/Continuum/security/advisories/new>

If private reporting is unavailable, contact the repository maintainers
privately through GitHub and ask for a secure reporting channel before sending
technical details. This repository does not currently publish a verified
security email address or response-time commitment.

Maintainers should enable private vulnerability reporting or publish a
monitored security contact before presenting the project as supported.

## Current security limitations

- The default pairing code is `continuum`; it is not suitable for network
  exposure.
- The server currently logs the configured pairing code. The QMP sidecar
  token is also logged at startup.
- TLS uses self-signed certificates and trust-on-first-use fingerprint
  pinning. This is not a public-CA identity system.
- The server does not request client certificates.
- The `--insecure` setting currently prints a warning but is not consumed by
  the transport implementation; do not rely on it to change encryption
  behavior.
- The project has not established supported release versions or a security
  patch policy.

See [docs/SECURITY.md](docs/SECURITY.md) for implementation notes and
[docs/KNOWN_ISSUES.md](docs/KNOWN_ISSUES.md) for incomplete paths.
