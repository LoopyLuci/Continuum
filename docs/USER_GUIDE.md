# User guide

Continuum is a prototype. Use it for local development and controlled testing,
not as a production remote-access service.

## Requirements

- Stable Rust toolchain for building from source.
- A graphical desktop to run the GUI client.
- The default capture/input path is Windows-oriented. Other platforms and
  optional platform features are not certified.
- Linux builds and CI checks require X11/XCB and XDo development libraries.
  On Debian/Ubuntu, install `libxdo-dev`, `libxcb1-dev`, `libxcb-shm0-dev`,
  and `libxcb-randr0-dev`.

## Local loopback smoke test

Start the server:

```powershell
cargo run --bin continuum-server -- --listen 127.0.0.1:4433
```

Start the client in another terminal:

```powershell
cargo run --bin continuum-client
```

In the GUI, enter `127.0.0.1:4433` as the address and `continuum` as the
pairing code. Both values are for this loopback-only smoke test. The pairing
code is weak by default and the server currently logs it; do not expose this
configuration to another machine or network.

To run the combined application instead:

```powershell
cargo run --bin continuum
```

The combined application starts its server unless `--client-only` is supplied.
The client GUI's address and pairing fields are entered in the application;
do not assume flags accepted by one binary apply to another.

## Server options

The `continuum-server` binary currently accepts the following commonly useful
options:

```text
--listen <IP:PORT>
--pairing-code <CODE>
--config <PATH>
--quality <1-100>
--fps <FPS>
--require-pake
--record-dir <PATH>
--audit-frames <PATH>
--insecure
```

Use `cargo run --bin continuum-server -- --help` for the complete CLI. The
`--insecure` option currently prints a warning but is not consumed by the
transport implementation. Do not rely on it to change encryption behavior;
see [Security](SECURITY.md).

## Configuration

Server and library client configuration is loaded from an explicit `--config`
path, or from the platform config directory at `continuum/server.toml` or
`continuum/client.toml`, with a current-directory fallback to
`continuum-server.toml` or `continuum-client.toml`.

Server CLI values overlay the loaded file; selected environment variables are
applied afterward and can override them:

| Variable | Setting |
| --- | --- |
| `CONTINUUM_PAIRING_CODE` | Pairing code |
| `CONTINUUM_LISTEN_ADDR` | Listen address |
| `CONTINUUM_QUALITY` | JPEG quality |
| `CONTINUUM_FPS` | Target FPS |
| `CONTINUUM_ENCODER` | Encoder selection |

The server config is flat TOML. For example:

```toml
listen_addr = "127.0.0.1:4433"
quality = 85
target_fps = 30
require_pake = true
```

Do not put real secrets in shared config files. The current server logs its
pairing code; see [Security](SECURITY.md).

## Related documentation

- [Troubleshooting](TROUBLESHOOTING.md)
- [Deployment limitations](DEPLOYMENT.md)
- [Known issues](KNOWN_ISSUES.md)
