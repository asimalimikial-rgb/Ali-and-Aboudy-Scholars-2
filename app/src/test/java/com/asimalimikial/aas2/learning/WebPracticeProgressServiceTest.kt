package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearnerProfileDao
import com.asimalimikial.aas2.data.LearnerProfileEntity
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.LearningAttemptEntity
import com.asimalimikial.aas2.data.LegacyProgressSnapshotDao
import com.asimalimikial.aas2.data.LegacyProgressSnapshotEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class WebPracticeProgressServiceTest {
    private class Profiles : LearnerProfileDao {
        private val rows = mutableListOf(
            LearnerProfileEntity("ali", "Ali", "KG2"),
            LearnerProfileEntity("aboudy", "Aboudy", "Grade 2")
        )
        override fun observeProfiles(): Flow<List<LearnerProfileEntity>> = flowOf(rows.toList())
        override suspend fun insertDefaultsIfMissing(profiles: List<LearnerProfileEntity>) {
            profiles.forEach { if (rows.none { row -> row.learnerId == it.learnerId }) rows += it }
        }
        override suspend fun findById(learnerId: String): LearnerProfileEntity? =
            rows.firstOrNull { it.learnerId == learnerId }
    }

    private class Attempts(initial: List<LearningAttemptEntity> = emptyList()) : LearningAttemptDao {
        val rows = initial.toMutableList()
        var resetGenerationLookup: (String) -> Long? = { null }
        var afterGenerationAccepted: (() -> Unit)? = null
        override suspend fun insert(attempt: LearningAttemptEntity) { rows += attempt }
        override suspend fun insertIfAbsent(attempt: LearningAttemptEntity): Long {
            if (rows.any { it.attemptId == attempt.attemptId }) return -1L
            rows += attempt
            return rows.size.toLong()
        }
        override suspend fun currentResetGeneration(learnerId: String): Long? = resetGenerationLookup(learnerId)
        override suspend fun insertIfResetGenerationMatches(
            attempt: LearningAttemptEntity,
            expectedResetGeneration: Long
        ): Long {
            if ((resetGenerationLookup(attempt.learnerId) ?: 0L) != expectedResetGeneration) return -2L
            val inserted = insertIfAbsent(attempt)
            afterGenerationAccepted?.invoke()
            return inserted
        }
        override suspend fun findByAttemptId(attemptId: String): LearningAttemptEntity? =
            rows.firstOrNull { it.attemptId == attemptId }
        override suspend fun deletePracticeForLearner(learnerId: String) {
            rows.removeAll {
                it.learnerId == learnerId &&
                    it.contentPackId == "web-learning-library" &&
                    it.isCorrect != null
            }
        }
        override fun observeForLearner(learnerId: String): Flow<List<LearningAttemptEntity>> =
            flowOf(rows.filter { it.learnerId == learnerId }.toList())
        override fun observeForLearnerAndSkill(learnerId: String, skillId: String): Flow<List<LearningAttemptEntity>> =
            flowOf(rows.filter { it.learnerId == learnerId && it.skillId == skillId }.toList())
        override suspend fun countForLearner(learnerId: String): Int = rows.count { it.learnerId == learnerId }
        override suspend fun countScoredAttemptsForSkill(learnerId: String, skillId: String): Int =
            rows.count { it.learnerId == learnerId && it.skillId == skillId && it.isCorrect != null }
    }

    private class Snapshots(private val attempts: Attempts? = null) : LegacyProgressSnapshotDao {
        private val rows = mutableMapOf<String, LegacyProgressSnapshotEntity>()
        init {
            attempts?.resetGenerationLookup = { learnerId -> rows[learnerId]?.resetGeneration }
        }
        override suspend fun insertIfAbsent(snapshot: LegacyProgressSnapshotEntity): Long {
            if (rows.containsKey(snapshot.learnerId)) return -1L
            rows[snapshot.learnerId] = snapshot
            return 1L
        }
        override suspend fun replace(snapshot: LegacyProgressSnapshotEntity) { rows[snapshot.learnerId] = snapshot }
        override suspend fun resetPracticeAndDeleteWebPractice(snapshot: LegacyProgressSnapshotEntity) {
            val nextGeneration = (rows[snapshot.learnerId]?.resetGeneration ?: 0L) + 1L
            rows[snapshot.learnerId] = snapshot.copy(resetGeneration = nextGeneration)
            deleteScoredWebPractice(snapshot.learnerId)
        }
        override suspend fun deleteScoredWebPractice(learnerId: String) {
            attempts?.deletePracticeForLearner(learnerId)
        }
        override suspend fun findForLearner(learnerId: String): LegacyProgressSnapshotEntity? = rows[learnerId]
        override suspend fun deleteForLearner(learnerId: String) { rows.remove(learnerId) }
        fun advanceGenerationForTest(learnerId: String) {
            val current = rows[learnerId] ?: return
            rows[learnerId] = current.copy(resetGeneration = current.resetGeneration + 1L)
        }
    }

    private fun service(
        attempts: Attempts = Attempts(),
        snapshots: Snapshots = Snapshots(attempts)
    ) = WebPracticeProgressService(
        learnerProfileDao = Profiles(),
        learningAttemptDao = attempts,
        legacySnapshotDao = snapshots,
        libraryTextSource = LearnerLibraryTextSource {
            """{"version":"test-1","activities":[{"id":"q1","profile":"ali","skillId":"counting","options":[{"id":"one"},{"id":"two"}],"answer":"two","correct":"Correct","incorrect":"Try again"}]}"""
        },
        nowEpochMillis = { 1000L },
        attemptIdFactory = { "unused" }
    )

    @Test
    fun importsLegacySnapshotOnceThenPersistsNewAttemptsIdempotently() = runBlocking<Unit> {
        val attempts = Attempts(
            listOf(
                LearningAttemptEntity("old-room-1", "ali", "old-question", "counting", true, false, 100L, contentPackId = "web-learning-library")
            )
        )
        val snapshots = Snapshots(attempts)
        val service = service(attempts, snapshots)
        val legacy = """{"answered":3,"correct":2,"bestStreak":2,"attempts":4,"seen":["old-question"],"needsReview":[]}"""

        val initial = service.synchronize("ali", legacy)
        assertEquals(3, org.json.JSONObject(initial).getInt("answered"))
        assertEquals(2, org.json.JSONObject(initial).getInt("correct"))
        assertEquals(4, org.json.JSONObject(initial).getInt("attempts"))

        service.synchronize("ali", """{"answered":99,"correct":99,"attempts":99}""")
        assertEquals(3, org.json.JSONObject(service.synchronize("ali", legacy)).getInt("answered"))

        val first = service.submitAttempt("ali", "q1", "two", false, "request-000001")
        assertEquals(4, org.json.JSONObject(first).getInt("answered"))
        assertEquals(3, org.json.JSONObject(first).getInt("correct"))
        assertEquals(5, org.json.JSONObject(first).getInt("attempts"))

        val replay = service.submitAttempt("ali", "q1", "two", false, "request-000001")
        assertEquals(5, org.json.JSONObject(replay).getInt("attempts"))
        assertEquals(2, attempts.rows.size)
    }

    @Test
    fun invalidOptionAndCrossLearnerActivityAreRejected() = runBlocking<Unit> {
        val service = service()
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { service.submitAttempt("ali", "q1", "missing", false, "request-000002") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { service.submitAttempt("aboudy", "q1", "two", false, "request-000003") }
        }
    }

    @Test
    fun resetRemovesOnlySelectedLearnersPracticeData() = runBlocking<Unit> {
        val attempts = Attempts(
            listOf(
                LearningAttemptEntity("ali-1", "ali", "q1", "counting", true, false, 100L, contentPackId = "web-learning-library"),
                LearningAttemptEntity("aboudy-1", "aboudy", "q1", "counting", false, false, 101L, contentPackId = "web-learning-library"),
                LearningAttemptEntity("ali-native-1", "ali", "native-q1", "science", true, false, 101L, contentPackId = "aas2-kg2-foundation"),
                LearningAttemptEntity("ali-guided", "ali", "guided-1", "handwriting", null, false, 102L, feedbackText = "Held pencil with a stable grip")
            )
        )
        val snapshots = Snapshots(attempts)
        val service = service(attempts, snapshots)
        service.synchronize("ali", null)
        service.synchronize("aboudy", null)
        val reset = org.json.JSONObject(service.reset("ali"))

        assertEquals(0, reset.getInt("answered"))
        assertEquals(1, reset.getLong("resetGeneration"))
        assertTrue(attempts.rows.none { it.learnerId == "ali" && it.contentPackId == "web-learning-library" && it.isCorrect != null })
        assertTrue(attempts.rows.any { it.attemptId == "ali-native-1" && it.isCorrect == true })
        assertTrue(attempts.rows.any { it.learnerId == "ali" && it.activityId == "guided-1" && it.feedbackText == "Held pencil with a stable grip" })
        attempts.rows += LearningAttemptEntity(
            "ali-guided-after-reset", "ali", "guided-2", "handwriting", null, false, 103L,
            contentPackId = "aas2-kg2-foundation", feedbackText = "Writes letters independently"
        )
        val afterGuidedObservation = org.json.JSONObject(service.synchronize("ali", ""))
        assertEquals(0, afterGuidedObservation.getInt("attempts"))
        assertTrue(attempts.rows.any { it.learnerId == "aboudy" })
        val tombstone = snapshots.findForLearner("ali")
        assertTrue(tombstone != null)
        assertEquals(0, tombstone?.answered)
        assertTrue(snapshots.findForLearner("aboudy") != null)
        val afterRetry = org.json.JSONObject(
            service.synchronize("ali", """{"answered":9,"correct":9,"bestStreak":9,"attempts":12,"seen":["q1"],"needsReview":[]}""")
        )
        assertEquals(0, afterRetry.getInt("answered"))
        assertEquals(0, afterRetry.getInt("attempts"))
    }
    @Test
    fun restartedServiceAdvancesAttemptClockPastPersistedResetGeneration() = runBlocking<Unit> {
        val attempts = Attempts()
        val snapshots = Snapshots(attempts)
        val firstService = service(attempts, snapshots)
        firstService.synchronize("ali", null)
        firstService.reset("ali")

        // Simulate a new process whose wall clock is still at the earlier test time.
        val restartedService = service(attempts, snapshots)
        restartedService.synchronize("ali", "")
        val result = org.json.JSONObject(
            restartedService.submitAttempt("ali", "q1", "two", false, "request-after-restart", expectedResetGeneration = 1L)
        )
        assertEquals(1, result.getInt("answered"))
        assertEquals(1, result.getInt("correct"))
    }

    @Test
    fun attemptFromBeforeResetIsRejectedEvenIfItReachesRoomAfterReset() = runBlocking<Unit> {
        val attempts = Attempts()
        val snapshots = Snapshots(attempts)
        val service = service(attempts, snapshots)
        service.synchronize("ali", null)
        service.reset("ali")

        val failure = assertThrows(IllegalStateException::class.java) {
            runBlocking {
                service.submitAttempt(
                    "ali", "q1", "two", false, "request-stale-after-reset",
                    expectedResetGeneration = 0L
                )
            }
        }
        assertTrue(failure.message.orEmpty().contains("Practice session expired after progress reset"))
        assertTrue(attempts.rows.none { it.attemptId == "web-request-stale-after-reset" })
        assertEquals(1L, snapshots.findForLearner("ali")?.resetGeneration)
    }

    @Test
    fun submitResponseKeepsGenerationThatAcceptedAttemptDuringInterleavedReset() = runBlocking<Unit> {
        val attempts = Attempts()
        val snapshots = Snapshots(attempts)
        val service = service(attempts, snapshots)
        service.synchronize("ali", null)
        attempts.afterGenerationAccepted = { snapshots.advanceGenerationForTest("ali") }

        val response = org.json.JSONObject(
            service.submitAttempt("ali", "q1", "two", false, "request-generation-race", expectedResetGeneration = 0L)
        )

        assertEquals(0L, response.getLong("resetGeneration"))
        assertEquals(1L, snapshots.findForLearner("ali")?.resetGeneration)
    }

    @Test
    fun intermediateWrongRetryIsStoredButDoesNotCountAsCompletedQuestion() = runBlocking<Unit> {
        val attempts = Attempts()
        val service = service(attempts)
        val first = org.json.JSONObject(
            service.submitAttempt("ali", "q1", "one", false, "request-000004", isFinalAttempt = false)
        )
        assertEquals(0, first.getInt("answered"))
        assertEquals(0, first.getInt("correct"))
        assertEquals(1, first.getInt("attempts"))

        val second = org.json.JSONObject(
            service.submitAttempt("ali", "q1", "two", false, "request-000005", isFinalAttempt = true)
        )
        assertEquals(1, second.getInt("answered"))
        assertEquals(1, second.getInt("correct"))
        assertEquals(2, second.getInt("attempts"))
        assertEquals(2, attempts.rows.size)
    }

    @Test
    fun retryWithChangedHintStateReusesTheCommittedAttempt() = runBlocking<Unit> {
        val attempts = Attempts()
        val service = service(attempts)
        val first = org.json.JSONObject(service.submitAttempt("ali", "q1", "two", false, "request-hint-0001"))
        val replay = org.json.JSONObject(service.submitAttempt("ali", "q1", "two", true, "request-hint-0001"))
        assertEquals(1, first.getInt("answered"))
        assertEquals(1, replay.getInt("answered"))
        assertEquals(1, replay.getInt("attempts"))
        assertEquals(1, attempts.rows.size)
        assertEquals(false, attempts.rows.single().usedHint)
    }

    @Test
    fun largeInternalBaselineDoesNotDoubleCountCapturedRoomAttempts() = runBlocking<Unit> {
        val oldAttempts = (0 until 7_000).map { index ->
            LearningAttemptEntity(
                attemptId = "legacy-" + index.toString().padStart(29, '0'),
                learnerId = "ali",
                activityId = "legacy-question-$index",
                skillId = "counting",
                isCorrect = true,
                usedHint = false,
                createdAtEpochMillis = index.toLong(),
                contentPackId = "web-learning-library"
            )
        }
        val attempts = Attempts(oldAttempts)
        val snapshots = Snapshots(attempts)
        val service = service(attempts, snapshots)
        val result = org.json.JSONObject(service.synchronize("ali", null))
        val baseline = snapshots.findForLearner("ali")?.baselineAttemptIdsJson.orEmpty()
        assertTrue(baseline.length > 250_000)
        assertEquals(7_000, result.getInt("answered"))
        assertEquals(7_000, result.getInt("correct"))
        assertEquals(7_000, result.getInt("attempts"))
    }

    @Test
    fun roomOnlyMigrationCollapsesHistoricalRetriesByLatestActivityResult() = runBlocking<Unit> {
        val attempts = Attempts(
            listOf(
                LearningAttemptEntity("old-wrong", "ali", "q1", "counting", false, false, 100L, contentPackId = "web-learning-library"),
                LearningAttemptEntity("old-correct", "ali", "q1", "counting", true, false, 200L, contentPackId = "web-learning-library")
            )
        )
        val result = org.json.JSONObject(service(attempts).synchronize("ali", null))
        assertEquals(1, result.getInt("answered"))
        assertEquals(1, result.getInt("correct"))
        assertEquals(2, result.getInt("attempts"))
        assertEquals(1, result.getJSONArray("seen").length())
    }

}
