import fs from "node:fs";
import path from "node:path";

const root = process.cwd();
const libraryPath = path.join(root, "docs/data/learning-library.json");
const catalogPath = path.join(root, "content/catalog/seven-book-catalog.json");
const library = JSON.parse(fs.readFileSync(libraryPath, "utf8"));
const catalog = JSON.parse(fs.readFileSync(catalogPath, "utf8"));

const packFiles = [
  "app/src/main/assets/content-packs/aas2-kg2-foundation.json",
  "app/src/main/assets/content-packs/aas2-grade2-foundation.json",
];

const packs = new Map(
  packFiles.map((file) => {
    const pack = JSON.parse(fs.readFileSync(path.join(root, file), "utf8"));
    return [pack.learnerPath, { file, pack }];
  })
);

function unique(values) {
  return [...new Set(values)];
}

function analyzePack(learnerPath) {
  const entry = packs.get(learnerPath);
  if (!entry) throw new Error(`No runtime content pack found for ${learnerPath}`);

  const { file, pack } = entry;
  const runtimeIds = new Set(pack.activities.map((activity) => activity.activityId));
  const runtimeBookIds = new Set(pack.books.map((book) => book.bookId));
  const runtimeUnits = new Map(pack.units.map((unit) => [unit.unitId, unit]));
  const runtimeLessons = new Map(pack.lessons.map((lesson) => [lesson.lessonId, lesson]));
  const runtimeSkillIds = new Set(pack.skills.map((skill) => skill.skillId));
  const books = library.books.filter((book) => book.learnerPath === learnerPath);
  const structuralErrors = [];

  if (runtimeIds.size !== pack.activities.length) {
    structuralErrors.push(`${pack.packId} contains duplicate runtime activity IDs`);
  }
  const explicitOwner = new Map();
  const rows = [];
  const supplementaryRows = [];
  const unassigned = [];
  const skillCandidates = new Map();

  for (const book of books) {
    if (!runtimeBookIds.has(book.bookId)) {
      structuralErrors.push(`${book.bookId} is missing from runtime books`);
    }
    const declaredIds = book.activityIds ?? [];
    const lessonIds = [];

    for (const unit of book.units ?? []) {
      const runtimeUnit = runtimeUnits.get(unit.id);
      if (!runtimeUnit) {
        structuralErrors.push(`${book.bookId}/${unit.id} is missing from runtime units`);
      } else if (runtimeUnit.bookId !== book.bookId) {
        structuralErrors.push(`${unit.id} is attached to runtime book ${runtimeUnit.bookId}, not ${book.bookId}`);
      }
      for (const lesson of unit.lessons ?? []) {
        const runtimeLesson = runtimeLessons.get(lesson.id);
        if (!runtimeLesson) {
          structuralErrors.push(`${unit.id}/${lesson.id} is missing from runtime lessons`);
        } else if (runtimeLesson.unitId !== unit.id) {
          structuralErrors.push(`${lesson.id} is attached to runtime unit ${runtimeLesson.unitId}, not ${unit.id}`);
        }
        for (const skillId of lesson.skills ?? []) {
          if (!runtimeSkillIds.has(skillId)) {
            structuralErrors.push(`${lesson.id} references missing runtime skill ${skillId}`);
          }
        }
        for (const activityId of lesson.activityIds ?? []) {
          lessonIds.push(activityId);
          if (!runtimeIds.has(activityId)) {
            structuralErrors.push(
              `${book.bookId}/${lesson.id} references missing runtime activity ${activityId}`
            );
          }
        }
      }
    }

    const duplicateDeclared = declaredIds.filter((id, index) => declaredIds.indexOf(id) !== index);
    const duplicateLessons = lessonIds.filter((id, index) => lessonIds.indexOf(id) !== index);
    if (duplicateDeclared.length) {
      structuralErrors.push(`${book.bookId} repeats activityIds: ${unique(duplicateDeclared).join(", ")}`);
    }
    if (duplicateLessons.length) {
      structuralErrors.push(`${book.bookId} maps activities to multiple lessons: ${unique(duplicateLessons).join(", ")}`);
    }

    const declaredSet = new Set(declaredIds);
    const lessonSet = new Set(lessonIds);
    const missingFromLessons = declaredIds.filter((id) => !lessonSet.has(id));
    const missingFromBook = lessonIds.filter((id) => !declaredSet.has(id));
    if (missingFromLessons.length) {
      structuralErrors.push(`${book.bookId} has book-level IDs without lesson mapping: ${missingFromLessons.join(", ")}`);
    }
    if (missingFromBook.length) {
      structuralErrors.push(`${book.bookId} has lesson IDs absent from book activityIds: ${unique(missingFromBook).join(", ")}`);
    }

    for (const activityId of declaredIds) {
      if (!runtimeIds.has(activityId)) {
        structuralErrors.push(`${book.bookId} references missing runtime activity ${activityId}`);
      }
      const previous = explicitOwner.get(activityId);
      if (previous && previous !== book.bookId) {
        structuralErrors.push(`Activity ${activityId} is explicitly assigned to both ${previous} and ${book.bookId}`);
      } else {
        explicitOwner.set(activityId, book.bookId);
      }
    }

    const catalogBook = catalog.books.find((item) => item.bookId === book.bookId)
      ?? (catalog.companionLearningPaths ?? []).find((item) => item.pathId === book.bookId);
    const coreMappedIds = declaredIds.filter((id) => {
      const activity = library.activities.find((item) => item.id === id);
      return activity && (!activity.reviewStatus || activity.reviewStatus === "APPROVED");
    });
    const companionPracticeIds = declaredIds.filter((id) => {
      const activity = library.activities.find((item) => item.id === id);
      return activity && String(activity.reviewStatus ?? "").startsWith("AI_APPROVED");
    });
    rows.push({
      bookId: book.bookId,
      title: book.title,
      declaredActivityIds: declaredIds.length,
      coreMappedActivityIds: coreMappedIds.length,
      companionPracticeActivityIds: companionPracticeIds.length,
      presentInRuntimePack: declaredIds.filter((id) => runtimeIds.has(id)).length,
      lessonMappedActivityIds: lessonSet.size,
      catalogRuntimeMapped: catalogBook?.runtimeMappedActivities ?? null,
      catalogStatus: catalogBook?.status ?? catalogBook?.scopeStatus ?? "not found",
    });
  }

  for (const source of library.supplementarySources ?? []) {
    if (source.learner === learnerPath.toLowerCase() || source.learnerPath === learnerPath) {
      const sourceIds = source.activityIds ?? [];
      const sourceLessonIds = new Set((source.lessons ?? []).map((lesson) => lesson.lessonId));
      for (const activityId of sourceIds) {
        const activity = pack.activities.find((item) => item.activityId === activityId);
        if (!activity) {
          structuralErrors.push(`${source.sourceId} references missing runtime activity ${activityId}`);
          continue;
        }
        if (activity.sourceId !== source.sourceId) {
          structuralErrors.push(`${activityId} sourceId does not match ${source.sourceId}`);
        }
        if (activity.unitId !== source.unitId) {
          structuralErrors.push(`${activityId} is not mapped to supplementary unit ${source.unitId}`);
        }
        if (!sourceLessonIds.has(activity.lessonId)) {
          structuralErrors.push(`${activityId} has no lesson in supplementary source ${source.sourceId}`);
        }
        const lesson = runtimeLessons.get(activity.lessonId);
        if (lesson && lesson.unitId !== source.unitId) {
          structuralErrors.push(`${activityId} lesson ${activity.lessonId} belongs to unit ${lesson.unitId}, not supplementary unit ${source.unitId}`);
        }
        if (!lesson || !(lesson.skillIds ?? []).includes(activity.skillId)) {
          structuralErrors.push(`${activityId} skill ${activity.skillId} is not attached to its runtime supplementary lesson`);
        }
        const previous = explicitOwner.get(activityId);
        if (previous && previous !== source.sourceId) {
          structuralErrors.push(`Activity ${activityId} is assigned to both ${previous} and ${source.sourceId}`);
        } else {
          explicitOwner.set(activityId, source.sourceId);
        }
      }
      const catalogSource = (catalog.companionLearningPaths ?? []).find((item) => item.pathId === source.sourceId);
      supplementaryRows.push({
        sourceId: source.sourceId,
        title: source.title,
        declaredActivityIds: sourceIds.length,
        runtimeActivityIds: sourceIds.filter((id) => runtimeIds.has(id)).length,
        catalogRuntimeMapped: catalogSource?.runtimeMappedActivities ?? null,
      });
    }
  }

  for (const activity of pack.activities) {
    if (!runtimeSkillIds.has(activity.skillId)) {
      structuralErrors.push(`${activity.activityId} references missing runtime skill ${activity.skillId}`);
    }
    if (activity.bookId && !runtimeBookIds.has(activity.bookId)) {
      structuralErrors.push(`${activity.activityId} references missing runtime book ${activity.bookId}`);
    }
    if (activity.unitId && !runtimeUnits.has(activity.unitId)) {
      structuralErrors.push(`${activity.activityId} references missing runtime unit ${activity.unitId}`);
    }
    if (activity.lessonId && !runtimeLessons.has(activity.lessonId)) {
      structuralErrors.push(`${activity.activityId} references missing runtime lesson ${activity.lessonId}`);
    }
  }

  const skillBooks = new Map();
  for (const book of books) {
    for (const unit of book.units ?? []) {
      for (const lesson of unit.lessons ?? []) {
        for (const skillId of lesson.skills ?? []) {
          if (!skillBooks.has(skillId)) skillBooks.set(skillId, new Set());
          skillBooks.get(skillId).add(book.bookId);
        }
      }
    }
  }

  for (const activity of pack.activities) {
    if (explicitOwner.has(activity.activityId)) continue;
    unassigned.push(activity);
    const candidates = [...(skillBooks.get(activity.skillId) ?? [])];
    const group = skillCandidates.get(activity.skillId) ?? { count: 0, candidateBookIds: new Set() };
    group.count += 1;
    candidates.forEach((bookId) => group.candidateBookIds.add(bookId));
    skillCandidates.set(activity.skillId, group);
  }

  const canonicalCount = rows.reduce((sum, row) => sum + row.declaredActivityIds, 0);
  return {
    file,
    packId: pack.packId,
    learnerPath,
    runtimeActivityCount: pack.activities.length,
    canonicalBookCount: books.length,
    canonicalExplicitActivityCount: canonicalCount,
    explicitActivitiesPresent: [...explicitOwner.keys()].filter((id) => runtimeIds.has(id)).length,
    additionalPracticeOrUnassignedCount: unassigned.length,
    rows,
    supplementaryRows,
    unassignedBySkill: [...skillCandidates.entries()].map(([skillId, group]) => ({
      skillId,
      count: group.count,
      candidateBookIds: [...group.candidateBookIds],
    })),
    structuralErrors,
  };
}

