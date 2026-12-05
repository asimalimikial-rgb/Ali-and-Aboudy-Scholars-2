package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearnerProfileDao
import com.asimalimikial.aas2.data.LearnerProfileEntity
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.LearningAttemptEntity
import com.asimalimikial.aas2.data.LegacyProgressSnapshotDao
import com.asimalimikial.aas2.data.LegacyProgressSnapshotEntity
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

fun interface LearnerLibraryTextSource {
    fun readText(): String
}

/**
 * Owns the Android WebView practice-progress boundary. Room stores the one-time
 * legacy aggregate and every new answer attempt; the WebView only receives
 * snapshots/callbacks and never writes Android progress to localStorage.
 */
class WebPracticeProgressService(
    private val learnerProfileDao: LearnerProfileDao,
    private val learningAttemptDao: LearningAttemptDao,
    private val legacySnapshotDao: LegacyProgressSnapshotDao,
    private val libraryTextSource: LearnerLibraryTextSource,
    private val nowEpochMillis: () -> Long = System::currentTimeMillis,
    private val attemptIdFactory: () -> String = { UUID.randomUUID().toString() }
) {
    @Volatile
    private var library: JSONObject? = null
    private val lastAttemptTimestamp = AtomicLong(0L)
    private val progressMutationMutex = Mutex()

    suspend fun synchronize(learnerId: String, legacyProgressJson: String?): String {
        requireLearnerId(learnerId)
        return progressMutationMutex.withLock {
            ensureProfiles()
            val existing = legacySnapshotDao.findForLearner(learnerId)
            existing?.let { advanceAttemptTimestamp(it.importedAtEpochMillis) }
            if (existing == null) {
                require(legacyProgressJson != LEGACY_STORAGE_UNAVAILABLE) {
                    "Legacy browser progress storage is unavailable; retry synchronization when storage access is restored"
                }
                val currentAttempts = learningAttemptDao.observeForLearner(learnerId).first()
                val webPracticeAttempts = currentAttempts.filter { it.contentPackId == WEB_CONTENT_PACK_ID }
                val browserSnapshot = if (legacyProgressJson.isNullOrBlank()) null else parseLegacySnapshot(legacyProgressJson)
                if (!legacyProgressJson.isNullOrBlank() && browserSnapshot == null) {
                    throw IllegalArgumentException("Legacy browser progress could not be validated; original data was left untouched")
                }
                val roomSnapshot = summarizeExistingAttempts(webPracticeAttempts)
                // The former localStorage value was populated from Room on some
                // installations. Prefer it only when its event count is at least
                // the existing Room event count; otherwise use the richer Room log.
                val chosen = if (browserSnapshot != null && browserSnapshot.attempts >= webPracticeAttempts.count { it.isCorrect != null }) {
                    browserSnapshot
                } else {
                    roomSnapshot
                }
                legacySnapshotDao.insertIfAbsent(
                    LegacyProgressSnapshotEntity(
                        learnerId = learnerId,
                        answered = chosen.answered,
                        correct = chosen.correct,
                        bestStreak = chosen.bestStreak,
                        attempts = chosen.attempts,
                        seenJson = JSONArray(chosen.seen.sorted()).toString(),
                        needsReviewJson = JSONArray(chosen.needsReview.sorted()).toString(),
                        baselineAttemptIdsJson = JSONArray().apply {
                            webPracticeAttempts.forEach { put(it.attemptId) }
                        }.toString(),
                        importedAtEpochMillis = nextAttemptTimestamp()
                    )
                )
            }
            progressJson(learnerId)
        }
    }

    suspend fun submitAttempt(
        learnerId: String,
        activityId: String,
        selectedOptionId: String,
        usedHint: Boolean,
        requestId: String,
        expectedResetGeneration: Long = 0L,
        isFinalAttempt: Boolean = true
    ): String {
        requireLearnerId(learnerId)
        require(activityId.isNotBlank() && activityId.length <= 160) { "Invalid activity ID" }
        require(selectedOptionId.isNotBlank() && selectedOptionId.length <= 160) { "Invalid option ID" }
        require(requestId.matches(Regex("[A-Za-z0-9._-]{8,120}"))) { "Invalid attempt request ID" }
        require(expectedResetGeneration >= 0L) { "Invalid practice session generation" }
        ensureProfiles()
        val learner = learnerProfileDao.findById(learnerId)
            ?: throw IllegalArgumentException("Unknown learner")
        require(learner.isActive) { "Inactive learner cannot submit practice" }

        val definition = activitiesFor(learnerId).singleOrNull { it.optString("id") == activityId }
            ?: throw IllegalArgumentException("Activity does not belong to this learner")
        val options = definition.optJSONArray("options")
            ?: throw IllegalArgumentException("Activity options are missing")
        val selectedCount = (0 until options.length()).count {
            options.optJSONObject(it)?.optString("id") == selectedOptionId
        }
        val correctOptionId = definition.optString("answer")
        val correctCount = (0 until options.length()).count {
            options.optJSONObject(it)?.optString("id") == correctOptionId
        }
        require(selectedCount == 1 && correctCount == 1) { "Answer option is not valid for this activity" }
        val skillId = definition.optString("skillId")
        require(skillId.isNotBlank() && skillId != "null") { "Activity skill mapping is missing" }

        val isCorrect = selectedOptionId == correctOptionId
        val feedback = definition.optString(if (isCorrect) "correct" else "incorrect")
        val attemptId = "web-$requestId"
        val createdAt = nextAttemptTimestamp()
        val attempt = LearningAttemptEntity(
            attemptId = attemptId,
            learnerId = learnerId,
            activityId = activityId,
            skillId = skillId,
            isCorrect = isCorrect,
            usedHint = usedHint,
            createdAtEpochMillis = createdAt,
            isFinalAttempt = isFinalAttempt,
            contentPackId = "web-learning-library",
            contentPackVersion = libraryVersion(),
            selectedOptionId = selectedOptionId,
            feedbackText = feedback.takeIf { it.isNotBlank() && it != "null" }
        )
        return progressMutationMutex.withLock {
            val inserted = learningAttemptDao.insertIfResetGenerationMatches(attempt, expectedResetGeneration)
            check(inserted != -2L) {
                "Practice session expired after progress reset. Reopen the learner to continue."
            }
            if (inserted == -1L) {
                val prior = learningAttemptDao.findByAttemptId(attemptId)
                    ?: throw IllegalStateException("Idempotent attempt could not be recovered")
                require(
                    prior.learnerId == attempt.learnerId &&
                        prior.activityId == attempt.activityId &&
                        prior.skillId == attempt.skillId &&
                        prior.isCorrect == attempt.isCorrect &&
                        prior.isFinalAttempt == attempt.isFinalAttempt &&
                        prior.selectedOptionId == attempt.selectedOptionId
                ) { "Attempt request ID was reused with different answer data" }
            }
            progressJson(learnerId, expectedResetGeneration)
        }
    }

    suspend fun reset(learnerId: String): String {
        requireLearnerId(learnerId)
        return progressMutationMutex.withLock {
            // Preserve adult-observed guided-task records (isCorrect == null).
            // The tombstone excludes all pre-reset rows from practice progress,
            // while only scored practice attempts are physically removed.
            val currentAttempts = learningAttemptDao.observeForLearner(learnerId).first()
                .filter { it.contentPackId == WEB_CONTENT_PACK_ID }
            legacySnapshotDao.resetPracticeAndDeleteWebPractice(
                LegacyProgressSnapshotEntity(
                    learnerId = learnerId,
                    answered = 0,
                    correct = 0,
                    bestStreak = 0,
                    attempts = 0,
                    seenJson = "[]",
                    needsReviewJson = "[]",
                    baselineAttemptIdsJson = JSONArray().apply {
                        currentAttempts.forEach { put(it.attemptId) }
                    }.toString(),
                    importedAtEpochMillis = nextAttemptTimestamp()
                )
            )
            progressJson(learnerId)
        }
    }


    private fun advanceAttemptTimestamp(minimum: Long) {
        while (true) {
            val previous = lastAttemptTimestamp.get()
            if (previous >= minimum || lastAttemptTimestamp.compareAndSet(previous, minimum)) return
        }
    }

    private fun nextAttemptTimestamp(): Long {
        val now = nowEpochMillis().coerceAtLeast(0L)
        while (true) {
            val previous = lastAttemptTimestamp.get()
            val next = maxOf(now, previous + 1L)
            if (lastAttemptTimestamp.compareAndSet(previous, next)) return next
        }
    }

    private suspend fun ensureProfiles() {
        learnerProfileDao.insertDefaultsIfMissing(
            listOf(
                LearnerProfileEntity("ali", "Ali", "KG2"),
                LearnerProfileEntity("aboudy", "Aboudy", "Grade 2")
            )
        )
    }

    private fun requireLearnerId(learnerId: String) {
        require(learnerId == "ali" || learnerId == "aboudy") { "Unknown learner" }
    }

    private fun activitiesFor(learnerId: String): List<JSONObject> {
        val root = library ?: synchronized(this) {
            library ?: JSONObject(libraryTextSource.readText()).also { library = it }
        }
        val activities = root.optJSONArray("activities") ?: error("Learner library has no activities")
        return (0 until activities.length()).mapNotNull { activities.optJSONObject(it) }
            .filter { it.optString("profile") == learnerId }
    }

    private fun libraryVersion(): String =
        (library ?: JSONObject(libraryTextSource.readText()).also { library = it })
            .optString("version", "asset-v1").take(80)

    private suspend fun progressJson(learnerId: String, acceptedResetGeneration: Long? = null): String {
        val baseline = legacySnapshotDao.findForLearner(learnerId)
        val oldSeen = readStringSet(baseline?.seenJson)
        val oldNeedsReview = readStringSet(baseline?.needsReviewJson).intersect(oldSeen)
        val oldBaselineIds = readStringSet(baseline?.baselineAttemptIdsJson, maxLength = null)
        val allAttempts = learningAttemptDao.observeForLearner(learnerId).first()
        val newAttempts = allAttempts.filter {
            it.contentPackId == WEB_CONTENT_PACK_ID && it.attemptId !in oldBaselineIds
        }
        val completed = newAttempts.filter { it.isCorrect != null && it.isFinalAttempt }
        val latest = completed.groupBy { it.activityId }.mapValues { (_, rows) ->
            rows.maxWithOrNull(
                compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }.thenBy { it.attemptId }
            )
        }
        val answered = (baseline?.answered ?: 0) + completed.size
        val correct = (baseline?.correct ?: 0) + completed.count { it.isCorrect == true }
        val seen = oldSeen.toMutableSet().apply { addAll(completed.map { it.activityId }) }
        val needsReview = oldNeedsReview.toMutableSet()
        latest.forEach { (activityId, attempt) ->
            if (attempt?.isCorrect == true) needsReview -= activityId else needsReview += activityId
        }
        val ordered = completed.sortedWith(
            compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }.thenBy { it.attemptId }
        )
        var streak = 0
        var newBestStreak = 0
        ordered.forEach {
            if (it.isCorrect == true) {
                streak++
                newBestStreak = maxOf(newBestStreak, streak)
            } else {
                streak = 0
            }
        }
        return JSONObject()
            .put("answered", answered.coerceAtLeast(0))
            .put("correct", correct.coerceIn(0, answered.coerceAtLeast(0)))
            .put("bestStreak", maxOf(baseline?.bestStreak ?: 0, newBestStreak))
            .put("attempts", (baseline?.attempts ?: 0) + newAttempts.count { it.isCorrect != null })
            .put("resetGeneration", acceptedResetGeneration ?: baseline?.resetGeneration ?: 0L)
            .put("seen", JSONArray(seen.sorted()))
            .put("needsReview", JSONArray(needsReview.sorted()))
            .toString()
    }

    private fun parseLegacySnapshot(raw: String?): SnapshotValues? {
        if (raw.isNullOrBlank() || raw.length > 250_000) return null
        return runCatching {
            val value = JSONObject(raw)
            fun count(key: String): Int = value.optLong(key, 0L).coerceIn(0L, 10_000_000L).toInt()
            val answered = count("answered")
            val attempts = maxOf(answered, count("attempts"))
            val seen = readStringSet(value.optJSONArray("seen")?.toString())
            val needsReview = readStringSet(value.optJSONArray("needsReview")?.toString()).intersect(seen)
            SnapshotValues(
                answered = answered,
                correct = count("correct").coerceAtMost(answered),
                bestStreak = count("bestStreak"),
                attempts = attempts,
                seen = seen,
                needsReview = needsReview
            )
        }.getOrNull()
    }

    private fun summarizeExistingAttempts(attempts: List<LearningAttemptEntity>): SnapshotValues {
        val completed = attempts.filter { it.isCorrect != null && it.isFinalAttempt }
        val latest = completed.groupBy { it.activityId }.mapValues { (_, rows) ->
            rows.maxWithOrNull(
                compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }.thenBy { it.attemptId }
            )
        }
        val ordered = latest.values.filterNotNull().sortedWith(
            compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }.thenBy { it.attemptId }
        )
        var streak = 0
        var best = 0
        ordered.forEach {
            if (it.isCorrect == true) {
                streak++
                best = maxOf(best, streak)
            } else {
                streak = 0
            }
        }
        return SnapshotValues(
            answered = latest.size,
            correct = latest.values.count { it?.isCorrect == true },
            bestStreak = best,
            attempts = attempts.count { it.isCorrect != null },
            seen = latest.keys,
            needsReview = latest.filterValues { it?.isCorrect == false }.keys
        )
    }

    private fun readStringSet(raw: String?, maxLength: Int? = 250_000): Set<String> {
        if (raw.isNullOrBlank() || (maxLength != null && raw.length > maxLength)) return emptySet()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optString(index).takeIf {
                    it.isNotBlank() && it.length <= 160 && it != "null"
                }
            }.toSet()
        }.getOrDefault(emptySet())
    }

    private companion object {
        const val WEB_CONTENT_PACK_ID = "web-learning-library"
        const val LEGACY_STORAGE_UNAVAILABLE = "__AAS2_LEGACY_STORAGE_UNAVAILABLE__"
    }

    private data class SnapshotValues(
        val answered: Int,
        val correct: Int,
        val bestStreak: Int,
        val attempts: Int,
        val seen: Set<String>,
        val needsReview: Set<String>
    )
}
