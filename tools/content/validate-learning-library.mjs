import { readFileSync } from "node:fs";
import assert from "node:assert/strict";

const library = JSON.parse(readFileSync("docs/data/learning-library.json", "utf8"));
const activities = new Map(library.activities.map(item => [item.id, item]));
const allActivityIds = library.activities.map(item => item.id);
assert.equal(new Set(allActivityIds).size, allActivityIds.length, "duplicate activity IDs in web library");
for (const activity of library.activities) {
  assert.ok(activity.prompt?.trim(), `${activity.id}: missing question prompt`);
  assert.equal(activity.options?.length, 3, `${activity.id}: expected exactly three answer options`);
  assert.ok(activity.options.some(option => option.id === activity.answer), `${activity.id}: correct answer does not match an option`);
  assert.ok(activity.correct?.trim(), `${activity.id}: missing correct feedback`);
  assert.ok(activity.incorrect?.trim(), `${activity.id}: missing incorrect feedback`);
  assert.ok(activity.promptAudioAssetPath?.startsWith("speech/"), `${activity.id}: missing prompt audio`);
  assert.ok(activity.feedbackCorrectAudioAssetPath?.startsWith("speech/"), `${activity.id}: missing correct feedback audio`);
  assert.ok(activity.feedbackIncorrectAudioAssetPath?.startsWith("speech/"), `${activity.id}: missing incorrect feedback audio`);
  assert.deepEqual(Object.keys(activity.optionAudioAssetPaths ?? {}).sort(), activity.options.map(o => o.id).sort(), `${activity.id}: option audio mapping mismatch`);
  for (const image of [activity.image, ...(activity.options ?? []).map(option => option.image)].filter(Boolean)) {
    assert.ok(!image.includes("/feature/two-attempt-question-flow/"), `${activity.id}: illustration still points to a legacy feature branch`);
  }
}

const expectedCounts = {
  "hop-skip-jump-senior-kg": 46,
  "maths-xpress-senior-kg": 41,
  "aas2-my-world-discovery-kg2": 16,
  "english-world-level-2": 52,
  "macmillan-mathematics-level-2a": 24,
  "macmillan-mathematics-level-2b": 24,
  "macmillan-science-level2": 134,
  "maths-xpress-book-2": 15
};

assert.equal(library.learners.find(item => item.id === "ali")?.level, "KG2");
assert.equal(library.learners.find(item => item.id === "aboudy")?.level, "Grade 2");

for (const book of library.books) {
  const ids = book.activityIds ?? [];
  assert.equal(new Set(ids).size, ids.length, `${book.bookId}: duplicate book activity IDs`);
  const coreRuntimeIds = ids.filter(id => {
    const activity = activities.get(id);
    return activity && (!activity.reviewStatus || activity.reviewStatus === "APPROVED");
  });
  assert.equal(coreRuntimeIds.length, book.runtimeMappedActivities, `${book.bookId}: core runtime count differs from approved mapped IDs`);
  if (book.bookId in expectedCounts) {
    assert.equal(coreRuntimeIds.length, expectedCounts[book.bookId], `${book.bookId}: unexpected core mapped activity count`);
  }

  const lessonIds = (book.units ?? []).flatMap(unit =>
    (unit.lessons ?? []).flatMap(lesson => {
      const mapped = lesson.activityIds ?? [];
      assert.ok(Array.isArray(mapped), `${book.bookId}/${lesson.id}: activityIds must be an array`);
      return mapped;
    })
  );
  assert.equal(new Set(lessonIds).size, lessonIds.length, `${book.bookId}: activity assigned to multiple lessons`);
  assert.deepEqual([...lessonIds].sort(), [...ids].sort(), `${book.bookId}: lesson IDs do not match the book catalogue`);

  for (const id of ids) {
    const activity = activities.get(id);
    assert.ok(activity, `${book.bookId}: missing activity ${id}`);
    assert.equal(activity.profile, book.learner, `${book.bookId}: activity ${id} belongs to another learner`);
  }
}

const science = library.books.find(book => book.bookId === "macmillan-science-level2");
const approvedScienceUnits = new Set(["SCI-G2-U03", "SCI-G2-U04", "SCI-G2-U05"]);
for (const unit of science.units.filter(item => approvedScienceUnits.has(item.id))) {
  assert.equal(unit.reviewStatus, "APPROVED", `${unit.id}: approved science unit must be marked approved`);
  for (const lesson of unit.lessons) assert.equal(lesson.reviewStatus, "APPROVED", `${lesson.id}: lesson approval is required`);
}
const approvedScienceActivities = library.activities.filter(a => a.bookId === "macmillan-science-level2" && approvedScienceUnits.has(a.unitId));
assert.equal(approvedScienceActivities.length, 72, "All 72 science questions must be present");
for (const activity of approvedScienceActivities) {
  assert.equal(activity.reviewStatus, "APPROVED", `${activity.id}: item-level approval is required`);
  assert.equal(activity.reviewedAt, "2026-12-01", `${activity.id}: missing review date`);
  assert.ok(activity.reviewNotes?.trim(), `${activity.id}: missing review notes`);
  assert.equal(activity.options.length, 3, `${activity.id}: expected three options`);
  assert.equal(activity.options.filter(o => o.id === activity.answer).length, 1, `${activity.id}: expected one correct answer`);
  assert.equal(Object.keys(activity.optionRationales ?? {}).length, 3, `${activity.id}: expected three rationales`);
}

const hop = library.books.find(book => book.bookId === "hop-skip-jump-senior-kg");
assert.deepEqual(hop.subjects, ["English", "Language and Communication"]);
const discovery = library.books.find(book => book.bookId === "aas2-my-world-discovery-kg2");
assert.deepEqual(discovery.subjects, ["Science", "Science and Discovery"]);

console.log(`Validated ${library.books.length} books and ${library.books.reduce((sum, book) => sum + book.activityIds.length, 0)} mapped book activities.`);
