package com.asimalimikial.aas2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningAttemptDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(attempt: LearningAttemptEntity)

    /** Returns -1 when this idempotency key was already committed. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(attempt: LearningAttemptEntity): Long

    @Query("SELECT * FROM learning_attempts WHERE attemptId = :attemptId LIMIT 1")
    suspend fun findByAttemptId(attemptId: String): LearningAttemptEntity?

    @Query("DELETE FROM learning_attempts WHERE learnerId = :learnerId AND contentPackId = 'web-learning-library' AND isCorrect IS NOT NULL")
    suspend fun deletePracticeForLearner(learnerId: String)

    @Query(
        """
        SELECT * FROM learning_attempts
        WHERE learnerId = :learnerId
        ORDER BY createdAtEpochMillis ASC, attemptId ASC
        """
    )
    fun observeForLearner(learnerId: String): Flow<List<LearningAttemptEntity>>

    @Query(
        """
        SELECT * FROM learning_attempts
        WHERE learnerId = :learnerId AND skillId = :skillId
        ORDER BY createdAtEpochMillis ASC, attemptId ASC
        """
    )
    fun observeForLearnerAndSkill(learnerId: String, skillId: String): Flow<List<LearningAttemptEntity>>

    @Query("SELECT COUNT(*) FROM learning_attempts WHERE learnerId = :learnerId")
    suspend fun countForLearner(learnerId: String): Int

    @Query(
        """
        SELECT COUNT(*) FROM learning_attempts
        WHERE learnerId = :learnerId AND skillId = :skillId AND isCorrect IS NOT NULL
        """
    )
    suspend fun countScoredAttemptsForSkill(learnerId: String, skillId: String): Int
}
