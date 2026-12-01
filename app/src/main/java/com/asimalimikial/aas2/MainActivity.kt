package com.asimalimikial.aas2

import android.app.Activity
import android.content.Context
import android.app.AlertDialog
import android.app.KeyguardManager
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.asimalimikial.aas2.content.AndroidAssetContentPackTextSource
import com.asimalimikial.aas2.content.AssetContentPackRepository
import com.asimalimikial.aas2.content.ContentPackSelectionPolicy
import com.asimalimikial.aas2.content.ContentPack
import com.asimalimikial.aas2.learning.ActivitySubmissionService
import com.asimalimikial.aas2.learning.GuidedTaskCompletionService
import com.asimalimikial.aas2.learning.LearnerPracticeSummaryCalculator
import com.asimalimikial.aas2.learning.LearningCoachRecommendationEngine
import com.asimalimikial.aas2.ui.LearningExperienceScreen
import com.asimalimikial.aas2.ui.LearningToolsScreen
import com.asimalimikial.aas2.ui.ParentDashboardScreen
import com.asimalimikial.aas2.ui.ParentSettingsScreen
import com.asimalimikial.aas2.data.AppDatabase
import com.asimalimikial.aas2.data.LearnerProfileEntity
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.LearnerSelectionPolicy
import com.asimalimikial.aas2.data.ParentAppLanguagePolicy
import com.asimalimikial.aas2.data.UserPreferences

