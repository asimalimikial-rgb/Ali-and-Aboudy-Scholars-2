package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.content.ActivityDefinition
import com.asimalimikial.aas2.content.AnswerOption
import com.asimalimikial.aas2.content.SkillDefinition
import com.asimalimikial.aas2.data.LearningAttemptEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LearningCoachRecommendationEngineTest {
    private fun skill(id: String) = SkillDefinition(
        skillId = id,
        learnerPath = "KG2",
        domain = "English",
        observableOutcome = "Practises $id",
        sourceReferenceIds = listOf("test-source")
    )

    private fun activity(id: String, skillId: String, language: String = "en") = ActivityDefinition(
        activityId = id,
        skillId = skillId,
        activityType = "SINGLE_CHOICE",
        language = language,
        prompt = "Choose an answer",
        options = listOf(AnswerOption("a", "A"), AnswerOption("b", "B")),
        correctOptionId = "b",
        feedbackCorrect = "Well done",
        feedbackIncorrect = "Try again",
        difficulty = 1
    )

    private fun attempt(
        id: String,
        activityId: String,
        skillId: String,
        correct: Boolean,
        time: Long,
        learnerId: String = "ali",
        packId: String = "kg2-pack",
        hint: Boolean = false
    ) = LearningAttemptEntity(
        attemptId = id,
        learnerId = learnerId,
        activityId = activityId,
        skillId = skillId,
        isCorrect = correct,
        usedHint = hint,
        createdAtEpochMillis = time,
        contentPackId = packId
    )

    @Test
    fun twiceMissedActivityTakesPriorityOverUnseenContent() {
        val result = LearningCoachRecommendationEngine.recommend(
            learnerId = "ali",
            contentPackId = "kg2-pack",
            skills = listOf(skill("phonics"), skill("counting")),
            activities = listOf(activity("phonics-a", "phonics"), activity("count-1", "counting")),
            attempts = listOf(
                attempt("wrong-1", "phonics-a", "phonics", false, 10),
                attempt("wrong-2", "phonics-a", "phonics", false, 20)
            ),
            nowEpochMillis = 100
        )

        assertEquals("phonics", result?.skillId)
        assertEquals("phonics-a", result?.activityId)
        assertEquals(
            LearningCoachRecommendationEngine.Action.REVIEW_MISSED_ACTIVITY,
            result?.action
        )
    }

    @Test
    fun dueReviewTakesPriorityOverUnseenSkill() {
        val result = LearningCoachRecommendationEngine.recommend(
            learnerId = "ali",
            contentPackId = "kg2-pack",
            skills = listOf(skill("phonics"), skill("counting")),
            activities = listOf(activity("phonics-a", "phonics"), activity("count-1", "counting")),
            attempts = listOf(attempt("wrong", "phonics-a", "phonics", false, 10)),
            nowEpochMillis = 100
        )

        assertEquals("phonics", result?.skillId)
        assertEquals(LearningCoachRecommendationEngine.Action.REVIEW_DUE_SKILL, result?.action)
    }

    @Test
    fun unseenSkillIsSuggestedBeforeFutureDatedPractice() {
        val result = LearningCoachRecommendationEngine.recommend(
            learnerId = "ali",
            contentPackId = "kg2-pack",
            skills = listOf(skill("phonics"), skill("counting")),
            activities = listOf(activity("phonics-a", "phonics"), activity("count-1", "counting")),
            attempts = listOf(
                attempt("hinted", "phonics-a", "phonics", true, 10, hint = true)
            ),
            nowEpochMillis = 1_000
        )

        assertEquals("counting", result?.skillId)
        assertEquals(LearningCoachRecommendationEngine.Action.START_UNSEEN_SKILL, result?.action)
    }

    @Test
    fun siblingAttemptsDoNotAffectSelectedLearnersRecommendation() {
        val result = LearningCoachRecommendationEngine.recommend(
            learnerId = "ali",
            contentPackId = "kg2-pack",
            skills = listOf(skill("phonics")),
            activities = listOf(activity("phonics-a", "phonics")),
            attempts = listOf(
                attempt("aboudy-wrong", "phonics-a", "phonics", false, 10, learnerId = "aboudy")
            ),
            nowEpochMillis = 100
        )

        assertEquals("phonics", result?.skillId)
        assertEquals(LearningCoachRecommendationEngine.Action.START_UNSEEN_SKILL, result?.action)
    }

    @Test
    fun masteredSkillWithoutDueReviewProducesNoRecommendation() {
        val result = LearningCoachRecommendationEngine.recommend(
            learnerId = "ali",
            contentPackId = "kg2-pack",
            skills = listOf(skill("phonics")),
            activities = listOf(activity("phonics-a", "phonics")),
            attempts = listOf(
                attempt("one", "phonics-a", "phonics", false, 10),
                attempt("two", "phonics-a", "phonics", true, 20),
                attempt("three", "phonics-a", "phonics", true, 30),
                attempt("four", "phonics-a", "phonics", true, 40),
                attempt("five", "phonics-a", "phonics", true, 50)
            ),
            nowEpochMillis = 100
        )

        assertNull(result)
    }
}
