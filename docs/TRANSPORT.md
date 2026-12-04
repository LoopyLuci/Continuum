# Transport notes

The wire protocol is under active development. `src/continuum-transport/src`
and its tests are authoritative; this document is a guide, not a stable
protocol specification.

## Main QUIC transport

- QUIC implementation: `quinn` 0.11 with rustls 0.23.
- ALPN: `apq-2`.
- Client and server use self-signed TLS certificates; see [Security](SECURITY.md).
- A bidirectional stream begins with a four-byte big-endian `u32` stream type.

Current IDs are declared by `ApqStreamType` in
`src/continuum-transport/src/types.rs`:

| ID | Name | Current use |
| ---: | --- | --- |
| 1 | Media | Host-to-client frame stream |
| 2 | Intent | Pairing and session messages |
| 3 | Clipboard | Clipboard message handler |
| 4 | FileTransfer | File-transfer message handler |
| 5 | Audio | Optional feature; current server handler is a no-op |
| 6 | Debug | Paired debug tunnel |

The numeric mapping and payloads are not a stability promise. Update code,
tests, and this note together when they change.

## Media frames

The server sends each frame as:

```text
[u32 semantics_length, big-endian]
[FrameSemantics JSON]
[u32 payload_length, big-endian]
[frame payload]
```

The media payload is passed through `E2EEncryptor` when the session has a shared
secret. `FrameSemantics` is defined in `types.rs`. The current capture and
encoding paths should not be assumed to provide a target FPS or hardware codec
without measurement on the target machine.

## Intent messages

Intent streams use the same four-byte type prefix, then a four-byte
big-endian JSON payload length and serialized `IntentMessage`. The server
rejects payloads larger than its configured hard limit. Pairing, input,
heartbeat, monitor selection, and other message variants are defined in
`types.rs`; not every variant implies a complete UI workflow.

## Separate QEMU/VNC transports

- The QMP sidecar is a local WebSocket API, normally on `127.0.0.1:8446`. It
  has its own JSON messages and token authentication.
- The `rfb` module implements an RFB 3.8 server over TCP. It is separate from
  QUIC and has its own VNC authentication and encoding behavior.
- The vendored `vnc-client` crate is used by the VNC capture path. It is not
  the same as the Continuum GUI client.

See the code-level protocol tests under
`src/continuum-transport/tests/` for the executable details.