class MainActivity : ComponentActivity() {
    private lateinit var parentGateLauncher: ActivityResultLauncher<Intent>
    private var pendingParentGateAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        parentGateLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val authorizedAction = pendingParentGateAction
            pendingParentGateAction = null
            if (result.resultCode == Activity.RESULT_OK) {
                authorizedAction?.invoke()
            }
        }

        val database = AppDatabase.getInstance(applicationContext)
        val profileDao = database.learnerProfileDao()
        val userPreferences = UserPreferences(applicationContext)
        val contentPackRepository = AssetContentPackRepository(
            AndroidAssetContentPackTextSource(applicationContext)
        )
        val submissionService = ActivitySubmissionService(
            learnerProfileDao = profileDao,
            learningAttemptDao = database.learningAttemptDao()
        )
        val guidedTaskCompletionService = GuidedTaskCompletionService(
            learnerProfileDao = profileDao,
            learningAttemptDao = database.learningAttemptDao()
        )

        lifecycleScope.launch {
            profileDao.insertDefaultsIfMissing(
                listOf(
                    LearnerProfileEntity(
                        learnerId = "ali",
                        displayName = "Ali",
                        pathway = "KG2"
                    ),
                    LearnerProfileEntity(
                        learnerId = "aboudy",
                        displayName = "Aboudy",
                        pathway = "Grade 2"
                    )
                )
            )
        }

        setContent {
            val profiles by profileDao.observeProfiles().collectAsState(initial = emptyList())
            val selectedLearnerId by userPreferences.selectedLearnerId.collectAsState(initial = null)
            val parentAppLanguage by userPreferences.parentAppLanguage.collectAsState(
                initial = ParentAppLanguagePolicy.SYSTEM
            )
            val selectedProfile = LearnerSelectionPolicy.selectedProfile(selectedLearnerId, profiles)
            var showLearningExperience by rememberSaveable { mutableStateOf(false) }
            var showLearningTools by rememberSaveable { mutableStateOf(false) }
            var selectedLearningArea by rememberSaveable { mutableStateOf<String?>(null) }
            var showParentDashboard by rememberSaveable { mutableStateOf(false) }
            var showParentSettings by rememberSaveable { mutableStateOf(false) }
            val parentSurfaceActive = showParentDashboard || showParentSettings
            val appLocale = remember(parentAppLanguage, parentSurfaceActive) {
                ParentAppLanguagePolicy.localeForActiveScreen(parentSurfaceActive, parentAppLanguage)
            }
            val baseConfiguration = LocalConfiguration.current
            val localizedConfiguration = remember(baseConfiguration, appLocale) {
                Configuration(baseConfiguration).apply {
                    setLocale(appLocale)
                    setLayoutDirection(appLocale)
                }
            }
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, localizedConfiguration) {
                baseContext.createConfigurationContext(localizedConfiguration)
            }

            var previousLearnerId by rememberSaveable { mutableStateOf<String?>(null) }
            LaunchedEffect(selectedProfile?.learnerId) {
                val currentLearnerId = selectedProfile?.learnerId
                if (previousLearnerId != null && currentLearnerId != previousLearnerId) {
                    showLearningExperience = false
                    showLearningTools = false
                    selectedLearningArea = null
                    showParentDashboard = false
                    showParentSettings = false
                }
                if (currentLearnerId != null) previousLearnerId = currentLearnerId
            }

            LaunchedEffect(selectedLearnerId, profiles) {
                if (LearnerSelectionPolicy.shouldClearSelection(selectedLearnerId, profiles)) {
                    userPreferences.clearSelectedLearner()
                }
            }

            CompositionLocalProvider(
                LocalConfiguration provides localizedConfiguration,
                LocalContext provides localizedContext,
                LocalLayoutDirection provides if (ParentAppLanguagePolicy.isRightToLeft(appLocale)) {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }
            ) {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    if (selectedProfile == null) {
                        LearnerProfileSelection(
                            profiles = LearnerSelectionPolicy.activeProfiles(profiles),
                            isLoading = profiles.isEmpty(),
                            onSelect = { profile ->
                                lifecycleScope.launch {
                                    // Persist only a learner that still exists and is active.
                                    val currentProfile = profileDao.findById(profile.learnerId)
                                    if (currentProfile?.isActive == true) {
                                        userPreferences.setSelectedLearner(profile.learnerId)
                                    }
                                }
                            }
                        )
                    } else if (showParentSettings) {
                        ParentSettingsScreen(
                            userPreferences = userPreferences,
                            onBack = { showParentSettings = false },
                            onLeaveForeground = {
                                showParentSettings = false
                                showParentDashboard = false
                            }
                        )
                    } else if (showParentDashboard) {
                        ParentDashboardScreen(
                            profile = selectedProfile,
                            learnerName = localizedLearnerName(selectedProfile),
                            pathwayLabel = localizedPathway(selectedProfile.pathway),
                            contentPackRepository = contentPackRepository,
                            learningAttemptDao = database.learningAttemptDao(),
                            onOpenSettings = { showParentSettings = true },
                            onExit = { showParentDashboard = false; showParentSettings = false }
                        )
                    } else if (showLearningTools) {
                        LearningToolsScreen(
                            learnerId = selectedProfile.learnerId,
                            learnerPathway = selectedProfile.pathway,
                            contentPackRepository = contentPackRepository,
                            learningAttemptDao = database.learningAttemptDao(),
                            submissionService = submissionService,
                            userPreferences = userPreferences,
                            onBack = { showLearningTools = false }
                        )
                    } else if (showLearningExperience) {
                        LearningExperienceScreen(
                            learnerId = selectedProfile.learnerId,
                            learnerPathway = selectedProfile.pathway,
                            contentPackRepository = contentPackRepository,
                            learningAttemptDao = database.learningAttemptDao(),
                            submissionService = submissionService,
                            guidedTaskCompletionService = guidedTaskCompletionService,
                            initialDomain = selectedLearningArea,
                            onExit = { showLearningExperience = false; selectedLearningArea = null }
                        )
                    } else {
                        LearnerHome(
                            profile = selectedProfile,
                            contentPackRepository = contentPackRepository,
                            learningAttemptDao = database.learningAttemptDao(),
                            onStartLearning = { selectedLearningArea = null; showLearningExperience = true },
                            onOpenLearningTools = { showLearningTools = true },
                            onOpenLearningArea = { subject -> selectedLearningArea = subject; showLearningExperience = true },
                            onOpenParentDashboard = {
                                requestParentGate(localizedContext) { showParentDashboard = true }
                            },
                            onSwitchLearner = {
                                showLearningExperience = false
                                showLearningTools = false
                                selectedLearningArea = null
                                showParentDashboard = false
                                showParentSettings = false
                                lifecycleScope.launch {
                                    userPreferences.clearSelectedLearner()
                                }
                            }
                        )
                    }
                }
            }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun requestParentGate(localizedContext: Context, onAuthorized: () -> Unit) {
        val keyguardManager = getSystemService(KeyguardManager::class.java)
        if (keyguardManager == null || !keyguardManager.isDeviceSecure) {
            showParentGateSetupRequired(localizedContext)
            return
        }

        val credentialIntent = keyguardManager.createConfirmDeviceCredentialIntent(
            localizedContext.getString(R.string.parent_gate_title),
            localizedContext.getString(R.string.parent_gate_description)
        )
        if (credentialIntent == null) {
            showParentGateSetupRequired(localizedContext)
            return
        }

        pendingParentGateAction = onAuthorized
        parentGateLauncher.launch(credentialIntent)
    }

    private fun showParentGateSetupRequired(localizedContext: Context) {
        AlertDialog.Builder(localizedContext)
            .setTitle(localizedContext.getString(R.string.parent_gate_setup_title))
            .setMessage(localizedContext.getString(R.string.parent_gate_setup_message))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private companion object {
        const val PARENT_GATE_REQUEST_CODE = 7314
    }
}

