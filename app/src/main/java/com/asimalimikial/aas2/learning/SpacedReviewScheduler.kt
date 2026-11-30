package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearningAttemptEntity

/**
 * Derives a learner- and skill-scoped review date from the local attempt history.
 *
 * This is a deterministic first-pass schedule, not a validated mastery model.
 * It deliberately reuses persisted attempts and does not require a Room migration.
 * A wrong scored response is due immediately; a hinted correct response is due
 * after one day; independent correct streaks expand through 1, 3, 7, 14 and 30 days.
 */
object SpacedReviewScheduler {
    const val DAY_MILLIS: Long = 24L * 60L * 60L * 1000L

    enum class Reason {
        WRONG_ANSWER,
        CORRECT_WITH_HINT,
        INDEPENDENT_RETRIEVAL
    }

    data class Schedule(
        val learnerId: String,
        val skillId: String,
        val lastAttemptAtEpochMillis: Long,
        val nextReviewAtEpochMillis: Long,
        val intervalDays: Int,
        val consecutiveIndependentCorrect: Int,
        val reason: Reason
    )

    fun scheduleForSkill(
        learnerId: String,
        skillId: String,
        attempts: List<LearningAttemptEntity>,
        nowEpochMillis: Long
    ): Schedule? {
        val relevant = attempts.asSequence()
            .filter {
                it.learnerId == learnerId &&
                    it.skillId == skillId &&
                    it.isCorrect != null
            }
            .sortedWith(
                compareBy<LearningAttemptEntity> { it.createdAtEpochMillis }
                    .thenBy { it.attemptId }
            )
            .toList()

        val last = relevant.lastOrNull() ?: return null
        val intervalDays: Int
        val streak: Int
        val reason: Reason

        when {
            last.isCorrect == false -> {
                intervalDays = 0
                streak = 0
                reason = Reason.WRONG_ANSWER
            }
            last.usedHint -> {
                intervalDays = 1
                streak = 0
                reason = Reason.CORRECT_WITH_HINT
            }
            else -> {
                streak = relevant.asReversed()
                    .takeWhile { it.isCorrect == true && !it.usedHint }
                    .size
                intervalDays = when (streak) {
                    1 -> 1
                    2 -> 3
                    3 -> 7
                    4 -> 14
                    else -> 30
                }
                reason = Reason.INDEPENDENT_RETRIEVAL
            }
        }

        val dueAt = if (intervalDays == 0) {
            nowEpochMillis
        } else {
            last.createdAtEpochMillis + intervalDays * DAY_MILLIS
        }

        return Schedule(
            learnerId = learnerId,
            skillId = skillId,
            lastAttemptAtEpochMillis = last.createdAtEpochMillis,
            nextReviewAtEpochMillis = dueAt,
            intervalDays = intervalDays,
            consecutiveIndependentCorrect = streak,
            reason = reason
        )
    }
}
