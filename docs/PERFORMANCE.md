# Performance work

Performance is workload- and platform-dependent. The repository does not
publish verified latency, throughput, or quality targets.

## Existing workflow

The [performance workflow](../.github/workflows/performance.yml) builds and
runs the `flamegraph_test` example and runs `cargo bloat` for
`continuum-transport`. Check the workflow for the current tool and invocation
details.

## Local profiling

```powershell
cargo build --release -p continuum-transport --example flamegraph_test
```

Generate a flamegraph on Linux:
```powershell
cargo flamegraph --release -p continuum-transport --example flamegraph_test --output flamegraph.svg
```
This requires `perf` and permission to sample the process. For other platforms,
use an appropriate profiler to capture a representative workload. Record the
OS, hardware, feature flags, workload, and build profile with any result. Do
not compare numbers from different environments as if they were a project
guarantee.

## Before claiming an optimization

- Measure before and after with the same workload and configuration.
- Include capture, encode, transport, and render costs where possible.
- Check that image quality and correctness remain acceptable.
- Keep performance claims out of user documentation until they are
  reproducible.

## Binary size

Install cargo-bloat:
```powershell
cargo install cargo-bloat --locked
```

Analyze binary size:
```powershell
cargo bloat --release -p continuum-transport --example flamegraph_test --crates
```

## Benchmarks

```powershell
cargo bench -p continuum-transport
```

Potential future benchmarks:
- Frame encode/decode throughput
- Network throughput with QUIC
- Memory allocation per frame
- Start-up time