const reports = ["KG2", "GRADE_2"].map(analyzePack);
const errors = reports.flatMap((report) => report.structuralErrors);
const lines = [
  "## AAS2 canonical book-to-runtime alignment (explicit activity IDs)",
  "",
  "The canonical source is docs/data/learning-library.json. Book-level activityIds and explicit AAS2 supplementarySources are authoritative; lesson/source mappings must match the runtime pack. Publisher-book mapping is never inferred from skill similarity.",
  "",
  "| Pack | Runtime activities | Explicit book activities | Additional / unassigned |",
  "|---|---:|---:|---:|",
  ...reports.map((r) => `|${r.packId}|${r.runtimeActivityCount}|${r.explicitActivitiesPresent}|${r.additionalPracticeOrUnassignedCount}|`),
  "",
  ...reports.flatMap((r) => [
    `### ${r.learnerPath}: ${r.packId}`,
    "",
    "| Book/path ID | Explicit IDs | Runtime IDs found | Lesson mappings | Catalog runtime count | Catalog status |",
    "|---|---:|---:|---:|---:|---|",
    ...r.rows.map((row) => `|${row.bookId}|${row.declaredActivityIds}|${row.presentInRuntimePack}|${row.lessonMappedActivityIds}|${row.catalogRuntimeMapped ?? "n/a"}|${row.catalogStatus}|`),
    "",
    "| Supplementary source | Declared IDs | Runtime IDs found | Catalog runtime count |",
    "|---|---:|---:|---:|",
    ...r.supplementaryRows.map((row) => `|${row.sourceId}|${row.declaredActivityIds}|${row.runtimeActivityIds}|${row.catalogRuntimeMapped ?? "n/a"}|`),
    "",
    "Unassigned runtime activities grouped by skill (candidate book links are hints only):",
    ...r.unassignedBySkill.map((group) => `- ${group.skillId}: ${group.count}; candidate books: ${group.candidateBookIds.join(", ") || "none"}`),
    "",
  ]),
  errors.length ? "### Structural errors" : "### Structural integrity",
  ...(errors.length ? errors.map((error) => `- ${error}`) : ["No duplicate assignments, missing runtime activity IDs, or book/lesson mapping mismatches found."]),
  "",
  "> This report never rewrites catalog counts, book statuses, or content packs. AAS2 supplementary sources are distinct from publisher textbook mapping. Revision-required items remain in staging and are excluded from the runtime packs.",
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
