# TransferDaemon integration

Continuum's **Files & Messages** panel uses TransferDaemon for device-to-device
messaging and file transfer. The integration is a local gRPC client; TransferDaemon
remains the owner of peer identities, contacts, encrypted sessions, delivery, and
received-file storage.

## Requirements

- Run the TransferDaemon service on the same machine as Continuum. Its default
  local endpoint is `http://127.0.0.1:50051`.
- The service must have an identity and contacts configured. You can create an
  identity in the Continuum panel, or restore/manage contacts in TransferDaemon.
- Add each peer by its TransferDaemon public key. Verify its TransferDaemon safety
  number using the TransferDaemon app before treating that contact as trusted.
- Received files are saved by TransferDaemon under
  `<local-data>/transferdaemon/downloads`. `TRANSFERD_DATA_DIR` and
  `TRANSFERD_DOWNLOADS_DIR` can override those paths.

The gRPC auth token is read using TransferDaemon's token resolution
(`TRANSFERD_TOKEN`, then its local token file). Continuum fails closed if the token
is missing or malformed. Configure a non-default loopback port with
`CONTINUUM_TRANSFERD_ENDPOINT`, for example `http://127.0.0.1:50052`. The endpoint
must use plain HTTP on a literal loopback IP; remote hosts, DNS names, and TLS
endpoints are not accepted. This keeps the bearer token on the local machine and
prevents the desktop UI from sending it to a remote service.

If TransferDaemon is unavailable or authentication fails, the panel shows the
connection error and allows retrying. The current gRPC API has no version
negotiation method; an incompatible daemon reports its gRPC status on the first
unsupported request. Update Continuum and TransferDaemon together rather than
falling back to the disabled direct file-transfer route.

## Identity and protocol boundary

Continuum remote-desktop pairing and TransferDaemon contacts are separate trust
systems. Continuum does not convert its pairing code, machine ID, or session
permissions into a TransferDaemon identity or contact. Messages and files are
sent through TransferDaemon's authenticated local API and then delivered by its
own encrypted peer transport.

the old Continuum QUIC file-chunk receiver was not a safe or complete transfer
implementation. Direct file requests and chunks on that route now return an
explicit disabled error; its public `send_file` helper is disabled and fails
closed. The remote-desktop session remains independent from TransferDaemon file
and message permissions.

The current TransferDaemon `SendFile` gRPC API reads files into memory and caps
them at 200 MiB. Continuum enforces the same limit before submitting a transfer.
TransferDaemon can retain the source path while an offline transfer is queued so
it can resume delivery after a restart.
The panel displays TransferDaemon's reported active lanes and transfer rate, but
actual throughput depends on the available peer paths and hardware.

## Dependency pin

Continuum uses the generated `transferd-api` crate pinned to TransferDaemon
commit `6fbcc077a830ec4a6d2dcd5409d74cfd4accc20d`, which uses tonic 0.12 and
prost 0.13. The dependency graph uses the patched h2 0.4 series; the prior
RUSTSEC-2026-0258 exception is no longer needed. Keep this dependency on an
immutable reviewed commit rather than a moving branch; update the pin when a
newer TransferDaemon API is intentionally adopted.
