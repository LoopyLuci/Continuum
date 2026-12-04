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

Use a profiler appropriate to the target platform to capture a representative
workload. Record the OS, hardware, feature flags, workload, and build profile
with any result. Do not compare numbers from different environments as if they
were a project guarantee.

## Before claiming an optimization

- Measure before and after with the same workload and configuration.
- Include capture, encode, transport, and render costs where possible.
- Check that image quality and correctness remain acceptable.
- Keep performance claims out of user documentation until they are
  reproducible.
