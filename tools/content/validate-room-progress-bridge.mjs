import fs from "node:fs";
import assert from "node:assert/strict";

const androidJs = fs.readFileSync("app/src/main/assets/learner/app.js", "utf8");
const webJs = fs.readFileSync("docs/app.js", "utf8");
const bridge = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/ui/Aas2WebExperience.kt", "utf8");
const progress = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/learning/WebPracticeProgressService.kt", "utf8");
const database = fs.readFileSync("app/src/main/java/com/asimalimikial/aas2/data/AppDatabase.kt", "utf8");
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
assert.ok(cspHeader?.value.includes("script-src 'self'"), "Vercel CSP must disallow inline scripts");
assert.ok(cspHeader?.value.includes("frame-ancestors 'none'"), "Vercel CSP must prevent framing");
for (const marker of [
  "function syncNativeProgress(profile)",
  "window.AAS2Native.synchronizeProgress(profile,requestId,legacy)",
  "function persistNativeAttempt(q,optionId,isFinalAttempt,done)",
  "window.AAS2Native.submitPracticeAttempt(S.profile,q.id,optionId,S.hintUsed,isFinalAttempt,requestId)",
  "window.AAS2Native.resetPracticeProgress(profile,requestId)",
  "if(hasNativeProgress()){S.nativeProgress=p;return}"
]) assert.ok(androidJs.includes(marker), `Missing learner progress bridge contract: ${marker}`);

const practiceAnswer = androidJs.slice(androidJs.indexOf("function answer(id)"), androidJs.indexOf("function complete()"));
assert.ok(practiceAnswer.includes("persistNativeAttempt(q,id,false"), "First wrong answer must be persisted as an intermediate retry");
assert.ok(practiceAnswer.includes("persistNativeAttempt(q,id,true"), "Completed answer must be persisted as a final attempt");
assert.ok(!practiceAnswer.includes("localStorage.setItem"), "Android practice answers must not write progress to localStorage");

const resetHandler = androidJs.slice(androidJs.indexOf('reset.onclick='), androidJs.indexOf('const manager=', androidJs.indexOf('reset.onclick=')));
assert.ok(resetHandler.includes("await parentGate()"), "Progress reset must be parent-gated");
assert.ok(resetHandler.includes("resetPracticeProgress"), "Android progress reset must delete Room-backed practice data");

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
  "progressService.synchronize(",
  "progressService.reset("
]) assert.ok(bridge.includes(marker), `Missing native bridge operation: ${marker}`);

for (const marker of [
  "baselineAttemptIdsJson",
  "legacySnapshotDao.insertIfAbsent",
  "learningAttemptDao.insertIfAbsent",
  "prior.isFinalAttempt == attempt.isFinalAttempt",
  "it.isFinalAttempt",
  "optString(",
  "options"
]) assert.ok(progress.includes(marker), `Missing Room progress safety contract: ${marker}`);

assert.ok(database.includes("version = 3"), "Room database must use schema version 3");
assert.ok(database.includes("MIGRATION_1_2, MIGRATION_2_3"), "Room migrations must be registered in sequence");
assert.ok(!/^  push:/m.test(release), "Signed production releases must not run automatically on source pushes");
assert.ok(/^  workflow_dispatch:/m.test(release), "Signed production releases must remain manually dispatchable");

console.log("Room progress bridge contract passed: Android/Vercel parity, validated idempotent attempt writes, retry/final distinction, one-time legacy snapshot, parent-gated reset and manual-only production signing.");
