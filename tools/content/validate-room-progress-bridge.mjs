import fs from "node:fs";
import assert from "node:assert/strict";

const androidJs = fs.readFileSync("app/src/main/assets/learner/app.js", "utf8");
const webJs = fs.readFileSync("docs/app.js", "utf8");
const bridge = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/ui/Aas2WebExperience.kt", "utf8");
const progress = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/learning/WebPracticeProgressService.kt", "utf8");
const database = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/data/AppDatabase.kt", "utf8");
const migrations = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/data/AppDatabaseMigrations.kt", "utf8");
const architecture = fs.readFileSync("docs/architecture-decision.md", "utf8");
const attemptDao = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/data/LearningAttemptDao.kt", "utf8");
const snapshotDao = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/data/LegacyProgressSnapshotDao.kt", "utf8");
const release = fs.readFileSync(".github/workflows/signed-release.yml", "utf8");
const androidHtml = fs.readFileSync("app/src/main/assets/learner/index.html", "utf8");
const webHtml = fs.readFileSync("docs/index.html", "utf8");
const androidCss = fs.readFileSync("app/src/main/assets/learner/styles.css", "utf8");
const webCss = fs.readFileSync("docs/styles.css", "utf8");
const vercelHeaders = JSON.parse(fs.readFileSync("vercel.json", "utf8"));
const docsVercelHeaders = JSON.parse(fs.readFileSync("docs/vercel.json", "utf8"));

