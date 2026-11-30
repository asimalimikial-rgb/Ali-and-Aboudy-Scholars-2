import fs from "node:fs";
import path from "node:path";

const root = process.cwd();
const catalogPath = path.join(root, "content/catalog/seven-book-catalog.json");
const catalog = JSON.parse(fs.readFileSync(catalogPath, "utf8"));

const packFiles = [
  "app/src/main/assets/content-packs/aas2-kg2-foundation.json",
  "app/src/main/assets/content-packs/aas2-grade2-foundation.json",
];

function analyzePack(file) {
  const pack = JSON.parse(fs.readFileSync(path.join(root, file), "utf8"));
  const bookIds = new Set(pack.books.map((book) => book.bookId));
  const unitById = new Map(pack.units.map((unit) => [unit.unitId, unit]));
  const skillIds = new Set(pack.skills.map((skill) => skill.skillId));
  const skillBooks = new Map();
  const structuralErrors = [];

  for (const unit of pack.units) {
    if (!bookIds.has(unit.bookId)) {
      structuralErrors.push(`Unit ${unit.unitId} references missing book ${unit.bookId}`);
    }
  }

  for (const lesson of pack.lessons) {
    if (!unitById.has(lesson.unitId)) {
      structuralErrors.push(`Lesson ${lesson.lessonId} references missing unit ${lesson.unitId}`);
      continue;
    }
    for (const skillId of lesson.skillIds) {
      if (!skillIds.has(skillId)) {
        structuralErrors.push(`Lesson ${lesson.lessonId} references missing skill ${skillId}`);
      }
      const bookId = unitById.get(lesson.unitId).bookId;
      if (!skillBooks.has(skillId)) skillBooks.set(skillId, new Set());
      skillBooks.get(skillId).add(bookId);
    }
  }

  const counts = new Map();
  const activityIdsByBook = new Map();
  const unmappedActivities = [];
  const unmappedBySkill = new Map();
  const multiBookActivities = [];

  for (const activity of pack.activities) {
    if (!skillIds.has(activity.skillId)) {
      structuralErrors.push(`Activity ${activity.activityId} references missing skill ${activity.skillId}`);
    }
    const mappedBooks = [...(skillBooks.get(activity.skillId) ?? [])];
    if (mappedBooks.length === 0) {
      unmappedActivities.push(activity.activityId);
      const group = unmappedBySkill.get(activity.skillId) ?? [];
      group.push(activity.activityId);
      unmappedBySkill.set(activity.skillId, group);
      continue;
    }
    if (mappedBooks.length > 1) {
      multiBookActivities.push({ activityId: activity.activityId, bookIds: mappedBooks });
    }
    for (const bookId of mappedBooks) {
      counts.set(bookId, (counts.get(bookId) ?? 0) + 1);
      const ids = activityIdsByBook.get(bookId) ?? [];
      ids.push(activity.activityId);
      activityIdsByBook.set(bookId, ids);
    }
  }

  const catalogEntries = [
    ...catalog.books,
    ...(catalog.companionLearningPaths ?? []).map((item) => ({
      bookId: item.pathId,
      learner: item.learner,
      runtimeMappedActivities: item.runtimeMappedActivities,
      currentAuthoredActivities: item.currentAuthoredActivities,
      status: item.scopeStatus
    }))
  ].filter((entry) => entry.learner === (pack.learnerPath === "KG2" ? "ali" : "aboudy"));

  const rows = catalogEntries.map((entry) => {
    const actual = counts.get(entry.bookId) ?? 0;
    return {
      bookId: entry.bookId,
      catalogRuntime: entry.runtimeMappedActivities,
      derivedFromSkillLinks: actual,
      delta: actual - entry.runtimeMappedActivities,
      idGroups: [...(activityIdsByBook.get(entry.bookId) ?? [])].reduce((groups, id) => {
        const prefix = id.split(/[-_]/).slice(0, 3).join("-");
        groups[prefix] = (groups[prefix] ?? 0) + 1;
        return groups;
      }, {})
    };
  });

  return {
    file,
    packId: pack.packId,
    learnerPath: pack.learnerPath,
    activityCount: pack.activities.length,
    mappedActivityCount: pack.activities.length - unmappedActivities.length,
    unmappedActivityCount: unmappedActivities.length,
    multiBookActivityCount: multiBookActivities.length,
    rows,
    structuralErrors,
    unmappedSample: unmappedActivities.slice(0, 12),
    unmappedBySkill: [...unmappedBySkill.entries()].map(([skillId, ids]) => ({ skillId, count: ids.length, prefixes: [...new Set(ids.map((id) => id.split(/[-_]/).slice(0, 3).join("-")))] }))
  };
}

const reports = packFiles.map(analyzePack);
const errors = reports.flatMap((report) => report.structuralErrors);
const lines = [
  "## AAS2 catalog-to-content-pack alignment (report-only)",
  "",
  "| Pack | Activities | Skill-mapped | Unmapped |",
  "|---|---:|---:|---:|",
  ...reports.map((r) => `|${r.packId}|${r.activityCount}|${r.mappedActivityCount}|${r.unmappedActivityCount}|`),
  "",
  ...reports.flatMap((r) => [
    `### ${r.learnerPath}: ${r.packId}`,
    "",
    "| Book/path ID | Catalog runtime | Derived from skill links | Delta |",
    "|---|---:|---:|---:|",
    ...r.rows.map((row) => `|${row.bookId}|${row.catalogRuntime}|${row.derivedFromSkillLinks}|${row.delta > 0 ? "+" : ""}${row.delta}|`),
    "",
    ...r.rows.map((row) => `- ${row.bookId} activity ID groups: ${Object.entries(row.idGroups).map(([prefix, count]) => `${prefix}=${count}`).join(", ") || "none"}`),
    "",
    `Unmapped activity sample: ${r.unmappedSample.join(", ") || "none"}`,
    `Unmapped by skill: ${r.unmappedBySkill.map((x) => `${x.skillId}=${x.count} [${x.prefixes.join(", ")}]`).join("; ") || "none"}`,
    `Activities linked to multiple books: ${r.multiBookActivityCount}`,
    ""
  ]),
  errors.length ? "### Structural reference errors" : "### Structural references",
  ...(errors.length ? errors.map((e) => `- ${e}`) : ["No dangling book, unit, lesson-skill, or activity-skill references found."]),
  "",
  "> This is a diagnostic report. Skill-to-lesson inference is not an authoritative book assignment where activities are intentionally shared or retained as Additional Practice. Do not rewrite catalog counts or statuses automatically."
];

const report = lines.join("\n");
console.log(report);
if (process.env.GITHUB_STEP_SUMMARY) {
  fs.appendFileSync(process.env.GITHUB_STEP_SUMMARY, report + "\n");
}
if (errors.length > 0) {
  console.error(`Found ${errors.length} structural reference error(s).`);
  process.exitCode = 1;
}
