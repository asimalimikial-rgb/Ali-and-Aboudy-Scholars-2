package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.content.ContentPack
import com.asimalimikial.aas2.content.ContentPackSelectionPolicy
import com.asimalimikial.aas2.content.ContentPackValidator
import com.asimalimikial.aas2.data.LearnerProfileDao
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.LearningAttemptEntity
import java.util.UUID
import kotlinx.coroutines.flow.first

/**
 * Validates the active learner/content-path pairing, evaluates the response,
 * and persists the result under that learner's ID.
 */
data class ActivitySessionRestoreState(
    val evaluation: ActivityEvaluationResult?,
    val incorrectAttempts: Int
)

class ActivitySubmissionService(
    private val learnerProfileDao: LearnerProfileDao,
    private val learningAttemptDao: LearningAttemptDao,
    private val nowEpochMillis: () -> Long = System::currentTimeMillis,
    private val attemptIdFactory: () -> String = { UUID.randomUUID().toString() }
) {
    /**
     * Restores the latest scored response for this exact learner, activity and
     * immutable content-pack version without adding a Room table or migration.
     */
    suspend fun restoreSessionState(
        learnerId: String,
        contentPack: ContentPack,
        activityId: String
    ): ActivitySessionRestoreState {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        val activity = contentPack.activities.singleOrNull { it.activityId == activityId }
            ?: throw IllegalArgumentException("Activity is not present exactly once in the content pack")

        val recent = learningAttemptDao.observeForLearner(learnerId).first()
            .asSequence()
            .filter {
                it.activityId == activityId &&
                    it.contentPackId == contentPack.packId &&
                    it.contentPackVersion == contentPack.version &&
                    it.isCorrect != null
            }
            .sortedWith(
                compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }
                    .thenBy { it.attemptId }
            )
            .toList()
            .asReversed()

        val latest = recent.firstOrNull()
            ?: return ActivitySessionRestoreState(evaluation = null, incorrectAttempts = 0)

        val incorrectStreak = recent.takeWhile { it.isCorrect == false }.size
        val restoredEvaluation = latest.selectedOptionId?.let { selectedOptionId ->
            runCatching {
                val evaluated = ActivityEvaluator.evaluate(activity, selectedOptionId)
                if (evaluated.isCorrect == latest.isCorrect) {
                    evaluated.copy(feedback = latest.feedbackText ?: evaluated.feedback)
                } else {
                    null
                }
            }.getOrNull()
        }

        return ActivitySessionRestoreState(
            evaluation = restoredEvaluation,
            incorrectAttempts = incorrectStreak
        )
    }

    suspend fun submit(
        learnerId: String,
        contentPack: ContentPack,
        activityId: String,
        selectedOptionId: String,
        usedHint: Boolean = false
    ): ActivityEvaluationResult {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }

        val learner = learnerProfileDao.findById(learnerId)
            ?: throw IllegalArgumentException("Unknown learnerId")
        require(learner.isActive) { "Inactive learner profiles cannot submit activities" }

        val expectedPath = ContentPackSelectionPolicy.canonicalLearnerPath(learner.pathway)
            ?: throw IllegalArgumentException("Unsupported learner pathway")
        require(contentPack.learnerPath == expectedPath) {
            "Content pack does not belong to the selected learner pathway"
        }

        val validation = ContentPackValidator.validate(contentPack)
        require(validation.isValid) {
            "Invalid content pack: ${validation.errors.joinToString("; ")}"
        }

        val activity = contentPack.activities.singleOrNull { it.activityId == activityId }
            ?: throw IllegalArgumentException("Activity is not present exactly once in the content pack")

        val result = ActivityEvaluator.evaluate(activity, selectedOptionId)
        val attemptId = attemptIdFactory()
        require(attemptId.isNotBlank()) { "attemptId must not be blank" }
        val createdAt = nowEpochMillis()
        require(createdAt >= 0L) { "Attempt timestamp must not be negative" }

        learningAttemptDao.insert(
            LearningAttemptEntity(
                attemptId = attemptId,
                learnerId = learnerId,
                activityId = activity.activityId,
                skillId = activity.skillId,
                isCorrect = result.isCorrect,
                usedHint = usedHint,
                createdAtEpochMillis = createdAt,
                contentPackId = contentPack.packId,
                contentPackVersion = contentPack.version,
                selectedOptionId = result.selectedOptionId,
                feedbackText = result.feedback
            )
        )
        return result
    }

}
