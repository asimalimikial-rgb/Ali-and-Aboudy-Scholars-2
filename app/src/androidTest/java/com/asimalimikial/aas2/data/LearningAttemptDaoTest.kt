package com.asimalimikial.aas2.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningAttemptDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun attemptsAreVisibleOnlyToTheirOwnLearner() = runBlocking {
        database.learnerProfileDao().insertDefaultsIfMissing(
            listOf(
                LearnerProfileEntity("ali", "Ali", "KG2"),
                LearnerProfileEntity("aboudy", "Aboudy", "Grade 2")
            )
        )

        database.learningAttemptDao().insert(
            LearningAttemptEntity(
                attemptId = "ali-attempt-1",
                learnerId = "ali",
                activityId = "ali-activity-1",
                skillId = "ali.math.counting.001",
                isCorrect = true,
                usedHint = false,
                createdAtEpochMillis = 1_000L
            )
        )
        database.learningAttemptDao().insert(
            LearningAttemptEntity(
                attemptId = "aboudy-attempt-1",
                learnerId = "aboudy",
                activityId = "aboudy-activity-1",
                skillId = "aboudy.math.place-value.001",
                isCorrect = false,
                usedHint = true,
                createdAtEpochMillis = 2_000L
            )
        )

        val aliAttempts = database.learningAttemptDao()
            .observeForLearner("ali")
            .first()
        val aboudyAttempts = database.learningAttemptDao()
            .observeForLearner("aboudy")
            .first()

        assertEquals(listOf("ali-attempt-1"), aliAttempts.map { it.attemptId })
        assertTrue(aliAttempts.single().isFinalAttempt)
        assertEquals(listOf("aboudy-attempt-1"), aboudyAttempts.map { it.attemptId })
        assertEquals(1, database.learningAttemptDao().countForLearner("ali"))
        assertEquals(1, database.learningAttemptDao().countForLearner("aboudy"))
    }

    @Test
    fun attemptForUnknownLearnerIsRejectedByForeignKey() = runBlocking {
        try {
            database.learningAttemptDao().insert(
                LearningAttemptEntity(
                    attemptId = "orphan-attempt",
                    learnerId = "unknown-learner",
                    activityId = "activity-1",
                    skillId = "skill-1",
                    isCorrect = true,
                    usedHint = false,
                    createdAtEpochMillis = 3_000L
                )
            )
            fail("An attempt without a learner profile must be rejected")
        } catch (_: SQLiteConstraintException) {
            // Expected: the learnerId foreign key protects data integrity.
        }
    }
    @Test
    fun resetGenerationAndScoredAttemptDeletionAreAtomicAndRejectStaleSessions() = runBlocking {
        val profiles = database.learnerProfileDao()
        profiles.insertDefaultsIfMissing(
            listOf(
                LearnerProfileEntity("ali", "Ali", "KG2"),
                LearnerProfileEntity("aboudy", "Aboudy", "Grade 2")
            )
        )
        val snapshots = database.legacyProgressSnapshotDao()
        val attempts = database.learningAttemptDao()
        val baseline = LegacyProgressSnapshotEntity(
            learnerId = "ali",
            answered = 0,
            correct = 0,
            bestStreak = 0,
            attempts = 0,
            seenJson = "[]",
            needsReviewJson = "[]",
            baselineAttemptIdsJson = "[]",
            importedAtEpochMillis = 10L
        )
        snapshots.insertIfAbsent(baseline)

        val beforeReset = LearningAttemptEntity(
            attemptId = "web-before-reset",
            learnerId = "ali",
            activityId = "q1",
            skillId = "counting",
            isCorrect = true,
            usedHint = false,
            createdAtEpochMillis = 11L,
            contentPackId = "web-learning-library"
        )
        assertTrue(attempts.insertIfResetGenerationMatches(beforeReset, 0L) > 0L)

        val nativeAttempt = LearningAttemptEntity(
            attemptId = "native-before-reset",
            learnerId = "ali",
            activityId = "native-q1",
            skillId = "science",
            isCorrect = true,
            usedHint = false,
            createdAtEpochMillis = 12L,
            contentPackId = "aas2-kg2-foundation"
        )
        val guidedObservation = LearningAttemptEntity(
            attemptId = "guided-before-reset",
            learnerId = "ali",
            activityId = "guided-q1",
            skillId = "handwriting",
            isCorrect = null,
            usedHint = false,
            createdAtEpochMillis = 13L
        )
        attempts.insert(nativeAttempt)
        attempts.insert(guidedObservation)

        snapshots.resetPracticeAndDeleteWebPractice(baseline)
        assertEquals(1L, snapshots.findForLearner("ali")?.resetGeneration)
        assertNull(attempts.findByAttemptId(beforeReset.attemptId))
        assertEquals(nativeAttempt, attempts.findByAttemptId(nativeAttempt.attemptId))
        assertEquals(guidedObservation, attempts.findByAttemptId(guidedObservation.attemptId))

        val stale = beforeReset.copy(attemptId = "web-stale-after-reset", activityId = "q2")
        assertEquals(-2L, attempts.insertIfResetGenerationMatches(stale, 0L))
        assertNull(attempts.findByAttemptId(stale.attemptId))

        val fresh = beforeReset.copy(attemptId = "web-after-reset", activityId = "q3")
        assertTrue(attempts.insertIfResetGenerationMatches(fresh, 1L) > 0L)
        assertEquals(fresh, attempts.findByAttemptId(fresh.attemptId))
    }

    @Test
    fun webProgressSnapshotAndAttemptWritesAreIdempotentAndLearnerScoped() = runBlocking {
        val profiles = database.learnerProfileDao()
        profiles.insertDefaultsIfMissing(
            listOf(
                LearnerProfileEntity("ali", "Ali", "KG2"),
                LearnerProfileEntity("aboudy", "Aboudy", "Grade 2")
            )
        )
        val snapshots = database.legacyProgressSnapshotDao()
        val snapshot = LegacyProgressSnapshotEntity(
            learnerId = "ali",
            answered = 3,
            correct = 2,
            bestStreak = 2,
            attempts = 4,
            seenJson = """["q1","q2","q3"]""",
            needsReviewJson = """["q3"]""",
            baselineAttemptIdsJson = "[]",
            importedAtEpochMillis = 10L
        )

        assertTrue(snapshots.insertIfAbsent(snapshot) > 0L)
        assertEquals(-1L, snapshots.insertIfAbsent(snapshot))
        assertEquals(snapshot, snapshots.findForLearner("ali"))

        val guidedObservation = LearningAttemptEntity(
            attemptId = "guided-observation-0001",
            learnerId = "ali",
            activityId = "guided-task-1",
            skillId = "handwriting",
            isCorrect = null,
            usedHint = false,
            createdAtEpochMillis = 19L,
            feedbackText = "Adult observation note"
        )
        database.learningAttemptDao().insert(guidedObservation)
        val nativeScoredAttempt = LearningAttemptEntity(
            attemptId = "native-scored-0001",
            learnerId = "ali",
            activityId = "native-q1",
            skillId = "science",
            isCorrect = true,
            usedHint = false,
            createdAtEpochMillis = 18L,
            contentPackId = "aas2-kg2-foundation"
        )
        database.learningAttemptDao().insert(nativeScoredAttempt)

        val attempt = LearningAttemptEntity(
            attemptId = "web-request-0001",
            learnerId = "ali",
            activityId = "q4",
            skillId = "counting",
            isCorrect = false,
            usedHint = true,
            createdAtEpochMillis = 20L,
            isFinalAttempt = false,
            contentPackId = "web-learning-library"
        )
        assertTrue(database.learningAttemptDao().insertIfAbsent(attempt) > 0L)
        assertEquals(-1L, database.learningAttemptDao().insertIfAbsent(attempt))
        assertEquals(attempt, database.learningAttemptDao().findByAttemptId(attempt.attemptId))

        database.learningAttemptDao().deletePracticeForLearner("ali")
        snapshots.deleteForLearner("ali")
        assertNull(snapshots.findForLearner("ali"))
        val remaining = database.learningAttemptDao().observeForLearner("ali").first()
        assertEquals(setOf(guidedObservation.attemptId, nativeScoredAttempt.attemptId), remaining.map { it.attemptId }.toSet())
        assertEquals("Adult observation note", remaining.single { it.attemptId == guidedObservation.attemptId }.feedbackText)
    }

}
