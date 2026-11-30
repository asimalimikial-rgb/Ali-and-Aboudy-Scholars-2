# AAS2 Original Offline Media Asset Register v0.1

**Date:** 23 November 2026  
**Repository:** `asimalimikial-rgb/Ali-and-Aboudy-Scholars-2`  
**Branch:** `foundation/slice-0-android`  
**Status:** Eleven option illustrations plus 282 unique question illustrations are bundled; visual device QA remains open.

## Rights and production rule

The six images listed here are original project-created illustrations drawn for AAS2. They are not copied from, traced from, cropped from, or extracted from Macmillan, Sudanese, or other textbook pages. No third-party image source or external licence is claimed for these files. Keep this register current for every later asset; do not infer image rights from the software or curriculum-source licences.

## Bundled files

All files are 192 × 192 PNG raster images stored beneath `app/src/main/assets/`.

| Asset path | Visual subject | Current use |
|---|---|---|
| `option-art/shape-circle.png` | Circle with a contrasting outline | Ali KG2 shape recognition |
| `option-art/shape-square.png` | Square with a contrasting outline | Ali KG2 shape recognition |
| `option-art/shape-triangle.png` | Triangle with a contrasting outline | Ali KG2 shape recognition |
| `option-art/sun.png` | Sun illustration | Ali KG2 initial-sound choice |
| `option-art/ball.png` | Ball illustration | Ali KG2 initial-sound choice |
| `option-art/cat.png` | Cat-face illustration | Ali KG2 initial-sound choice |

## Content links

- `kg2-shape-01-en`: circle, square, triangle.
- `kg2-shape-02-en`: circle, triangle, square.
- `kg2-sound-01-en`: sun, ball, cat.

The images supplement visible text labels. They are not intended to be the sole carrier of an answer, and they do not replace the question text.

## Integrity and fallback

- The content pack uses relative paths under the Android assets root; no URL or external request is involved.
- `ContentPackValidator` rejects unsafe paths (absolute paths, traversal segments, backslashes and URL-like paths).
- The renderer decodes raster files on the IO dispatcher and downsamples large images.
- Missing, corrupt or unsupported image files are omitted; the text answer remains available.
- `BundledContentPackAssetsTest` verifies that every image referenced by either bundled pack exists, exceeds the minimum file size, and begins with the PNG signature.
- The JVM test does not prove that Android decodes and displays each image correctly on a physical device. That remains part of emulator/device QA.

## Remaining media work

- Add Grade 2 illustrations only when a reviewed item benefits from a visual stimulus and the image does not reveal the answer.
- Add runtime tests for missing and corrupt image files, including text fallback.
- Inspect the six images at actual phone scale and with accessibility settings enabled.
- Maintain per-file provenance and rights review for every later image or audio asset.

## Grade 2 habitat illustration set — 23 November 2026

The first Grade 2 visual set supports the two original habitat-choice activities. All five files are original AAS2 project-created PNGs (192 × 192); they are not textbook scans, traces or derivatives.

| Asset path | Visual subject | Linked activity options |
|---|---|---|
| `option-art/river.png` | River habitat | `g2-habitat-01-en` — A river |
| `option-art/desert.png` | Desert habitat | `g2-habitat-01-en` — A dry desert; `g2-habitat-02-en` — A desert |
| `option-art/oven.png` | Hot oven | `g2-habitat-01-en` — A hot oven |
| `option-art/coral-reef.png` | Coral reef | `g2-habitat-02-en` — A coral reef |
| `option-art/deep-ocean.png` | Deep ocean | `g2-habitat-02-en` — A deep ocean |

The shared JVM asset-integrity test now expects eleven unique referenced illustrations across both packs. Other Grade 2 skills remain text-only until a reviewed learning item benefits from an image.


## Per-question illustrations — 23 November 2026

