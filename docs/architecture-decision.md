# Architecture Decision Record — Runtime and Progress Persistence

**Status:** Proposed for review  
**Date:** 2026-12-02  
**Base:** `main` at `4aa8ea6ef11382a40643bc4252d1d3c4724d7c72`

## Decision 1 — Android learner runtime

**Choose the existing WebView learner experience as the Android runtime for this release line.**

Rationale:
- `MainActivity` currently launches `Aas2WebExperience`; this is the UI actually shipped to Android.
- The learner-facing WebView is also the implementation used to keep Android visually aligned with the Vercel learner experience.
- Replacing it with the currently disconnected Compose screens would be a product/UI rewrite, not a safe review fix.
- Compose screens and tests that are not on the runtime path must not be treated as evidence that the shipped WebView works.

Consequences:
- Keep the WebView learner UI as the single Android learner presentation during this remediation.
- Do not delete Compose code or tests in this first remediation step. Inventory runtime reachability and test coverage first; remove dead code only in a separately reviewed cleanup.
- Add tests for the actual shipped JavaScript/WebView path.

## Decision 2 — Canonical practice-progress store

**Choose Room as the canonical practice-progress store on Android.**

Rationale:
- Room, DAOs, submission services, parent reporting, and learning/review services already exist.
- The current WebView-to-Room integration only exposes a one-time `legacyProgress` read. The learner continues writing practice progress to WebView `localStorage`, so Android can still have divergent records.
- A one-time import is a migration bridge, not ongoing synchronization.

Consequences:
- Implement a native bridge that records each completed practice attempt in Room.
- Make Android WebView progress reads derive from Room; do not keep Android practice progress authoritative in `localStorage`.
- Migrate existing WebView local progress into Room once, with idempotency and duplicate protection, before switching the Android read/write path.
- Keep browser/Vercel preview storage browser-local where no Android bridge exists; this is a platform adapter, not two sources of truth within Android.
- Keep parent assessment definitions and assessment results in their separate assessment store; do not mix assessment outcomes into practice accuracy/mastery.

## Bridge and reliability constraints

- Avoid blocking Room/Flow reads with `runBlocking` on the UI or JavaScript bridge path. Use an asynchronous callback/message contract.
- Validate learner IDs, activity IDs, attempt IDs, timestamps, and answer outcomes at the native boundary.
- Make writes idempotent so WebView retries cannot duplicate attempts.
- Preserve existing Room schema and learner history unless a separately reviewed additive migration is required.
- Keep the WebView security settings restrictive; expose only the minimum bridge methods needed.
- If the native bridge is unavailable (Vercel/browser), use the browser adapter without changing the Android persistence contract.

## Scope order

1. Confirm this ADR and add regression tests for the real WebView path.
2. Close the critical learner-flow defects from the code-review report: missing-unit guard, audio timeout/fallback, parent-gated progress reset, rotation/state restoration, and retry-state correctness.
3. Implement Room-backed Android attempt writes and a safe one-time local-progress migration.
4. Add JavaScript unit/contract tests and CI coverage for the shipped learner bundle.
5. Audit release workflow triggers, Gradle wrapper/toolchain consistency, lint, CSP, and documentation.
6. Only after evidence-based runtime/test coverage, decide whether unused Compose code should be removed or connected.

## Acceptance criteria

- Android learner UI remains visually aligned with the current Vercel learner UI.
- Every completed Android practice question is persisted to Room exactly once.
- Parent progress summaries and learning services read the same Room-backed practice history.
- Existing learner progress survives upgrade from the current release.
- Browser/Vercel preview continues to function without Android APIs.
- Tests exercise the shipped JavaScript/WebView path, not only disconnected Compose components.
- No signing configuration, keystore, release secrets, or production release settings are changed by this ADR.
