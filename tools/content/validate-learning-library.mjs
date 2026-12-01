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
  assert.equal(ids.length, book.runtimeMappedActivities, `${book.bookId}: runtime count differs from mapped IDs`);
  if (book.bookId in expectedCounts) {
    assert.equal(ids.length, expectedCounts[book.bookId], `${book.bookId}: unexpected mapped activity count`);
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
const pendingScienceUnits = new Set(["SCI-G2-U03", "SCI-G2-U04", "SCI-G2-U05"]);
for (const unit of science.units.filter(item => pendingScienceUnits.has(item.id))) {
  assert.equal(unit.reviewStatus, "REVIEW_PENDING", `${unit.id}: draft science content must remain visibly review pending`);
  for (const lesson of unit.lessons) {
    assert.equal(lesson.reviewStatus, "REVIEW_PENDING", `${lesson.id}: draft science lesson must remain visibly review pending`);
  }
}
assert.equal(
  science.units.filter(unit => pendingScienceUnits.has(unit.id))
    .reduce((sum, unit) => sum + unit.lessons.reduce((count, lesson) => count + (lesson.activityIds ?? []).length, 0), 0),
  72,
  "Science Units 3-5 must retain all 72 review-pending activities"
);

const hop = library.books.find(book => book.bookId === "hop-skip-jump-senior-kg");
assert.deepEqual(hop.subjects, ["English", "Language and Communication"]);
const discovery = library.books.find(book => book.bookId === "aas2-my-world-discovery-kg2");
assert.deepEqual(discovery.subjects, ["Science", "Science and Discovery"]);

console.log(`Validated ${library.books.length} books and ${library.books.reduce((sum, book) => sum + book.activityIds.length, 0)} mapped book activities.`);
