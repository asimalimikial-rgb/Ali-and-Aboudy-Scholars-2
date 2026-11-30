package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.data.LearningSessionCheckpoint

/** Validates a saved cursor before it is allowed to restore learner navigation. */
object LearningSessionCheckpointPolicy {
    fun isRestorable(
        checkpoint: LearningSessionCheckpoint,
        learnerId: String,
        contentPackId: String,
        contentPackVersion: String,
        availableActivityIds: Set<String>,
        expectedActivityIds: List<String>? = null
    ): Boolean {
        if (checkpoint.schemaVersion != 1) return false
        if (checkpoint.learnerId != learnerId) return false
        if (checkpoint.contentPackId != contentPackId) return false
        if (checkpoint.contentPackVersion != contentPackVersion) return false
        if (checkpoint.learnerId.isBlank() || checkpoint.contentPackId.isBlank()) return false
        if (checkpoint.updatedAtEpochMillis < 0L) return false
        if (checkpoint.activityIds.size != checkpoint.activityIds.distinct().size) return false
        if (checkpoint.activityIds.any { it !in availableActivityIds }) return false
        // The saved queue must still be the exact canonical queue for the restored lesson/domain.
        if (expectedActivityIds != null && checkpoint.activityIds != expectedActivityIds) return false

        val currentId = checkpoint.currentActivityId
        return if (currentId == null) {
            checkpoint.currentActivityIndex == -1
        } else {
            checkpoint.currentActivityIndex in checkpoint.activityIds.indices &&
                checkpoint.activityIds[checkpoint.currentActivityIndex] == currentId
        }
    }
}
