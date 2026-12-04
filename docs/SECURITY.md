# Security notes

This document describes code observed in the current repository. Continuum is
pre-release software and has not undergone a security audit; these mechanisms
must not be treated as a production security guarantee.

## Current mechanisms

- The main QUIC path uses rustls and TLS with a self-signed server certificate.
  The server persists its certificate/key by default; clients use a
  trust-on-first-use fingerprint verifier.
- Pairing supports PAKE, and the server can require it with
  `--require-pake`. The default configuration does not require PAKE.
- The media path uses the session shared secret with the ratchet-based
  `E2EEncryptor` when pairing establishes that secret.
- The `--insecure` option prints a warning but the transport does not currently
  read the setting. Its name and warning therefore do not describe an effective
  change in transport security.
- The server limits pairing attempts and checks paired state for sensitive
  stream handlers. Review each handler when changing authorization.
- The QMP sidecar is designed to bind to loopback and requires an auth message.
  It is an input-control surface, not a general-purpose network service.
- The RFB server uses a separate VNC authentication flow and listener config;
  it is not the QUIC application's authentication layer.

## Known risks and limitations

- The pairing-code default is `continuum`, which is unsuitable for exposure to
  an untrusted network.
- The `continuum-server` entry point currently logs the configured pairing
  code. The QMP sidecar token is also logged at startup. Treat logs as
  sensitive until these leaks are removed.
- TLS certificate pinning is trust-on-first-use, not a trusted public-CA
  identity system. A first connection still requires an authentic channel or
  independent fingerprint verification.
- The server uses a self-signed certificate and does not request client
  certificates.
- Do not rely on `--insecure` to change transport security; its setting is
  currently unused by the transport.
- Do not assume clipboard, file transfer, audio, relay, or optional hardware
  encoding paths are production-ready; see [Known Issues](KNOWN_ISSUES.md).
- The repository has no verified private vulnerability-reporting contact yet;
  see the root [SECURITY.md](../SECURITY.md).

## Safe handling

- Keep the service on loopback for local experiments. If testing across a LAN,
  use a unique code, restrict the firewall, and stop the server afterward.
- Never share pairing codes, sidecar tokens, private keys, recordings, or
  sensitive logs.
- Verify the paired SAS words if the UI presents them; abort if they differ.
- Report suspected vulnerabilities privately according to the root
  [security policy](../SECURITY.md), not in a public issue.
