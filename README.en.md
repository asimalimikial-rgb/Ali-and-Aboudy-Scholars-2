# Ali & Aboudy Scholars 2

An independent, offline-first learning product for two separate learner pathways. The Android host is Kotlin-based; the active learner UI runs in WebView to preserve visual parity with the Vercel companion experience:

- **Ali** — KG2
- **Aboudy** — Grade 2

The app uses a shared learning engine while keeping each learner's subjects, activities, attempts, progress, and recommendations isolated.

## Current status — 18 December 2026

- **Canonical branch:** `main` is the source of truth for the Android app, web companion and content.
- **Latest merged release work:** [PR #31](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/31) was merged on 18 December 2026. It prepares Android v0.3.5, hardens signed-release validation, and refreshes the release and permission documentation.
- **Android CI:** [PR run #50275152765](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50275152765) passed JVM tests, Android lint, Debug and AndroidTest compilation, Room schema checks, and API 35 emulator instrumentation.
- **Content validation:** [main run #50276020107](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50276020107) passed on the merge commit.
- **Latest production release:** [v0.3.5](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/tag/v0.3.5), versionCode 9, application ID `com.asimalimikial.aas2`.
- **[Download the production-signed v0.3.5 APK](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.5/Ali-Aboudy-Scholars-2-v0.3.5.apk)** — 60,133,167 bytes.
- **APK SHA-256:** `cc868410e21e0589e39c29ee00288a99fabf14cab40ade1e47f1e1252acc0fa3` (GitHub release asset digest).
- **Signed production release workflow:** [run #50276173073](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50276173073) completed successfully. It verified the production certificate fingerprint and the APK's package/version metadata before publishing.
- **Production web app:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app).
- **Permission audit:** the current app declares no Android permissions. See the [Android permission audit](docs/android-permissions-audit-v0.3.5.md).
- **Physical-device acceptance:** Force Stop progress-restoration and learner-isolation checks remain pending on a real phone. CI and emulator success do not establish that this manual acceptance test has passed.

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:fdc2ea6c87a80587205478edae0848265c21186fc4b8276b63e4bda2ce9078fc -->

### Recovering a failed production release

If the publish step fails after it logs that it created the production tag, the workflow leaves the tag in place. A retry will reject the existing tag.

1. Pause other publishing for this version and coordinate with anyone who can publish it. Check the failed run's tag creation log for its run attempt, tag, and commit SHA. Confirm the current remote tag still points to that SHA and that the tag is still the one created by that run. A matching SHA alone does not prove ownership. If ownership is unclear or the tag claim itself failed, leave the tag alone.
2. Using an account that can see drafts, check GitHub Releases for the exact tag, including draft releases, and inspect any attached assets. If a draft or published release exists, leave the tag and assets in place and have the release maintainer reconcile the existing release. If you cannot verify release state, stop.
3. Only when the tag is confirmed to belong to that failed run and no release exists, have an authorized release maintainer recheck both conditions immediately before removing just the orphaned tag. Then rerun the signed release workflow for the same source commit and verify the signed APK is attached. If either condition changes, stop cleanup.

### Current learning and feature snapshot

<!-- /coderabbit-ai-generated:v1 -->

- Seven core books plus the original My World Discovery companion path.
- KG2: 139 activities, 103 explicitly mapped to books, 36 additional activities.
- Grade 2: 367 activities, 249 explicitly mapped to books, 118 additional activities.
- All 352 explicitly mapped activity IDs resolve to runtime packs and book/lesson mappings.
- Offline English audio: 2,976 OGG clips across 496 activities, prompt/options/correct/incorrect feedback, 70% playback speed.
- Learning Coach: repeated mistakes → due reviews → unseen skills → lowest-accuracy non-mastered skills.
- Learning Studio: explicitly tagged Phonics Studio, per-learner Word Collector, Sound Safari, Word Builder and Number Trail quiz modes.
- Parent Dashboard includes Error Notebook for unresolved review items.
- Parent assessment manager stores results separately from ordinary practice; a single score does not declare mastery.
- Spaced-review intervals remain experimental and require educational calibration.

## Web catalogue correction — merged to main, 29 November 2026

PR [#13](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/13) was squash-merged into `main`. Merge commit: [`8a4a9c5`](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/commit/8a4a9c5fc142f88558a7616a8bda65bbca89c55c). The production Vercel deployment is **READY** at [https://aas2-web.vercel.app](https://aas2-web.vercel.app) for this exact commit; deployment record: [Vercel](https://vercel.com/mikial/aas2-web/CcGuWtHWcBcmGtHQJ9xXKeXXVMq5).

The merged correction fixes learner lookup, book-to-subject placement, explicit book/lesson activity mapping, media URL and offline-cache handling, and the two-attempt question flow with learner-scoped needs-review tracking. Content Validation [#207](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46281710644) passed on the merge commit.

Current web-catalogue mapped activity counts (not legacy candidate totals):

| Learner | Book / path | Mapped activities |
| --- | --- | ---: |
| Ali · KG2 | Hop, Skip and Jump Senior KG | 46 |
| Ali · KG2 | Maths Xpress Senior KG | 41 |
| Ali · KG2 | My World Discovery companion path | 16 |
| Aboudy · Grade 2 | English World Level 2 | 52 |
| Aboudy · Grade 2 | Mathematics Level 2A | 24 |
| Aboudy · Grade 2 | Mathematics Level 2B | 24 |
| Aboudy · Grade 2 | Macmillan Science Level 2 | 134 |
| Aboudy · Grade 2 | Maths Xpress Book 2 | 15 |

The mapping validator confirms that every book's activity IDs match the unique IDs attached to its lessons and that each activity belongs to the correct learner. Candidate/extra-practice pools remain separate from approved mapped lessons. GitHub Content Validation #204 passed; browser and physical-device acceptance remain outstanding. Parent-controlled assessment creation/editing is implemented in merged [PR #17](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/17); [issue #14](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/issues/14) is closed. Definitions/results are browser-local only, without cross-device sync.

### Current learning-content and feature snapshot — 29 November 2026

- **Canonical main:** PR [#11](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/11) was squash-merged on 29 November 2026. Merge commit: [`7403876`](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/commit/7403876c735897a802304faefe0b2d011dbe25d1).
- **Learning scope:** seven core books plus the original AAS2 My World Discovery companion path; 56 units and 95 lessons across Ali/KG2 and Aboudy/Grade 2.
- **Scored question bank:** 506 activities (496 English and 10 Arabic): 139 KG2 and 367 Grade 2.
- **Lesson mapping:** 249 Grade 2 activities mapped across English World, Mathematics 2A/2B, Maths Xpress Book 2 and Science Level 2; three additional KG2 measurement activities are mapped to Maths Xpress Senior KG Unit 5.
- **Science:** 134 activities across five Grade 2 units and 21 lessons. Science Units 3–5 are integrated but remain subject to independent science and pedagogy review.
- **Non-scored guided activities:** eight tasks (six in Hop, Skip and Jump; two in My World Discovery). Completion and optional adult observations are stored per learner and do not affect question accuracy or the scored review queue.
- **Offline English media:** 2,976 OGG clips for 496 English activities at 70% playback speed; 496 question illustrations (452 SVG and 44 PNG). Media manifests and file hashes are checked by the validation workflow.
- **Learning flow:** two attempts per scored question; after two incorrect answers the correct answer is shown. The Parent Dashboard tracks questions needing review independently for each learner.
- **Production website:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app) — Vercel deployment is READY for merge commit `7403876`.
- **Remaining rollout checks:** independent teacher review of lesson alignment and science content, plus physical-device acceptance of Android audio/visual behaviour and Force Stop persistence, remain important before broad rollout to children. These checks are distinct from the successful automated CI and emulator suite.

Active product-development phase. `main` remains the canonical published branch. The Android learner presentation currently runs in WebView, aligned with the Vercel learner app. Room is the canonical Android practice-progress store; browser localStorage is used only by the browser/Vercel adapter. `foundation/slice-0-android` is retained as a working/history branch and is not the primary branch.

**Build policy:** Debug previews for personal device testing are allowed only after Android CI validation. The production signing workflow is manual-only; signing secrets, keystore and certificate fingerprint are preserved.

### Previous Android debug preview — 5 December 2026

- **Source commit:** [fc6f7e1](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/commit/fc6f7e176b38a136cb49c21b3ff6638ac6d55334), after PRs #29 and #30 were merged.
- **App version:** 0.3.4 (versionCode 8); application ID: `com.asimalimikial.aas2`.
- **[Download v0.3.4 Preview 1 APK](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.4-preview.1/Ali-Aboudy-Scholars-0.3.4-preview.1.apk)**.
- **APK size:** 64,176,378 bytes.
- **SHA-256:** `0eb2644f77094d913d47bb44821cc27a4c4f68e66efa50a88d039a2756485b46`.
- **[Official checksum file](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.4-preview.1/Ali-Aboudy-Scholars-0.3.4-preview.1.apk.sha256)**.
- **[Preview publishing workflow #47501674200](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501674200)** · **[Android CI #47501196553](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501196553)**.
- This is an installable **debug preview for personal device testing**, not a production-signed release. Emulator and CI success do not replace physical-device acceptance.

### Required physical-device acceptance — Force Stop persistence

Before accepting a production release on a real Android phone:

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:25f0d1da9904410562c520466a0108d7a5ac595ecc99e281e709eefaf359dad4 -->

1. On a real Android phone, open both learners' dashboards and record the **Answered**, **Accuracy**, and **Unique activities** values. Select one learner, complete a practice question, and wait for the dashboard to show the saved progress. Record the updated values and which option you chose.
2. Use Android Settings → Apps → Ali & Aboudy Scholars 2 → **Force stop**. Swiping the app out of Recent Apps does not perform this check.
3. Relaunch the app and select the same learner. Check that the saved values match without answering another question, then verify the other learner's values did not change. The WebView restores progress totals; it does not reopen the previous question or show the selected option.
4. On a debuggable build from the same source, repeat the test on a physical phone running API 26 or later. In Android Studio's **App Inspection → Database Inspector**, open `scholars-learning.db` and save the query results below **before answering**. Choose the correct option on the first try so there is no intentional retry row. Once the app confirms the answer was saved, run the query again. There must be exactly one new row, for the learner and activity you tested, with all prior rows unchanged. Use its `activityId` in the [bundled learning library](app/src/main/assets/learner/data/learning-library.json) to confirm `selectedOptionId` matches the option you chose. Force Stop, relaunch, and reconnect the inspector. Before answering again, run the query a third time and verify it matches the post-save results exactly, including the new row and no further rows for either learner.
5. Repeat for the other learner. Confirm that completing their answer changes only their own progress and attempt rows.

```sql
SELECT *
FROM learning_attempts
WHERE contentPackId = 'web-learning-library'
ORDER BY learnerId, createdAtEpochMillis DESC, attemptId;
```

<!-- /coderabbit-ai-generated:v1 -->

This is a required physical-device acceptance test; passing CI or emulator tests alone does not mean it has been completed.


### Previous published Android preview release — 27 November 2026

- **Canonical source:** `main`, commit [`e131343`](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/commit/e131343b0cee968938ce5c4e458e3c600b6ebf7d).
- **Production learning website:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app).
- **App name:** Ali & Aboudy Scholar.
- **Application ID:** `com.asimalimikial.aas2`.
- **Version:** `0.1.1` (versionCode `2`), tag `v0.1.1-preview.1`.
- **[Download Ali-Aboudy-Scholar-0.1.1-preview.1.apk](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.1.1-preview.1/Ali-Aboudy-Scholar-0.1.1-preview.1.apk)**.
- **[Download SHA-256 checksum](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.1.1-preview.1/Ali-Aboudy-Scholar-0.1.1-preview.1.apk.sha256)**.
- **APK size:** 40,791,344 bytes.
- **SHA-256:** `102b56070a71c1b7bda3679b785608df2a9fd666286d4f65f2e3456107655b98`.
- **[GitHub Release](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/tag/v0.1.1-preview.1)** · **[Android CI #466](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46028598464)** · **[Release workflow #1](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46029253803)**.
- This is an installable **debug pre-release for personal device testing**, not a production-signed release. Production signing configuration is unchanged.

### Previous Android pre-release (historical) — 27 November 2026

- **GitHub Release:** [v0.1.0-preview.457.1](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/tag/v0.1.0-preview.457.1)
- **APK asset:** `Ali-Aboudy-Scholars-2-v0.1.0-preview.457.1.apk` (40,767,819 bytes; about 38.9 MiB).
- **App version:** 0.1.0 (versionCode 1); **package ID:** `com.asimalimikial.aas2`.
- **SHA-256:** `e76731a8ac5f2edb8e862cdba845f587a4d029a8e7655b89dab02108aa83867a`.
- **Release source:** `foundation/slice-0-android`, commit `a4a5dc216eb7afee1b4b379e3ce7281e0abe92ca`.
- Android CI [#457](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46013091450) passed JVM tests, Debug/AndroidTest compilation, Room schema v1/v2 verification and temporary APK artifact handoff. API 35 emulator instrumentation passed in PR validation [#450](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46008491095).
- This is a **debug pre-release for personal device testing**, not a production-signed release. Physical-device acceptance and visual/audio QA on the target handset remain open. The repository and this pre-release are publicly accessible through the linked GitHub Release.

### Historical execution update — 24 November 2026

- The seven-book catalog is in `content/catalog/seven-book-catalog.json`; SMILE remains outside scope. The current coverage plan is `docs/seven-book-coverage-plan-v0.3.md`. Seven cover references and their ISBN/source notes are indexed in `docs/reference-book-covers-v0.1.md`; these are remote, reference-only images and are not bundled in the APK.
- Current content packs contain 282 English activities: 108 KG2 and 174 Grade 2. Only Macmillan Science Level 2 currently has runtime book/unit/lesson mapping (62 activities across two units and nine lessons); other book hierarchies and mappings remain open.
- Verified offline media: 1,692 English OGG clips for 282 activities at speed 0.70; 282 question illustrations (245 SVG and 37 PNG); 378 option illustrations. All generated media are checked against file sizes and SHA-256 values by content validation. Manifest paths and hashes are unique. Physical-device audio playback and visual accessibility checks remain open.
- The 616-item legacy bank has 468 strict single-choice candidates, 28 specialized option-bearing interactions and 120 custom no-option interactions. The renderer audit records 182 items requiring specialized interactions or structured stimuli, plus 69 listening prompts that reveal their target visually and must remain blocked from listening-assessment use until corrected.
- Twelve proposed legacy corrections are staged in `content/staging/legacy-question-bank-correction-patch-v0.1.json`; all remain `REVISED_PENDING_TECHNICAL_QA` and none is production-approved. The legacy source repository remains untouched.
- The official English World Level 2 12-unit scope is recorded in `docs/english-world-level2-scope-map-v0.1.md`. Its 35 current activities include 15 candidate alignments and 20 supplementary/unmapped items; none is yet runtime-mapped. Mathematics 2A/2B has 40 candidate mappings (31/9), also pending pedagogy review.
- Android CI #329 passed on commit `f99e648`. A stale content-validator count (9 versus 12 staged correction records) was corrected in commit `eedc485`; Content Validation #17 and Android CI #330 were started for that commit. Later documentation commits add the cover index and this README update; their workflow results must be checked separately before declaring the branch green.
- This historical record predates the current `main` build above. Signing configuration and production-release policy remain unchanged; the current debug APK is published separately for device testing.

## Principles

- Offline-first; no account or cloud dependency in the MVP.
- Native Android: Kotlin and Jetpack Compose.
- Local persistence with Room and DataStore.
- Versioned, validated JSON content packs.
- Original learning prompts and assets; no reproduction of protected textbook pages, text, illustrations, or exercises.
- No analytics SDK or unnecessary network permissions in the MVP.

## Repository boundary

This repository is **AAS2-NEW** only. It is independent of the legacy repository `Ali-andd-aboudy-scholars`. Do not copy, merge, move, or modify legacy project files as part of this work.

## Earlier native Compose implementation (historical)

The following implementation notes describe the earlier native Compose learner flow. The current learner experience is hosted in WebView; see the current-status and architecture sections above for the active path. The canonical source branch is `main`. The `foundation/slice-0-android` branch remains preserved as a working/history branch.

- Kotlin + Jetpack Compose
- Room database for separate learner profiles and learner-scoped learning-attempt records (schema v2)
- DataStore persistence for the selected learner, with blank IDs rejected
- Active-profile selection policy; stale, blank, or inactive persisted selections are cleared after Room has loaded profiles
- Learner chooser and persisted learner-home flow, localized through Android `values` and `values-ar` resources according to the device language, including launcher label, learner names, and pathway labels
- Learning flow wired into MainActivity: each learner loads only their own bundled pilot pack; child activities are English-only regardless of device locale, grouped into age-appropriate learning areas, and learner-scoped attempts are persisted in Room
- Question-first session entry: the first unpractised English activity opens immediately; returning to the activity catalogue shows remaining activities and practice markers
- Learner home derives its available learning areas and activity counts from the actual bundled pack instead of displaying static placeholder subjects
- Incorrect answers use neutral feedback and an explicit retry action; every retry is persisted as a separate attempt
- Versioned serializable content packs (schema v3), with an offline asset repository that validates safe pack IDs, declared identity, JSON format, and pack integrity before returning a pack
- Skill definitions, structured single-choice activities, and source-reference metadata
- Validation for learner-path consistency, unique IDs, activity-to-skill and skill-to-source references, answer-option integrity, source HTTPS/license/usage metadata, safe image paths, feedback, language, and difficulty
- Reusable single-choice Activity Renderer with Arabic RTL and English LTR layout direction, accessible optional offline raster illustrations, localized answer labels, and localized save-error feedback; supplied question audio starts automatically, supplied correct/incorrect feedback audio plays after evaluation, and the question clip is stopped before feedback.
- Pure Kotlin Evaluation Engine with activity-contract checks, invalid-option rejection, and content-provided feedback
- Activity Submission Service that validates learner/profile and content-pack pathway pairing, evaluates the answer, and writes a learner-scoped attempt snapshot to Room (content-pack ID/version, selected option ID, correctness, hint use, feedback text, and timestamp)
- Compose Activity Session wrapper connecting the renderer to the submission service, preventing duplicate in-flight submissions and showing success feedback only after persistence succeeds
- Learner-scoped progress calculation with accuracy, hinted versus independent correct attempts, separate recent streaks, and provisional mastery bands
- Learner-home practice summary sourced from the selected learner's Room attempts, showing scored attempts, correct answers, accuracy, and hinted versus independent correct answers
- Read-only Parent Dashboard shows the selected learner's per-skill attempt evidence and accuracy; access requires the Android device credential, and the dashboard closes when the app leaves the foreground
- Parent Settings are accessible only from the protected Parent Dashboard; parent UI language (follow device / English / Arabic) is persisted in DataStore and scoped to parent screens, while learner-facing screens keep the device locale and child activities remain English-only
- Explicit learner-and-skill DAO query paths for progress reads
- JVM unit tests for learner-selection policy, content validation and provenance, offline content-pack loading and failure handling, Arabic activity acceptance, answer evaluation, submission persistence via fake DAOs, additive Room migration SQL, learner isolation, streaks, and mastery thresholds
- Room schema versions 1 and 2 checked into source; CI verifies both generated exports, with an additive 1→2 migration that preserves legacy attempts
- Room foreign-key isolation tests retained in source; Android instrumentation tests passed on the API 35 emulator in CI #450.
- Parent language policy JVM tests cover supported settings, fallback to system locale, RTL selection and isolation from learner-facing screens

## Important implementation boundaries

- `AssetContentPackRepository` loads and validates bundled JSON packs from `assets/content-packs/{packId}.json` and is wired into `MainActivity`, `LearningExperienceScreen`, and the read-only `ParentDashboardScreen`. The learning screen opens the next unpractised English activity, then supports subject-grouped catalogue navigation and learner-scoped progress.
- Legacy attempt rows retain null values for the snapshot fields introduced in schema v2 because the earlier app version never recorded those values. New submissions persist the content-pack identity/version, selected option ID, and the exact feedback text shown at evaluation time.
- Optional raster option images are loaded from validated local asset paths, downsampled off the main thread, and omitted safely when missing or corrupt. The KG2 v0.2.0 pack now references six original offline PNG illustrations for shape recognition and initial-sound choices; Grade 2 now has original images for its two habitat-choice activities; visual coverage of the other Grade 2 skills remains open. A JVM asset-integrity test verifies that every referenced image exists and has a PNG signature.
- Mastery bands are an initial deterministic rule set, not yet calibrated against educational research or child-specific learning data. Hint-assisted correct responses are reported separately and do not qualify for the independent mastery streak.
- Attempt rows are protected by a Room foreign key to the learner profile and all progress reads must remain learner-scoped.
- A verified source and rights register exists, and two small schema-v3 pilot packs are bundled and validated. Legacy Arabic variants remain in those files but are not selected by the child learning runtime; they are not a complete curriculum. Additional reviewed content, a versioned content-pack catalog, and expanded curriculum coverage remain open.
- The migration JVM test verifies the four nullable `ALTER TABLE ... ADD COLUMN` statements and rejects destructive table-drop SQL; it does not execute the migration against a real SQLite database. Room foreign-key and actual migration instrumentation tests remain unexecuted under the no-APK restriction.

## Source validation

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.11.1.

```bash
gradle :app:testDebugUnitTest
```

The GitHub Actions PR workflow runs JVM unit tests, compiles the debug app and Android test APKs, verifies Room schema v1/v2, and runs instrumentation tests on an API 35 emulator. Content validation also checks media checksums and JavaScript syntax for the offline website and Service Worker. The CI-gated preview-release workflow builds an installable Debug APK from the exact commit that passed Android CI, calculates SHA-256, and publishes the APK plus checksum as a GitHub pre-release. Production signing configuration is not modified. Instrumentation status must be checked separately from APK assembly; passing APK assembly does not imply that every emulator test passed.

## Slice 0 verification and stage gates