assert.equal(androidJs, webJs, "Android and Vercel learner JavaScript must remain identical");
assert.equal((androidJs.match(/const save=/g) || []).length, 1, "Learner progress must have exactly one save adapter");
assert.equal((androidJs.match(/onclick="/g) || []).length, 0, "Learner shell must not contain inline event handlers");
assert.equal(androidHtml, webHtml, "Android and Vercel learner HTML shells must remain identical");
assert.equal(androidCss, webCss, "Android and Vercel learner styles must remain identical");
assert.ok(androidHtml.includes("Content-Security-Policy"), "Learner HTML must declare a CSP");
assert.deepEqual(vercelHeaders, docsVercelHeaders, "Root and docs Vercel header policies must match");
const cspHeader = vercelHeaders.headers?.[0]?.headers?.find(header => header.key === "Content-Security-Policy");
const parseDirectives = value => new Map(
  value.split(";").map(part => part.trim()).filter(Boolean).map(part => {
    const [name, ...tokens] = part.split(/\s+/);
    return [name, tokens];
  })
);
const scriptAllowsInline = value => {
  const directives = parseDirectives(value);
  const fallback = directives.get("script-src") ?? directives.get("default-src") ?? [];
  const effective = name => directives.get(name) ?? fallback;
  return ["script-src-elem", "script-src-attr"].some(name => effective(name).includes("'unsafe-inline'"));
};
assert.ok(parseDirectives(cspHeader?.value || "").get("script-src")?.includes("'self'"), "Vercel script-src must allow same-origin scripts");
assert.equal(scriptAllowsInline(cspHeader?.value || ""), false, "Vercel CSP must reject inline scripts and event handlers");
assert.equal(scriptAllowsInline("default-src 'self'; script-src 'self' 'unsafe-inline'"), true, "CSP validator must detect unsafe-inline in script-src");
assert.equal(scriptAllowsInline("default-src 'self'; script-src 'self'; script-src-elem 'unsafe-inline'"), true, "CSP validator must detect unsafe-inline overriding script elements");
assert.equal(scriptAllowsInline("default-src 'self'; script-src 'self'; script-src-attr 'unsafe-inline'"), true, "CSP validator must detect unsafe-inline overriding script attributes");
assert.ok(cspHeader?.value.includes("frame-ancestors 'none'"), "Vercel CSP must prevent framing");
for (const marker of [
  "function syncNativeProgress(profile)",
  "window.AAS2Native.synchronizeProgress(profile,requestId,legacy)",
  "function persistNativeAttempt(q,optionId,isFinalAttempt,done)",
  "window.AAS2Native.submitPracticeAttempt(requestProfile,q.id,optionId,S.hintUsed,isFinalAttempt,requestId,expectedResetGeneration)",
  "window.AAS2Native.resetPracticeProgress(profile,requestId)",
  "if(hasNativeProgress()){S.nativeProgress=p;try{localStorage.setItem(KEY+S.profile,JSON.stringify(p))}catch{}return}"
]) assert.ok(androidJs.includes(marker), `Missing learner progress bridge contract: ${marker}`);

const practiceAnswer = androidJs.slice(androidJs.indexOf("function answer(id)"), androidJs.indexOf("function complete()"));
assert.ok(practiceAnswer.includes("persistNativeAttempt(q,id,false"), "First wrong answer must be persisted as an intermediate retry");
assert.ok(practiceAnswer.includes("persistNativeAttempt(q,id,true"), "Completed answer must be persisted as a final attempt");
assert.ok(!practiceAnswer.includes("localStorage.setItem"), "Android practice answers must not write progress to localStorage");

const resetHandler = androidJs.slice(androidJs.indexOf('reset.onclick='), androidJs.indexOf('const manager=', androidJs.indexOf('reset.onclick=')));
assert.ok(resetHandler.includes("await parentGate()"), "Progress reset must be parent-gated");
assert.ok(resetHandler.includes("S.pendingAttempt"), "Progress reset must wait for pending answer persistence");
assert.ok(resetHandler.includes("resetDashboardHtml"), "A late reset callback must not replace a different active screen");
assert.ok(resetHandler.includes("resetPracticeProgress"), "Android progress reset must delete Room-backed practice data");
const nativeResetRequest = bridge.slice(bridge.indexOf("fun resetPracticeProgress("), bridge.indexOf("fun completeResetAfterParentAuthentication("));
assert.ok(nativeResetRequest.includes("onParentAuthenticationRequired"), "Native reset must require the system parent-authentication callback");
assert.ok(!nativeResetRequest.includes("progressService.reset("), "JavaScript bridge entry must not execute reset before native authentication");
assert.ok(bridge.includes("keyguardManager.isDeviceSecure") && bridge.includes("createConfirmDeviceCredentialIntent("), "Native reset must fail closed unless Android device credentials are available");
assert.ok(androidJs.includes("sessionToken===practiceSessionToken") && androidJs.includes("S.failedAttemptRequest=null;S.pendingAttempt=false"), "A reset must invalidate stale answer callbacks and retry IDs");
assert.ok(androidJs.includes("progressResetEpoch=0") && androidJs.includes("resetEpoch!==progressResetEpoch"), "A reset must fence stale progress synchronization callbacks");
assert.ok(androidJs.includes("S.practiceResetGeneration=Number(S.nativeProgress?.resetGeneration??0)") && androidJs.includes("expectedResetGeneration=S.practiceResetGeneration"), "Each practice round must bind its generation at round start");
assert.ok(androidJs.includes("This practice round has ended") && androidJs.includes("practiceSessionToken++;questionRenderToken++;S.audioReady=false"), "An expired practice round must be retired before another answer can be submitted");

for (const marker of [
  "fun synchronizeProgress(",
  "fun submitPracticeAttempt(",
  "fun resetPracticeProgress(",
  "private fun trustedOrigin(): Boolean",
  "uri.host == \"appassets.androidplatform.net\"",
  "override fun shouldOverrideUrlLoading(",
  "request.isForMainFrame",
  "WebResourceResponse(",
  "AtomicBoolean",
  "progressService.submitAttempt(",
  "completeResetAfterParentAuthentication(",
  "createConfirmDeviceCredentialIntent(",
  "isDeviceSecure",
  "resetGeneration: Long",
  "progressService.synchronize(",
  "progressService.reset(",
  "AlertDialog.Builder(webView.context)"
]) assert.ok(bridge.includes(marker), `Missing native bridge operation: ${marker}`);

for (const marker of [
  "baselineAttemptIdsJson",
  "legacySnapshotDao.insertIfAbsent",
  "learningAttemptDao.insertIfResetGenerationMatches",
  "progressMutationMutex.withLock",
  "maxLength = null",
  "LEGACY_STORAGE_UNAVAILABLE",
  "prior.isFinalAttempt == attempt.isFinalAttempt",
  "it.isFinalAttempt",
  "optString(",
  "options"
]) assert.ok(progress.includes(marker), `Missing Room progress safety contract: ${marker}`);

assert.ok(database.includes("version = 4"), "Room database must use schema version 4");
assert.ok(snapshotDao.includes("@Transaction") && snapshotDao.includes("resetPracticeAndDeleteWebPractice"), "Reset baseline and practice deletion must be one Room transaction");
assert.ok(snapshotDao.includes("contentPackId = 'web-learning-library' AND isCorrect IS NOT NULL"), "Atomic reset must preserve non-WebView and unscored records");
assert.ok(progress.includes("expectedResetGeneration") && progress.includes("insertIfResetGenerationMatches") && progress.includes('put("resetGeneration"'), "Every answer must be checked against the durable reset generation atomically with insertion and the generation must be returned to the WebView");
assert.ok(attemptDao.includes("@Transaction") && attemptDao.includes("currentResetGeneration"), "Attempt insertion must enforce reset generation inside a Room transaction");
assert.ok(attemptDao.includes("contentPackId = 'web-learning-library' AND isCorrect IS NOT NULL"), "Practice reset must delete only scored WebView practice rows");
assert.ok(progress.includes('newAttempts.count { it.isCorrect != null }'), "Practice attempt totals must exclude unscored adult observations");
assert.ok(androidJs.includes("localStorage.setItem(KEY+requestProfile,JSON.stringify(summary))"), "Room progress must maintain a best-effort rollback mirror");
assert.ok(androidJs.includes("restoreChoiceState"), "Failed answer writes must restore each choice to its pre-save state");
assert.ok(androidJs.includes("renderToken!==questionRenderToken"), "Stale audio completion must not unlock a newer question render");
assert.ok(database.includes("MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4"), "The supported Room path must include all additive forward migrations");
assert.ok(!database.includes("MIGRATION_3_2") && !migrations.includes("Migration(3, 2)"), "A lossy v3-to-v2 downgrade must not be registered or advertised");
assert.ok(architecture.includes("Downgrades from schema v3 or v4 are intentionally unsupported"), "Architecture notes must explicitly prohibit unsafe downgrade");
assert.ok(!/^  push:/m.test(release), "Signed production releases must not run automatically on source pushes");
assert.ok(/^  workflow_dispatch:/m.test(release), "Signed production releases must remain manually dispatchable");

console.log("Room progress bridge contract passed: Android/Vercel parity, idempotent attempts, retry/final distinction, serialized reset, preserved guided observations, CSP inline-script rejection, native reset confirmation and manual-only production signing.");