@Composable
private fun LearnerProfileSelection(
    profiles: List<LearnerProfileEntity>,
    isLoading: Boolean,
    onSelect: (LearnerProfileEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF4EC), Color(0xFFF4F7FF), Color(0xFFEAF5F2))))
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF253D5B)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR ADVENTURE STARTS HERE", color = Color(0xFFD5E7F3),
                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                Text("Who is ready to explore?", color = Color.White,
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("Choose your picture to open your own books and learning adventures.",
                    color = Color(0xFFE0EAF2), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(stringResource(R.string.choose_learner), style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF253D5B), fontWeight = FontWeight.Black)
        Text(stringResource(R.string.learner_separation_note), style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF78859A))
        when {
            isLoading -> Text(stringResource(R.string.preparing_profiles), style = MaterialTheme.typography.bodyLarge)
            profiles.isEmpty() -> Text(stringResource(R.string.no_active_profiles), style = MaterialTheme.typography.bodyLarge)
            else -> profiles.forEach { profile ->
                val isAli = profile.learnerId == "ali"
                val displayName = localizedLearnerName(profile)
                val displayPathway = localizedPathway(profile.pathway)
                val accent = if (isAli) Color(0xFFE87968) else Color(0xFF4D88CF)
                val tint = if (isAli) Color(0xFFFFF0EA) else Color(0xFFEDF4FF)
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = tint),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isAli) "🌳" else "🚀", style = MaterialTheme.typography.displayMedium)
                        Text(displayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = accent)
                        Text(displayPathway, style = MaterialTheme.typography.titleMedium, color = Color(0xFF52647C))
                        Text(if (isAli) "Letters, sounds, numbers and little discoveries." else "Reading, reasoning, science and bigger discoveries.",
                            style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6F7D90))
                        Button(modifier = Modifier.fillMaxWidth().height(58.dp), onClick = { onSelect(profile) },
                            shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                            Text(stringResource(R.string.learner_label, displayName, displayPathway), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        Text("A personal learning journey for each child", color = Color(0xFF8793A4), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun LearnerHome(
    profile: LearnerProfileEntity,
    onOpenLearningTools: () -> Unit,
    contentPackRepository: AssetContentPackRepository,
    learningAttemptDao: LearningAttemptDao,
    onStartLearning: () -> Unit,
    onOpenLearningArea: (String) -> Unit,
    onOpenParentDashboard: () -> Unit,
    onSwitchLearner: () -> Unit
) {
    val displayName = localizedLearnerName(profile)
    val displayPathway = localizedPathway(profile.pathway)
    val switchLearnerLabel = stringResource(R.string.switch_learner)
    val isAli = profile.learnerId == "ali"
    val accent = if (isAli) Color(0xFFF17D69) else Color(0xFF568BD1)
    val soft = if (isAli) Color(0xFFFFF0EB) else Color(0xFFEDF4FF)
    val attempts by learningAttemptDao.observeForLearner(profile.learnerId).collectAsState(initial = emptyList())
    var availableSubjects by remember(profile.learnerId) { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    var loadedPack by remember(profile.learnerId) { mutableStateOf<ContentPack?>(null) }
    var isLoadingSubjects by remember(profile.learnerId) { mutableStateOf(true) }
    var showParentTools by rememberSaveable(profile.learnerId) { mutableStateOf(false) }

    LaunchedEffect(profile.learnerId, profile.pathway) {
        isLoadingSubjects = true
        val packId = ContentPackSelectionPolicy.packIdForPathway(profile.pathway)
        if (packId == null) {
            loadedPack = null
            availableSubjects = emptyList()
            isLoadingSubjects = false
        } else {
            try {
                val pack = contentPackRepository.load(packId)
                loadedPack = pack
                val skillById = pack.skills.associateBy { it.skillId }
                availableSubjects = ContentPackSelectionPolicy.englishActivities(pack)
                    .groupBy { activity ->
                        val domain = skillById[activity.skillId]?.domain ?: "General practice"
                        ContentPackSelectionPolicy.subjectForDomain(domain, profile.pathway)
                    }
                    .map { (subject, subjectActivities) -> subject to subjectActivities.size }
                    .sortedBy { it.first }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                availableSubjects = emptyList()
            } finally {
                isLoadingSubjects = false
            }
        }
    }

    val practiceSummary = remember(profile.learnerId, attempts) {
        LearnerPracticeSummaryCalculator.summarize(profile.learnerId, attempts)
    }
    val activitiesTried = remember(loadedPack, attempts) {
        val currentPackId = loadedPack?.packId
        if (currentPackId == null) 0 else attempts
            .filter { it.contentPackId == currentPackId && it.isCorrect != null }
            .map { it.activityId }
            .toSet()
            .size
    }
    val recommendedLearningArea = remember(loadedPack, attempts, profile.pathway) {
        val pack = loadedPack
        if (pack == null) null else {
            val recommendation = LearningCoachRecommendationEngine.recommend(
                learnerId = profile.learnerId,
                contentPackId = pack.packId,
                skills = pack.skills,
                activities = ContentPackSelectionPolicy.englishActivities(pack),
                attempts = attempts,
                nowEpochMillis = System.currentTimeMillis()
            )
            val skill = recommendation?.let { item -> pack.skills.firstOrNull { it.skillId == item.skillId } }
            skill?.domain?.let { ContentPackSelectionPolicy.subjectForDomain(it, profile.pathway) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF253D5B))) {
                    Text("A&A", modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                        color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleSmall)
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("Ali & Aboudy Scholars 2", color = Color(0xFF253D5B), fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleSmall)
                    Text("TWO LEARNERS · TWO WORLDS", color = Color(0xFF8A95A7),
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            OutlinedButton(
                modifier = Modifier.semantics { contentDescription = switchLearnerLabel },
                onClick = onSwitchLearner,
                shape = RoundedCornerShape(14.dp)
            ) { Text(stringResource(R.string.switch_learner), color = Color(0xFF253D5B)) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = soft)) {
                        Text(if (isAli) "🌳" else "🚀", modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.displaySmall)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (isAli) "ALI · KG2" else "ABOUDY · GRADE 2",
                            color = accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                        Text("$displayName’s World", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black, color = Color(0xFF253D5B))
                        Text("$displayPathway · Your own books and discoveries",
                            style = MaterialTheme.typography.bodySmall, color = Color(0xFF78859A))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(activitiesTried.toString(), "Answered", "📚"),
                        Triple(if (practiceSummary.scoredAttempts == 0) "—" else "${practiceSummary.accuracyPercent}%", "Accuracy", "🎯"),
                        Triple(practiceSummary.correctAnswers.toString(), "Correct", "✓")
                    ).forEach { metric ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F8FB))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(metric.third, style = MaterialTheme.typography.titleMedium)
                                Text(metric.first, color = Color(0xFF253D5B),
                                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                Text(metric.second, color = Color(0xFF78859A),
                                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("All Subjects", style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF253D5B), fontWeight = FontWeight.Black)
            Text("Tap a subject picture. Your books are waiting inside.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFF78859A))
        }

        when {
            isLoadingSubjects -> Text(stringResource(R.string.loading_learning_areas), style = MaterialTheme.typography.bodyMedium)
            availableSubjects.isEmpty() -> {
                Text(stringResource(R.string.no_learning_areas), style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onStartLearning, shape = RoundedCornerShape(15.dp)) {
                    Text(stringResource(R.string.start_learning), fontWeight = FontWeight.Bold)
                }
            }
            else -> availableSubjects.chunked(2).forEachIndexed { rowIndex, rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    rowItems.forEachIndexed { columnIndex, (subject, activityCount) ->
                        val icon = when {
                            subject.contains("English", ignoreCase = true) || subject.contains("Language", ignoreCase = true) -> "📖"
                            subject.contains("Math", ignoreCase = true) || subject.contains("Numeracy", ignoreCase = true) -> "🔢"
                            subject.contains("Science", ignoreCase = true) || subject.contains("Discovery", ignoreCase = true) -> "🔬"
                            else -> listOf("🧩", "🎨", "🌱")[(rowIndex + columnIndex) % 3]
                        }
                        val tint = when (icon) {
                            "📖" -> Color(0xFFFFF3DC)
                            "🔢" -> Color(0xFFE9F6F2)
                            "🔬" -> Color(0xFFEDF2FF)
                            else -> Color(0xFFFFF0EB)
                        }
                        Card(
                            modifier = Modifier.weight(1f).heightIn(min = 145.dp).clickable {
                                onOpenLearningArea(subject)
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(15.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = tint)) {
                                        Text(icon, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.headlineSmall)
                                    }
                                    Text("↗", color = Color(0xFF9AA6B5), style = MaterialTheme.typography.titleLarge)
                                }
                                Text(subject, color = Color(0xFF253D5B), fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleMedium, maxLines = 2)
                                Text("$activityCount activities", color = Color(0xFF78859A),
                                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (recommendedLearningArea != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF6F2))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(stringResource(R.string.child_learning_coach_title), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, color = Color(0xFF285B4D))
                    Text(stringResource(R.string.child_learning_coach_recommendation, recommendedLearningArea),
                        style = MaterialTheme.typography.bodyMedium, color = Color(0xFF496E62))
                    Button(modifier = Modifier.fillMaxWidth(), onClick = { onOpenLearningArea(recommendedLearningArea) },
                        shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF35AFA5))) {
                        Text(stringResource(R.string.child_learning_coach_start), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showParentTools = !showParentTools },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Parent area", color = Color(0xFF64738A),
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
                    Text(if (showParentTools) "−" else "+", color = Color(0xFF64738A),
                        style = MaterialTheme.typography.titleLarge)
                }
                if (showParentTools) {
                    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onOpenParentDashboard,
                        shape = RoundedCornerShape(15.dp)) {
                        Text(stringResource(R.string.open_parent_dashboard), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onOpenLearningTools,
                        shape = RoundedCornerShape(15.dp)) {
                        Text(stringResource(R.string.learning_studio_open), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun localizedLearnerName(profile: LearnerProfileEntity): String =
    when (profile.learnerId) {
        "ali" -> stringResource(R.string.learner_ali)
        "aboudy" -> stringResource(R.string.learner_aboudy)
        else -> profile.displayName
    }

@Composable
private fun localizedPathway(pathway: String): String =
    when (pathway.trim().uppercase(Locale.ROOT)) {
        "KG2" -> stringResource(R.string.pathway_kg2)
        "GRADE 2", "GRADE_2", "GRADE2" -> stringResource(R.string.pathway_grade_2)
        else -> pathway
    }
