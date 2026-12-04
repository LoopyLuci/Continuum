# Troubleshooting

## Build or check failures

Start with the exact failing command and toolchain:

```powershell
rustc --version
cargo --version
cargo check --workspace
```

The latest known CI run is described in [HANDOVER.md](../HANDOVER.md). Check
the current GitHub Actions run before assuming a failure is already fixed.

## Client cannot connect

- Confirm the server is running and bound to the address the client is using.
- For a local test, use `127.0.0.1:4433`.
- For a LAN test, check host firewalls and UDP reachability on the configured
  server port.
- Confirm both sides use the same pairing code.
- If the client reports a certificate fingerprint change, stop and verify the
  server identity out-of-band before clearing or replacing the stored pin.

## Pairing fails

- Check the server's pairing configuration.
- If `--require-pake` is enabled, use a client built with the corresponding
  PAKE flow.
- Do not use the default `continuum` code beyond a loopback smoke test.
- If SAS words are shown, compare them out-of-band and disconnect if they do
  not match.

## No frames or input

- Screen capture and input injection depend on the host OS and permissions.
  Windows is the main CI platform; other platforms are not certified.
- Check server logs for capture, encoder, or input initialization errors.
- The RFB server, QMP sidecar, and primary QUIC stream are separate paths;
  verify which one the client is actually using.
- Audio is not currently implemented by the server handler.

## Logging and sensitive data

Use `RUST_LOG=debug` for additional tracing during a local test. Do not share
logs without reviewing them: the server currently logs its pairing code and
the sidecar logs its token.

## Reporting a reproducible defect

Include the OS, Rust/Cargo versions, exact commands, sanitized logs, and
minimal reproduction steps. Do not include pairing codes, sidecar tokens,
private keys, or recordings containing sensitive data. For suspected security
issues, follow the private process in [SECURITY.md](../SECURITY.md).
