package com.asimalimikial.aas2.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.asimalimikial.aas2.R
import com.asimalimikial.aas2.content.ActivityDefinition
import com.asimalimikial.aas2.content.ContentPack
import com.asimalimikial.aas2.content.ContentPackRepository
import com.asimalimikial.aas2.content.ContentPackSelectionPolicy
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.UserPreferences
import com.asimalimikial.aas2.learning.ActivitySubmissionService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class StudioSection { PHONICS, WORDS, GAMES }
private enum class StudioGame { SOUND_SAFARI, WORD_BUILDER, NUMBER_TRAIL }

/** Offline learning tools. Every scored activity uses the existing two-attempt session service. */
@Composable
fun LearningToolsScreen(
    learnerId: String,
    learnerPathway: String,
    contentPackRepository: ContentPackRepository,
    learningAttemptDao: LearningAttemptDao,
    submissionService: ActivitySubmissionService,
    userPreferences: UserPreferences,
    onBack: () -> Unit
) {
    val packId = remember(learnerPathway) { ContentPackSelectionPolicy.packIdForPathway(learnerPathway) }
    val scope = rememberCoroutineScope()
    var pack by remember(packId) { mutableStateOf<ContentPack?>(null) }
    var loading by remember(packId) { mutableStateOf(true) }
    var loadFailed by remember(packId) { mutableStateOf(false) }
    var section by rememberSaveable { mutableStateOf(StudioSection.PHONICS) }
    var game by rememberSaveable { mutableStateOf(StudioGame.SOUND_SAFARI) }
    var selectedActivityId by rememberSaveable(learnerId, packId) { mutableStateOf<String?>(null) }
    var position by rememberSaveable(learnerId, packId, section, game) { mutableStateOf(0) }
    val collected by userPreferences.collectedWords(learnerId).collectAsState(initial = emptyList())

    LaunchedEffect(packId) {
        loading = true
        loadFailed = false
        try {
            pack = packId?.let { contentPackRepository.load(it) }
            if (pack == null) loadFailed = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            loading = false
        }
    }

    val loadedPack = pack
    val skills = remember(loadedPack) { loadedPack?.skills?.associateBy { it.skillId }.orEmpty() }
    val englishActivities = remember(loadedPack) { loadedPack?.let(ContentPackSelectionPolicy::englishActivities).orEmpty() }
    val phonicsActivities = remember(englishActivities, skills) {
        englishActivities.filter { activity ->
            val skill = skills[activity.skillId] ?: return@filter false
            val searchable = (skill.skillId + " " + skill.observableOutcome).lowercase()
            listOf("phonics", "sound", "rhyme", "blend", "vowel", "grapheme", "letter").any(searchable::contains)
        }
    }
    val wordCandidates = remember(englishActivities, skills) {
        englishActivities.asSequence()
            .filter { activity ->
                val domain = skills[activity.skillId]?.domain.orEmpty()
                domain.contains("english", true) || domain.contains("language", true) || domain.contains("literacy", true)
            }
            .mapNotNull { activity ->
                activity.options.firstOrNull { it.optionId == activity.correctOptionId }?.text
                    ?.trim()?.lowercase()
                    ?.takeIf { it.matches(Regex("[a-z][a-z'-]{0,23}")) }
            }
            .distinct().sorted().toList()
    }
    val gameActivities = remember(englishActivities, skills, phonicsActivities, game) {
        when (game) {
            StudioGame.SOUND_SAFARI -> phonicsActivities
            StudioGame.WORD_BUILDER -> englishActivities.filter { activity ->
                val domain = skills[activity.skillId]?.domain.orEmpty()
                domain.contains("english", true) || domain.contains("language", true) || domain.contains("literacy", true)
            }
            StudioGame.NUMBER_TRAIL -> englishActivities.filter { activity ->
                skills[activity.skillId]?.domain?.contains("math", true) == true ||
                    skills[activity.skillId]?.domain?.contains("numeracy", true) == true
            }
        }
    }
    val selectedActivity = phonicsActivities.firstOrNull { it.activityId == selectedActivityId }

    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF0F5FB), Color(0xFFF9FAFC), Color.White)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263D5B))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("LEARNING WORLD", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD5E5F3))
                Text(stringResource(R.string.learning_studio_title), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(stringResource(R.string.learning_studio_description), style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD5E5F3))
            }
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onBack) {
            Text(stringResource(R.string.learning_studio_back))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioTab(stringResource(R.string.learning_studio_phonics), section == StudioSection.PHONICS, Modifier.weight(1f)) {
                section = StudioSection.PHONICS; selectedActivityId = null
            }
            StudioTab(stringResource(R.string.learning_studio_words), section == StudioSection.WORDS, Modifier.weight(1f)) {
                section = StudioSection.WORDS; selectedActivityId = null
            }
            StudioTab(stringResource(R.string.learning_studio_games), section == StudioSection.GAMES, Modifier.weight(1f)) {
                section = StudioSection.GAMES; selectedActivityId = null; position = 0
            }
        }
        when {
            loading -> Text(stringResource(R.string.loading_content_pack))
            loadFailed || loadedPack == null -> Text(stringResource(R.string.content_pack_load_error), color = MaterialTheme.colorScheme.error)
            section == StudioSection.PHONICS -> {
                if (selectedActivity == null) {
                    Text(stringResource(R.string.learning_studio_choose_activity), style = MaterialTheme.typography.titleLarge)
                    if (phonicsActivities.isEmpty()) Text(stringResource(R.string.learning_studio_empty_phonics))
                    else phonicsActivities.forEach { activity ->
                        StudioActivityCard(activity = activity, onClick = { selectedActivityId = activity.activityId })
                    }
                } else {
                    Text(selectedActivity.skillId, style = MaterialTheme.typography.labelLarge, color = Color(0xFF397CC7))
                    ActivitySession(
                        learnerId = learnerId,
                        contentPack = loadedPack,
                        activity = selectedActivity,
                        submissionService = submissionService,
                        hasNextActivity = false,
                        onNextActivity = { selectedActivityId = null }
                    )
                    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = { selectedActivityId = null }) {
                        Text(stringResource(R.string.back_to_activities))
                    }
                }
            }
            section == StudioSection.WORDS -> {
                Text(stringResource(R.string.learning_studio_collected_count, collected.size), style = MaterialTheme.typography.titleMedium)
                if (wordCandidates.isEmpty()) Text(stringResource(R.string.learning_studio_no_words))
                else wordCandidates.forEach { word ->
                    val isCollected = word in collected
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { scope.launch { userPreferences.toggleCollectedWord(learnerId, word) } }
                    ) {
                        Text("$word   " + stringResource(if (isCollected) R.string.learning_studio_remove_word else R.string.learning_studio_collect_word))
                    }
                }
                if (collected.isNotEmpty()) {
                    Text(stringResource(R.string.learning_studio_saved_words), style = MaterialTheme.typography.titleMedium)
                    Text(collected.joinToString("  ·  "), style = MaterialTheme.typography.bodyLarge)
                }
            }
            else -> {
                Text(stringResource(R.string.learning_studio_choose_game), style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioTab(stringResource(R.string.learning_studio_sound_safari), game == StudioGame.SOUND_SAFARI, Modifier.weight(1f)) {
                        game = StudioGame.SOUND_SAFARI; position = 0
                    }
                    StudioTab(stringResource(R.string.learning_studio_word_builder), game == StudioGame.WORD_BUILDER, Modifier.weight(1f)) {
                        game = StudioGame.WORD_BUILDER; position = 0
                    }
                    StudioTab(stringResource(R.string.learning_studio_number_trail), game == StudioGame.NUMBER_TRAIL, Modifier.weight(1f)) {
                        game = StudioGame.NUMBER_TRAIL; position = 0
                    }
                }
                if (gameActivities.isEmpty()) Text(stringResource(R.string.learning_studio_empty_games))
                else {
                    Text("\${position + 1} / \${gameActivities.size}", style = MaterialTheme.typography.labelLarge)
                    val gameActivity = gameActivities[position.coerceIn(0, gameActivities.lastIndex)]
                    ActivitySession(
                        learnerId = learnerId,
                        contentPack = loadedPack,
                        activity = gameActivity,
                        submissionService = submissionService,
                        hasNextActivity = position < gameActivities.lastIndex,
                        onNextActivity = { position = if (position < gameActivities.lastIndex) position + 1 else 0 }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) Button(modifier = modifier, onClick = onClick) { Text(label) }
    else OutlinedButton(modifier = modifier, onClick = onClick) { Text(label) }
}

@Composable
private fun StudioActivityCard(activity: ActivityDefinition, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(activity.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(activity.skillId, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8290A2))
        }
    }
}
