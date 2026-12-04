# Architecture

Continuum is a Rust 2021 Cargo workspace. The manifests and call sites are the
source of truth for which crates are integrated; this overview intentionally
separates the primary application from experimental libraries.

## Application entry points

| Package | Role |
| --- | --- |
| `continuum-server` | QUIC host binary; starts the transport server and may start the local QMP WebSocket sidecar. |
| `continuum-client` | egui/eframe GUI client. |
| `continuum` | Combined GUI application; starts the QUIC server unless `--client-only` is selected. |
| `relay-server` | Separate QUIC relay binary. Its end-to-end product workflow is not certified. |
| `continuum-transport` | Main transport implementation, capture/input adapters, protocol handlers, RFB code, and QMP sidecar. |

`continuum-core`, `continuum-security`, and `continuum-observability` provide
shared types, security primitives, and observability code. Other crates in the
workspace are experimental unless their call sites and tests demonstrate a
complete application path.

## Main QUIC path

```text
continuum-client GUI
  -> continuum-transport client
  -> QUIC/TLS (ALPN apq-2)
  -> continuum-transport server
  -> capture + encode

client input / pairing / clipboard / other messages
  -> typed intent or dedicated stream
  -> server-side authorization and handler
```

The transport protocol uses a four-byte big-endian stream-type header. Media
frames carry length-prefixed `FrameSemantics` JSON followed by a
length-prefixed frame payload. See [TRANSPORT.md](TRANSPORT.md) and
`src/continuum-transport/src/types.rs` for the current details.

## QEMU and VNC paths

- `ws_sidecar` exposes a loopback WebSocket endpoint for configured QEMU guests
  through QMP. It is separate from the remote QUIC session.
- `capture_qmp` and `capture_vnc` provide QEMU/VNC capture paths.
- `rfb` contains an RFB 3.8 server implementation. It is library code and must
  not be assumed to start with the regular QUIC server.
- `vendor/aurora-vnc` contains the portable `rfb-proto`, `rfb-tls`, and
  `vnc-client` workspace crates. Their scope and exclusions are described in
  `Cargo.toml` and the vendor README.

## Security boundaries

The QUIC connection uses TLS. Pairing can establish a shared secret for media
encryption; the server can require PAKE with `--require-pake`. The exact
behavior depends on configuration. See [SECURITY.md](SECURITY.md), especially
the current credential-logging risks. Do not infer a production security
guarantee from these mechanisms alone.

The QMP sidecar is a separate local control surface and must remain loopback
only. The RFB server has its own authentication and listener configuration.

## Workspace and checks

Workspace members are listed in the root `Cargo.toml`. CI runs check, tests,
Clippy, formatting, doctests, and `cargo-deny`; the latest known result is
summarized in [HANDOVER.md](../HANDOVER.md).
