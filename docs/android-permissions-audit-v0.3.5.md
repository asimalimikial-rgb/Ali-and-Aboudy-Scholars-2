# Android permission audit — AAS2 v0.3.5

**Audit date:** 6 December 2026  
**Audited source:** `main` at `fc6f7e176b38a136cb49c21b3ff6638ac6d55334`  
**Scope:** Android manifest declarations and permission-dependent APIs in the current app flow.

## Result

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ea626924385d26b90c514c454c3d36c9a209d9ab180d9f0fc73c450e3dc79a5f -->

The app currently declares **no Android permissions** in `app/src/main/AndroidManifest.xml`. The learning runtime loads bundled local assets, Room stores progress locally, and DataStore stores preferences. The WebView's `parentGate()` checks the app's parent PIN. Practice reset passes this PIN gate before invoking Android device credential authentication through `KeyguardManager`. Assessment Manager uses only the WebView PIN gate.

<!-- /coderabbit-ai-generated:v1 -->

The following special permissions are not declared and are not required by the current implementation:

- `SYSTEM_ALERT_WINDOW` — draw/display over other apps. The app has no overlay window feature.
- `USE_FULL_SCREEN_INTENT` — full-screen notification intents used by eligible alarm/call notifications. The app does not implement alarm/call notifications.
- `POST_NOTIFICATIONS` — runtime notification permission. The app currently does not post notifications.
- Camera, microphone, contacts, location, media/storage, and battery-optimization exemption permissions — no current feature requires them.

## Full-screen clarification

Displaying the app's own Activity edge-to-edge or using the available app window does **not** require a special Android permission. If “full-screen permission” means the ability to appear over other apps, that is `SYSTEM_ALERT_WINDOW`; it is intentionally absent because AAS2 has no overlay feature ([Android API](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)). If it means full-screen notification access, `USE_FULL_SCREEN_INTENT` is also intentionally absent because AAS2 has no alarm/call notification workflow ([Android API](https://developer.android.com/reference/android/Manifest.permission#USE_FULL_SCREEN_INTENT), [Android 14 full-screen intent limits](https://source.android.com/docs/core/permissions/fsi-limits)).

## Parent authentication boundaries

- **Practice reset:** the destructive reset path uses `KeyguardManager.isDeviceSecure` and `createConfirmDeviceCredentialIntent()`. It relies on the device's existing PIN/pattern/password UI and does not request an Android permission or collect/store the device credential.
- **Assessment Manager:** the current WebView uses a separate 4–8 digit parent PIN gate. A SHA-256 digest is stored in browser `localStorage`; this is not Android device-credential authentication and does not use an Android permission.
- **Parent progress summary:** the summary panel in the learner dashboard is currently visible in the app and is not protected by the Android device credential gate.

Therefore, the permission audit does not claim that every parent-facing screen is device-credential protected. Extending OS-level authentication to all parent-facing views would be a separate security/UX change, not a permission fix.

## Verification boundaries

- **Static verification:** manifest and relevant source paths were inspected on the audited commit.
- **Automated verification:** Android CI run [47501196553](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501196553) passed JVM tests, Android lint, Debug and AndroidTest compilation, Room schema checks, and API 35 emulator instrumentation.
- **Not claimed:** this audit does not claim a physical-device permission dialog test. Since the app declares no runtime or special permissions, there is no permission grant flow to exercise on the phone for the current feature set.

## Policy

Do not add a permission merely to make the app “full screen.” Add one only alongside a concrete feature that requires it, with a documented purpose, least-privilege scope, Android-version handling, user-facing explanation, and tests. Re-audit the merged manifest whenever a new permission-dependent feature is introduced.
