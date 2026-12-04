# Deployment notes

Continuum is not currently documented or verified as a production service.
Use these steps only for controlled development and testing.

## Build

```powershell
cargo build --release --bin continuum-server --bin continuum-client
```

Binary locations depend on the target platform and build profile; Cargo writes
them under `target/`.

## Local test

Keep the server on loopback and use the local smoke-test steps in the
[User Guide](USER_GUIDE.md). The default pairing code is weak, and the server
logs the configured code.

## LAN experiments

`continuum-server` defaults to listening on `0.0.0.0:4433`, which binds all
IPv4 interfaces. Before using a non-loopback address:

- set a unique pairing code;
- restrict UDP access to known peers with host/network firewall rules;
- use PAKE mode (`--require-pake`) where supported by both ends;
- do not enable `--insecure`;
- treat server logs and recordings as sensitive;
- stop the service after testing.

These precautions do not make the prototype production-ready.

## Services and containers

The repository includes service and Docker artifacts, but this guide does not
certify them as secure, supported deployment methods. Verify each artifact
against the current CLI and platform before use. There is no supported
Kubernetes, Windows-service, systemd, or container deployment contract.

## QMP sidecar

The QMP WebSocket sidecar is a separate local control surface for configured
QEMU guests. Keep it loopback-only. It currently logs its generated or
configured token; do not treat logs as safe to share.

See [Security](SECURITY.md) and [Known Issues](KNOWN_ISSUES.md).
