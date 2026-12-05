package com.asimalimikial.aas2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface LegacyProgressSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(snapshot: LegacyProgressSnapshotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replace(snapshot: LegacyProgressSnapshotEntity)

    @Query("SELECT * FROM legacy_progress_snapshots WHERE learnerId = :learnerId LIMIT 1")
    suspend fun findForLearner(learnerId: String): LegacyProgressSnapshotEntity?

    @Query("DELETE FROM legacy_progress_snapshots WHERE learnerId = :learnerId")
    suspend fun deleteForLearner(learnerId: String)

    /** Atomically records the reset baseline and removes only scored WebView practice rows. */
    @Transaction
    suspend fun resetPracticeAndDeleteWebPractice(snapshot: LegacyProgressSnapshotEntity) {
        val nextGeneration = (findForLearner(snapshot.learnerId)?.resetGeneration ?: 0L) + 1L
        replace(snapshot.copy(resetGeneration = nextGeneration))
        deleteScoredWebPractice(snapshot.learnerId)
    }

    @Query("DELETE FROM learning_attempts WHERE learnerId = :learnerId AND contentPackId = 'web-learning-library' AND isCorrect IS NOT NULL")
    suspend fun deleteScoredWebPractice(learnerId: String)
}
