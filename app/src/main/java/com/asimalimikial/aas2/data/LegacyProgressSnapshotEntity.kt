package com.asimalimikial.aas2.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * One-time, lossless aggregate snapshot imported from the former WebView
 * localStorage progress format. Existing Room attempt IDs are recorded so
 * those same attempts are not counted twice after migration.
 */
@Entity(
    tableName = "legacy_progress_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = LearnerProfileEntity::class,
            parentColumns = ["learnerId"],
            childColumns = ["learnerId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class LegacyProgressSnapshotEntity(
    @PrimaryKey val learnerId: String,
    val answered: Int,
    val correct: Int,
    val bestStreak: Int,
    val attempts: Int,
    val seenJson: String,
    val needsReviewJson: String,
    val baselineAttemptIdsJson: String,
    val importedAtEpochMillis: Long,
    @ColumnInfo(defaultValue = "0") val resetGeneration: Long = 0L
)
