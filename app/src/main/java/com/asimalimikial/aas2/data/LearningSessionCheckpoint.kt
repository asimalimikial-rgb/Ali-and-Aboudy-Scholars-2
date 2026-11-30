package com.asimalimikial.aas2.data

import kotlinx.serialization.Serializable

/** Durable local navigation state for one learner's active learning session. */
@Serializable
data class LearningSessionCheckpoint(
    val schemaVersion: Int = 1,
    val learnerId: String,
    val contentPackId: String,
    val contentPackVersion: String,
    val selectedDomain: String? = null,
    val bookId: String? = null,
    val unitId: String? = null,
    val lessonId: String? = null,
    val activityIds: List<String> = emptyList(),
    val currentActivityId: String? = null,
    val currentActivityIndex: Int = -1,
    val guidedTaskId: String? = null,
    val updatedAtEpochMillis: Long
)
