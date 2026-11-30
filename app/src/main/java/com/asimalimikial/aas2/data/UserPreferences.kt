package com.asimalimikial.aas2.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val checkpointJson = Json { ignoreUnknownKeys = true }
    private val selectedLearnerKey = stringPreferencesKey("selected_learner_id")
    private val parentAppLanguageKey = stringPreferencesKey("parent_app_language")
    private fun collectedWordsKey(learnerId: String) = stringPreferencesKey("collected_words_" + learnerId)

    val selectedLearnerId: Flow<String?> = appContext.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[selectedLearnerKey] }

    val parentAppLanguage: Flow<String> = appContext.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> ParentAppLanguagePolicy.normalize(preferences[parentAppLanguageKey]) }

    suspend fun setParentAppLanguage(languageTag: String) {
        val normalized = ParentAppLanguagePolicy.normalize(languageTag)
        appContext.dataStore.edit { preferences -> preferences[parentAppLanguageKey] = normalized }
    }

    suspend fun setSelectedLearner(learnerId: String) {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        appContext.dataStore.edit { preferences -> preferences[selectedLearnerKey] = learnerId }
    }

    suspend fun clearSelectedLearner() {
        appContext.dataStore.edit { preferences -> preferences.remove(selectedLearnerKey) }
    }

    /** Each learner has an independent checkpoint; switching children never overwrites the other's cursor. */
    fun learningSessionCheckpoint(learnerId: String): Flow<LearningSessionCheckpoint?> {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        val key = stringPreferencesKey("learning_session_checkpoint_" + learnerId)
        return appContext.dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { preferences ->
                preferences[key]?.let { encoded ->
                    runCatching { checkpointJson.decodeFromString<LearningSessionCheckpoint>(encoded) }.getOrNull()
                }
            }
    }

    suspend fun saveLearningSessionCheckpoint(checkpoint: LearningSessionCheckpoint) {
        require(checkpoint.learnerId.isNotBlank()) { "learnerId must not be blank" }
        require(checkpoint.contentPackId.isNotBlank()) { "contentPackId must not be blank" }
        val key = stringPreferencesKey("learning_session_checkpoint_" + checkpoint.learnerId)
        val encoded = checkpointJson.encodeToString(checkpoint)
        appContext.dataStore.edit { preferences -> preferences[key] = encoded }
    }

    suspend fun clearLearningSessionCheckpoint(learnerId: String) {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        val key = stringPreferencesKey("learning_session_checkpoint_" + learnerId)
        appContext.dataStore.edit { preferences -> preferences.remove(key) }
    }

    /** Vocabulary collections are stored locally and isolated by learner ID. */
    fun collectedWords(learnerId: String): Flow<List<String>> {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        val key = collectedWordsKey(learnerId)
        return appContext.dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { preferences ->
                preferences[key]?.let { encoded ->
                    runCatching { checkpointJson.decodeFromString<List<String>>(encoded) }.getOrDefault(emptyList())
                }.orEmpty()
            }
    }

    suspend fun toggleCollectedWord(learnerId: String, word: String) {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        val normalized = word.trim().lowercase(java.util.Locale.ROOT)
        require(normalized.matches(Regex("[a-z][a-z'-]{0,23}"))) { "Only a single English word can be collected" }
        val key = collectedWordsKey(learnerId)
        appContext.dataStore.edit { preferences ->
            val current = preferences[key]?.let { encoded ->
                runCatching { checkpointJson.decodeFromString<List<String>>(encoded) }.getOrDefault(emptyList())
            }.orEmpty().toMutableSet()
            if (!current.add(normalized)) current.remove(normalized)
            preferences[key] = checkpointJson.encodeToString(current.sorted())
        }
    }

}
