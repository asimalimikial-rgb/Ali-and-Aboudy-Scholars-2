package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearningAttemptEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpacedReviewSchedulerTest {
    private fun attempt(
        id: String,
        correct: Boolean?,
        time: Long,
        learner: String = "ali",
        skill: String = "phonics-a",
        hint: Boolean = false
    ) = LearningAttemptEntity(
        attemptId = id,
        learnerId = learner,
        activityId = "activity-$id",
        skillId = skill,
        isCorrect = correct,
        usedHint = hint,
        createdAtEpochMillis = time,
        contentPackId = "kg2-pack"
    )

    @Test
    fun sessionQueuePrioritizesDueThenUnseenThenFutureReview() {
        val result = SpacedReviewScheduler.orderSkillsForSession(
            skillIds = listOf("future", "unseen", "due", "unseen"),
            learnerId = "ali",
            attempts = listOf(
                attempt("future-correct", true, 100, skill = "future"),
                attempt("due-wrong", false, 200, skill = "due")
            ),
            nowEpochMillis = 300
        )

        assertEquals(listOf("due", "unseen", "future"), result)
    }

    @Test
    fun noScoredHistoryHasNoSchedule() {
        assertNull(
            SpacedReviewScheduler.scheduleForSkill(
                "ali", "phonics-a",
                listOf(attempt("pending", null, 100)),
                nowEpochMillis = 1_000
            )
        )
    }

    @Test
    fun incorrectAnswerIsDueImmediately() {
        val result = SpacedReviewScheduler.scheduleForSkill(
            "ali", "phonics-a",
            listOf(attempt("wrong", false, 100)),
            nowEpochMillis = 900
        )!!

        assertEquals(900L, result.nextReviewAtEpochMillis)
        assertEquals(0, result.intervalDays)
        assertEquals(SpacedReviewScheduler.Reason.WRONG_ANSWER, result.reason)
    }

    @Test
    fun correctAnswerWithHintUsesShortInterval() {
        val result = SpacedReviewScheduler.scheduleForSkill(
            "ali", "phonics-a",
            listOf(attempt("hinted", true, 100, hint = true)),
            nowEpochMillis = 900
        )!!

        assertEquals(1, result.intervalDays)
        assertEquals(100L + SpacedReviewScheduler.DAY_MILLIS, result.nextReviewAtEpochMillis)
        assertEquals(SpacedReviewScheduler.Reason.CORRECT_WITH_HINT, result.reason)
    }

    @Test
    fun independentCorrectStreakExpandsReviewInterval() {
        val day = SpacedReviewScheduler.DAY_MILLIS
        val result = SpacedReviewScheduler.scheduleForSkill(
            "ali", "phonics-a",
            listOf(
                attempt("one", true, 10),
                attempt("two", true, 20),
                attempt("three", true, 30)
            ),
            nowEpochMillis = 100
        )!!

        assertEquals(3, result.consecutiveIndependentCorrect)
        assertEquals(7, result.intervalDays)
        assertEquals(30L + 7L * day, result.nextReviewAtEpochMillis)
    }

    @Test
    fun hintOrWrongAnswerBreaksIndependentStreak() {
        val result = SpacedReviewScheduler.scheduleForSkill(
            "ali", "phonics-a",
            listOf(
                attempt("one", true, 10),
                attempt("two", true, 20),
                attempt("hint", true, 30, hint = true),
                attempt("last", true, 40)
            ),
            nowEpochMillis = 100
        )!!

        assertEquals(1, result.consecutiveIndependentCorrect)
        assertEquals(1, result.intervalDays)
    }

    @Test
    fun otherLearnersAndSkillsNeverAffectSchedule() {
        val result = SpacedReviewScheduler.scheduleForSkill(
            "ali", "phonics-a",
            listOf(
                attempt("other-child", true, 10, learner = "aboudy"),
                attempt("other-skill", true, 20, skill = "counting"),
                attempt("own", true, 30)
            ),
            nowEpochMillis = 100
        )!!

        assertEquals(1, result.consecutiveIndependentCorrect)
        assertEquals("ali", result.learnerId)
        assertEquals("phonics-a", result.skillId)
    }
}