- Added 282 original prompt illustrations, one for each English activity in the two learner packs: 108 KG2 and 174 Grade 2.
- Files are generated under `app/src/main/assets/question-art/`; `manifest.json` records activity ID, relative path, byte length, SHA-256 and generator version.
- Generator: the extracted user-owned Scholars Visual Learning Engine v1.6.0, executed only in CI; SVG fragments are rasterized to PNG using pinned `@resvg/resvg-js`. The legacy JavaScript engine is not packaged into Android.
- All 282 paths are unique and all 282 PNG SHA-256 values are distinct. The generator refuses to commit duplicate image bytes.
- The illustrations are newly rendered from semantic vector shapes and do not contain textbook scans, diagrams or copied publisher artwork.
- The prompt-image field is displayed above the question; answer option text remains visible. The image supplements rather than replaces the learning prompt.
- Visual workflow: [GitHub Actions #45206887691](https://github.com/asimalimikial/Ali-and-Aboudy-Scholars-2/actions/runs/45205308307) — Success.
- Phone-scale visual quality, missing/corrupt prompt-image fallback, TalkBack descriptions and physical-device verification remain open.

## English offline audio generation — implementation in progress

- Added `tools/audio/generate-offline-speech.py` and `.github/workflows/generate-offline-audio.yml`.
- The pipeline is English-only, uses Supertonic 3 through sherpa-onnx 2.0.1 in GitHub Actions, and targets speed 0.70 for words and sentences.
- Expected roles per English activity: prompt, every answer option, correct feedback and incorrect encouragement. Paths are stored directly in the content pack and point to local `speech/` assets.
- The Android app uses a single cancellable local MediaPlayer controller; it does not include a TTS runtime or model weights and does not call Android System TTS or network speech.
- The generation workflow has not yet completed. Do not record a final clip count or claim on-device playback until its manifest, hashes, duration and OGG files are verified.


## Question-specific illustration set — 23 November 2026

- The extracted **Scholars Visual Learning Engine v1.6.0** is used at build time only; it is not an Android runtime dependency.
- All **282 English activities** currently bundled across Ali KG2 (108) and Aboudy Grade 2 (174) now declare one question-specific image path under `question-art/`.
- GitHub Actions generated the 282 PNGs from the original semantic SVG engine and produced `app/src/main/assets/question-art/manifest.json`.
- Manifest verification confirmed 282 unique activity IDs, 282 unique paths, and 282 unique SHA-256 hashes. This verifies byte-level uniqueness, not pedagogical correctness of every visual.
- The PNGs are local app assets; no runtime network request is needed.
- The renderer shows each question image above its prompt and retains text as an accessible fallback.
- The JVM asset test has been updated to require one unique local illustration for every English activity. Android device-scale visual review remains open.


## Expanded 282-question media coverage — 23 November 2026

- Following migration of 200 authored activities and integration of Grade 2 Science Unit 2, the two learner packs now contain 282 English activities.
- The image workflow regenerated the complete question-art set after answer-option reordering. Current manifest: 282 activity IDs, 282 unique paths, 282 unique SHA-256 values.
- English speech workflow run [#45207325560](https://github.com/asimalimikial/Ali-and-Aboudy-Scholars-2/actions/runs/45207325560) is in progress on the corrected content revision.
- Expected speech coverage: 1,692 OGG clips (one prompt, three option clips, correct encouragement and incorrect encouragement for each of 282 activities), English only, speed 0.70.
- This count remains expected until the workflow completes and all file hashes, durations, language labels, and speed metadata validate. No audio asset completeness or device playback claim is made yet.
- Answer-position rebalance was performed by reordering option objects and reassigning option IDs while preserving the correct answer text. Option audio mapping will be generated from the new IDs.


## تحقق الصوت الحالي — 1 ديسمبر 2026

- الصوت الإنجليزي Offline اكتمل في التطبيق الحالي؛ manifest يحتوي 2,976 OGG بحجم 47,339,154 bytes.
- تغطية 496 نشاطاً إنجليزياً تشمل prompt، وكل option، وcorrect feedback، وincorrect feedback بسرعة 0.70.
- OfflineAudioController يشغّل الأصول المحلية دون Android TTS أو خدمة شبكة.
- Content Validation يتحقق من وجود الملفات والأحجام وSHA-256 والنصوص والسرعة وربط المراجع. هذا تحقق من سلامة الأصول، وليس بديلاً عن سماع كل clip على هاتف فعلي.
- لا تُضاف أصول صوت خارجية إلى Phonics Studio قبل مراجعة الترخيص على مستوى الملف.
