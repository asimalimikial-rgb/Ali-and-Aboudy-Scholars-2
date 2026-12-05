# Architecture Decision Record — Runtime and Progress Persistence

**Status:** Accepted  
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
- Make Android WebView progress reads derive from Room. A best-effort `localStorage` mirror may be retained for diagnostics only; it is never the active v3 source of truth or a guaranteed recovery copy.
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

1. Close the critical learner-flow defects from the code-review report and add regression coverage for the real WebView path.
2. Implement Room-backed Android attempt writes and a safe one-time local-progress migration.
3. Add JavaScript unit/contract tests and CI coverage for the shipped learner bundle.
4. Audit release workflow triggers, Gradle wrapper/toolchain consistency, lint, CSP, and documentation.
5. Only after evidence-based runtime/test coverage, decide whether unused Compose code should be removed or connected.

## Implementation status — 2 December 2026

The first implementation slice is now present on the review branch:

- Room schema v3 adds `legacy_progress_snapshots` and the `isFinalAttempt` marker. Migration 2→3 is additive; historical attempts are retained. Room schema v4 adds a durable `resetGeneration` counter, independent of import timestamps, and migration 3→4 is additive with a zero baseline.
- `WebPracticeProgressService` validates the learner and activity against the bundled learner library, validates the selected option, and records attempts with an idempotency key.
- The old WebView progress snapshot is imported once into Room. The snapshot records existing Room attempt IDs so the same history is not counted twice; internally generated baseline IDs are not subject to the external legacy-input size limit.
- Android's JavaScript bridge uses asynchronous IO callbacks for sync, answer submission and reset. Room remains authoritative; a best-effort localStorage mirror is retained for diagnostics and a separately prepared recovery build, not as a supported rollback to the already-released v2 binary.
- First incorrect selections are stored as intermediate retries; only the completed answer increments the completed-question counters.
- Reset is parent-gated in the WebView and the native bridge independently requires Android device-credential authentication through the system Keyguard before showing its final destructive confirmation. Devices without a secure screen lock fail closed and cannot reset until one is configured. This is device-owner authentication, not a separate per-parent identity; the user must keep the device credential private from children. Reset removes only scored practice rows (`isCorrect IS NOT NULL`); adult-observed guided-task notes (`isCorrect IS NULL`) and parent assessment records are preserved. The reset snapshot, incremented Room-backed `resetGeneration`, and scored-WebView-attempt deletion are committed in one Room transaction. Every answer carries the generation captured by the synchronized learner session, and Room compares it atomically with attempt insertion. A callback from a prior generation is rejected even if it reaches the native bridge after reset; WebView retry state is discarded when a reset completes.
- No downgrade migration is registered. In particular, v3→2 cannot preserve the v3 snapshot/final-attempt metadata, and v4→3 cannot preserve the durable reset-generation fence. Downgrades from schema v3 or v4 are intentionally unsupported; recovery must use a forward-fix release. The WebView mirrors the Room summary to the legacy browser key on a best-effort diagnostic basis only. If browser storage is unavailable before first migration, synchronization fails explicitly instead of importing an empty record.
- Android and Vercel learner JavaScript are kept byte-for-byte aligned. The native bridge is restricted to the local appassets origin, and the learner shell has a restrictive CSP plus Vercel response security headers.
- The signed production release workflow is manual-only. Signing secrets, keystore, certificate fingerprint, package ID and app version were not changed.

The source-validation workflow covers the JS/bridge contract, including CSP rejection of `unsafe-inline`, and the Android CI workflow includes lint, Room schema export checks, JVM tests, debug compilation and API 35 instrumentation. All CI checks must pass before merging. Physical-device acceptance remains a separate prerequisite for the eventual production APK/release; it is intentionally deferred in this phase.

## Acceptance criteria

- Android learner UI remains visually aligned with the current Vercel learner UI.
- Every completed Android practice question is persisted to Room exactly once.
- Parent progress summaries and learning services read the same Room-backed practice history.
- Existing learner progress survives additive upgrades from schema v3 to v4. Downgrade from schema v4 to v3 or v2 is intentionally unsupported because older schemas cannot preserve the reset-generation fence, snapshot and final-attempt semantics. Use a forward-fix release; the browser mirror is best-effort diagnostics and is not a recovery guarantee.
- Browser/Vercel preview continues to function without Android APIs.
- Tests exercise the shipped JavaScript/WebView path, not only disconnected Compose components.
- No signing configuration, keystore, release secrets, or production release settings are changed by this ADR.
