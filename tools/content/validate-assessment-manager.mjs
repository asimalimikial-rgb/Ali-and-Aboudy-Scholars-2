import fs from "node:fs";
import assert from "node:assert/strict";

const app = fs.readFileSync("docs/app.js", "utf8");
const library = JSON.parse(fs.readFileSync("docs/data/learning-library.json", "utf8"));

const required = [
  "async function parentGate()",
  "function mappedAssessmentPool()",
  "function assessmentManager()",
  "function childAssessmentCards()",
  "function startAssessment(id)",
  "function assessmentAnswer(id)",
  "function finishAssessment()",
  "const ASSESS_KEY=",
  "ASSESS_RESULTS_KEY=",
  "function saveInterruptedAssessment()",
  'id="assess-subject"',
  'id="assess-book"',
  'id="assess-unit"',
  'id="assess-lesson"',
  'id="assess-skill"',
  'data-assess-edit',
  'data-assess-copy',
  'data-assess-archive',
  'data-run-assessment'
];
for (const marker of required) assert.ok(app.includes(marker), `Missing assessment feature contract: ${marker}`);

const poolFn = app.slice(app.indexOf("function mappedAssessmentPool()"), app.indexOf("function assessmentFormOptions(", app.indexOf("function mappedAssessmentPool()")));
assert.ok(poolFn.includes("b.activityIds"), "Assessment pool must originate from approved book activity IDs");
assert.ok(poolFn.includes("ids.includes(x.id)"), "Assessment pool must filter by mapped activity IDs");
assert.ok(poolFn.includes("x.profile===A.learner"), "Assessment pool must enforce learner ownership");

const answerFn = app.slice(app.indexOf("function assessmentAnswer(id)"), app.indexOf("function finishAssessment()"));
assert.ok(!answerFn.includes("progress()"), "Assessment answers must not mutate practice progress");
assert.ok(!answerFn.includes("save("), "Assessment answers must not write practice progress");

const activityById = new Map(library.activities.map(a => [a.id, a]));
for (const book of library.books) {
  const ids = new Set(book.activityIds || []);
  for (const id of ids) {
    const activity = activityById.get(id);
    assert.ok(activity, `Book ${book.bookId} references missing activity ${id}`);
    assert.equal(activity.profile, book.learner, `Book ${book.bookId} references another learner's activity ${id}`);
  }
  for (const unit of book.units || []) {
    for (const lesson of unit.lessons || []) {
      for (const id of lesson.activityIds || []) {
        assert.ok(ids.has(id), `Lesson ${lesson.id} contains an activity outside book mapping: ${id}`);
      }
    }
  }
}
console.log(`Assessment contract passed: ${library.books.length} books, ${library.activities.length} activities, learner-isolated mapped pools and separate assessment result storage.`);
