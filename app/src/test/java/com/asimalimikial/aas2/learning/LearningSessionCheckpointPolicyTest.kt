package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearningSessionCheckpoint
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningSessionCheckpointPolicyTest {
    private val available = setOf("activity-1", "activity-2", "activity-3")

    private fun checkpoint(
        learnerId: String = "ali",
        packId: String = "kg2-pack",
        version: String = "1.0",
        activityIds: List<String> = listOf("activity-1", "activity-2"),
        currentId: String? = "activity-2",
        index: Int = 1
    ) = LearningSessionCheckpoint(
        learnerId = learnerId,
        contentPackId = packId,
        contentPackVersion = version,
        activityIds = activityIds,
        currentActivityId = currentId,
        currentActivityIndex = index,
        updatedAtEpochMillis = 100L
    )

    @Test
    fun restoresSameLearnerPackVersionAndActivityPosition() {
        assertTrue(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(), "ali", "kg2-pack", "1.0", available
            )
        )
    }

    @Test
    fun rejectsCheckpointFromAnotherLearner() {
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(learnerId = "aboudy"), "ali", "kg2-pack", "1.0", available
            )
        )
    }

    @Test
    fun rejectsChangedContentPackVersion() {
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(), "ali", "kg2-pack", "2.0", available
            )
        )
    }

    @Test
    fun rejectsMissingOrDuplicateActivityIds() {
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(activityIds = listOf("activity-1", "missing")),
                "ali", "kg2-pack", "1.0", available
            )
        )
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(activityIds = listOf("activity-1", "activity-1"), currentId = "activity-1", index = 1),
                "ali", "kg2-pack", "1.0", available
            )
        )
    }

    @Test
    fun rejectsMismatchedCurrentActivityAndIndex() {
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(currentId = "activity-1", index = 1),
                "ali", "kg2-pack", "1.0", available
            )
        )
    }

    @Test
    fun acceptsSavedLessonCursorWithoutAnOpenQuestion() {
        assertTrue(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(currentId = null, index = -1),
                "ali", "kg2-pack", "1.0", available
            )
        )
    }

    @Test
    fun rejectsAQueueThatNoLongerMatchesTheCanonicalLessonOrder() {
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(),
                "ali", "kg2-pack", "1.0", available,
                expectedActivityIds = listOf("activity-2", "activity-1")
            )
        )
        assertFalse(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(),
                "ali", "kg2-pack", "1.0", available,
                expectedActivityIds = listOf("activity-1", "activity-3")
            )
        )
        assertTrue(
            LearningSessionCheckpointPolicy.isRestorable(
                checkpoint(),
                "ali", "kg2-pack", "1.0", available,
                expectedActivityIds = listOf("activity-1", "activity-2")
            )
        )
    }
}
