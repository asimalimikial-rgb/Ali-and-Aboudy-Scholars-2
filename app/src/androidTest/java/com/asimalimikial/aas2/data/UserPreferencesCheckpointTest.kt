package com.asimalimikial.aas2.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class UserPreferencesCheckpointTest {

    @Test
    fun checkpointPersistsAcrossPreferencesInstancesAndRemainsIsolatedPerLearner() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = UserPreferences(context)
        val aliId = "checkpoint-test-ali-${UUID.randomUUID()}"
        val aboudyId = "checkpoint-test-aboudy-${UUID.randomUUID()}"
        val checkpoint = LearningSessionCheckpoint(
            learnerId = aliId,
            contentPackId = "kg2-pack",
            contentPackVersion = "test-version",
            selectedDomain = "English",
            bookId = "book-a",
            unitId = "unit-a",
            lessonId = "lesson-a",
            activityIds = listOf("activity-a", "activity-b"),
            currentActivityId = "activity-b",
            currentActivityIndex = 1,
            guidedTaskId = null,
            updatedAtEpochMillis = 1234L
        )

        try {
            preferences.saveLearningSessionCheckpoint(checkpoint)

            // A new repository wrapper reads the same durable DataStore file.
            val reopenedPreferences = UserPreferences(context)
            assertEquals(checkpoint, reopenedPreferences.learningSessionCheckpoint(aliId).first())
            assertNull(reopenedPreferences.learningSessionCheckpoint(aboudyId).first())
        } finally {
            preferences.clearLearningSessionCheckpoint(aliId)
            preferences.clearLearningSessionCheckpoint(aboudyId)
        }
    }
    @Test
    fun collectedWordsPersistAndRemainIsolatedPerLearner() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = UserPreferences(context)
        val aliId = "word-test-ali-" + UUID.randomUUID()
        val aboudyId = "word-test-aboudy-" + UUID.randomUUID()

        try {
            preferences.toggleCollectedWord(aliId, "mango")
            preferences.toggleCollectedWord(aliId, "sun")
            val reopenedPreferences = UserPreferences(context)
            assertEquals(listOf("mango", "sun"), reopenedPreferences.collectedWords(aliId).first())
            assertEquals(emptyList<String>(), reopenedPreferences.collectedWords(aboudyId).first())
        } finally {
            preferences.toggleCollectedWord(aliId, "mango")
            preferences.toggleCollectedWord(aliId, "sun")
        }
    }

}
