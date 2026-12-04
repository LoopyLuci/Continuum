# Project plan

Continuum is a pre-release prototype. This plan prioritizes making existing
behavior reproducible and accurately documented before expanding the feature
set. It has no release dates or production-readiness commitments.

## Phase 1 - Restore a trustworthy baseline

- Re-run every CI job on the current `main`.
- Diagnose and fix the current failures in formatting, tests, Clippy, doctests,
  and dependency policy.
- Keep the CI matrix aligned with the platforms the project claims to support.
- Record which commands and platforms have actually been verified.

**Exit criteria:** all required CI jobs pass on a recorded commit, or each
remaining failure has a precise issue and is explicitly accepted as a blocker.

## Phase 2 - Reduce security risk

- Stop logging pairing codes and QMP sidecar tokens.
- Define and test the behavior of `--insecure`; remove or implement it rather
  than leaving a security-sensitive option that only prints a warning.
- Ensure example and default configurations cannot be mistaken for production
  credentials.
- Define a working private vulnerability-reporting path.
- Review pairing, PAKE requirements, certificate pinning, session resumption,
  and input authorization as one end-to-end flow.
- Test that unauthenticated clients cannot view or control a host.

**Exit criteria:** security documentation matches tested behavior, secrets do
not appear in normal logs, and the protected flows have focused regression
tests.

## Phase 3 - Validate the primary user workflow

- Confirm the supported host/client platform matrix.
- Run the GUI client and server interactively on the claimed platform.
- Test pairing, SAS display/confirmation, video, input, disconnect, and
  reconnect.
- Document network requirements and the limits of the current identity and
  discovery flow.

**Exit criteria:** a reproducible smoke-test procedure works on each platform
that is advertised as supported.

## Phase 4 - Close feature and documentation gaps

- For each experimental workspace crate, decide whether to integrate it,
  maintain it as a library, or label/defer it.
- Test relay and NAT-traversal behavior before advertising it as a working
  route.
- Implement or remove no-op audio and incomplete file-transfer paths.
- Keep architecture, API, user, security, and deployment documentation tied to
  implemented and tested behavior.

**Exit criteria:** every advertised feature has an owner, a testable acceptance
criterion, and a clear implementation status.

## Phase 5 - Consider release readiness

Only after the earlier phases: define supported versions, release process,
upgrade compatibility, packaging, operational monitoring, and a support policy.
Do not treat the old aspirational documents as approval for a particular
product scope.

## Planning rules

- Priorities and current tasks live in [TODO.md](TODO.md).
- Current implementation facts and the most recent verification state live in
  [HANDOVER.md](HANDOVER.md).
- Historical proposals are indexed in [docs/README.md](docs/README.md).
