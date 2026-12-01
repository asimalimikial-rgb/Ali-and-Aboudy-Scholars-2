package com.asimalimikial.aas2.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asimalimikial.aas2.R
import com.asimalimikial.aas2.content.ActivityDefinition
import com.asimalimikial.aas2.content.BookDefinition
import com.asimalimikial.aas2.content.ContentPack
import com.asimalimikial.aas2.content.GuidedTaskDefinition
import com.asimalimikial.aas2.content.ContentPackRepository
import com.asimalimikial.aas2.content.ContentPackSelectionPolicy
import com.asimalimikial.aas2.content.LessonDefinition
import com.asimalimikial.aas2.content.UnitDefinition
import com.asimalimikial.aas2.data.LearningAttemptDao
import com.asimalimikial.aas2.data.LearningSessionCheckpoint
import com.asimalimikial.aas2.data.UserPreferences
import com.asimalimikial.aas2.learning.ActivitySubmissionService
import com.asimalimikial.aas2.learning.GuidedTaskCompletionService
import com.asimalimikial.aas2.learning.LearningSessionCheckpointPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/** Loads the learner's offline pack and presents a subject → book → unit → lesson catalogue. */
@Composable
fun LearningExperienceScreen(
    learnerId: String,
    learnerPathway: String,
    contentPackRepository: ContentPackRepository,
    learningAttemptDao: LearningAttemptDao,
    submissionService: ActivitySubmissionService,
    guidedTaskCompletionService: GuidedTaskCompletionService,
    initialDomain: String? = null,
    onExit: () -> Unit
) {
    val packId = remember(learnerPathway) {
        ContentPackSelectionPolicy.packIdForPathway(learnerPathway)
    }
    val context = LocalContext.current
    val userPreferences = remember(context) { UserPreferences(context) }
    var checkpointRestoreComplete by rememberSaveable(learnerId, packId) { mutableStateOf(false) }
    val attemptsFlow = remember(learnerId) { learningAttemptDao.observeForLearner(learnerId) }
    val attempts by attemptsFlow.collectAsState(initial = emptyList())
    var contentPack by remember(packId) { mutableStateOf<ContentPack?>(null) }
    var isLoading by remember(packId) { mutableStateOf(true) }
    var loadError by remember(packId) { mutableStateOf(false) }
    var selectedDomain by rememberSaveable(packId) { mutableStateOf<String?>(null) }
    var selectedBookId by rememberSaveable(packId) { mutableStateOf<String?>(null) }
    var selectedUnitId by rememberSaveable(packId) { mutableStateOf<String?>(null) }
    var selectedLessonId by rememberSaveable(packId) { mutableStateOf<String?>(null) }
    var selectedActivityId by rememberSaveable(packId) { mutableStateOf<String?>(null) }
    var selectedGuidedTaskId by rememberSaveable(packId) { mutableStateOf<String?>(null) }

    LaunchedEffect(initialDomain, contentPack) {
        selectedDomain = initialDomain
        selectedBookId = null
        selectedUnitId = null
        selectedLessonId = null
        selectedActivityId = null
        selectedGuidedTaskId = null
    }

    LaunchedEffect(packId) {
        if (packId == null) {
            loadError = true
            isLoading = false
            return@LaunchedEffect
        }
        try {
            contentPack = contentPackRepository.load(packId)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadError = true
        } finally {
            isLoading = false
        }
    }

    val activities = remember(contentPack) {
        contentPack?.let { ContentPackSelectionPolicy.englishActivities(it) }.orEmpty()
    }
    val loadedPack = contentPack
    val skillById = remember(loadedPack) {
        loadedPack?.skills?.associateBy { it.skillId }.orEmpty()
    }
    val activitiesByDomain = remember(activities, skillById) {
        activities.groupBy { activity ->
            val domain = skillById[activity.skillId]?.domain ?: "General practice"
            ContentPackSelectionPolicy.subjectForDomain(domain, learnerPathway)
        }
    }
    val practicedActivityIds = remember(attempts, packId) {
        attempts.asSequence()
            .filter { it.contentPackId == packId }
            .map { it.activityId }
            .toSet()
    }
    val selectedActivity = activities.singleOrNull { it.activityId == selectedActivityId }
    val guidedTasks = loadedPack?.guidedTasks.orEmpty()
    val selectedGuidedTask = guidedTasks.singleOrNull { it.activityId == selectedGuidedTaskId }
    val guidedTaskIds = remember(guidedTasks) { guidedTasks.map { it.activityId }.toSet() }
    val guidedTaskCompletionAttempts = remember(attempts, packId, guidedTaskIds) {
        attempts.filter { it.contentPackId == packId && it.activityId in guidedTaskIds && it.isCorrect == null }
    }
    val completedGuidedTaskIds = remember(guidedTaskCompletionAttempts) {
        guidedTaskCompletionAttempts.map { it.activityId }.toSet()
    }
    val latestGuidedTaskObservations = remember(guidedTaskCompletionAttempts) {
        guidedTaskCompletionAttempts.groupBy { it.activityId }.mapValues { (_, entries) -> entries.last().feedbackText }
    }
    val selectedDomainActivities = selectedDomain?.let(activitiesByDomain::get).orEmpty()
    val selectedBook = loadedPack?.books?.singleOrNull { it.bookId == selectedBookId }
    val selectedUnit = loadedPack?.units?.singleOrNull { it.unitId == selectedUnitId }
    val selectedLesson = loadedPack?.lessons?.singleOrNull { it.lessonId == selectedLessonId }
    val bookUnits = remember(loadedPack, selectedBookId) {
        loadedPack?.units.orEmpty().filter { it.bookId == selectedBookId }.sortedBy { it.sequence }
    }
    val unitLessons = remember(loadedPack, selectedUnitId) {
        loadedPack?.lessons.orEmpty().filter { it.unitId == selectedUnitId }.sortedBy { it.sequence }
    }
    val domainBooks = remember(loadedPack, selectedDomain, learnerPathway) {
        loadedPack?.books.orEmpty().filter { book ->
            ContentPackSelectionPolicy.subjectForDomain(book.subject, learnerPathway) == selectedDomain
        }
    }
    val selectedDomainUnassignedActivities = remember(selectedDomainActivities) {
        selectedDomainActivities.filter { it.bookId == null }
    }
    val lessonActivities = remember(activities, selectedLessonId) {
        activities.filter { it.lessonId == selectedLessonId }
    }
    val selectedBookActivities = remember(activities, selectedBookId) {
        activities.filter { it.bookId == selectedBookId }
    }
    val selectedBookGuidedTasks = remember(guidedTasks, selectedBookId) {
        guidedTasks.filter { it.bookId == selectedBookId }
    }
    val selectedActivitySequence = remember(
        lessonActivities,
        selectedDomainUnassignedActivities,
        selectedLessonId
    ) {
        if (selectedLessonId != null) lessonActivities
        else selectedDomainUnassignedActivities
    }
    val selectedActivityPosition = selectedActivitySequence.indexOfFirst {
        it.activityId == selectedActivityId
    }

    LaunchedEffect(loadedPack, learnerId, packId, initialDomain) {
        val pack = loadedPack ?: return@LaunchedEffect
        if (checkpointRestoreComplete) return@LaunchedEffect
        if (initialDomain != null) {
            checkpointRestoreComplete = true
            return@LaunchedEffect
        }

        val saved = userPreferences.learningSessionCheckpoint(learnerId).first()
        if (saved != null) {
            val savedUnit = saved.unitId?.let { id -> pack.units.singleOrNull { it.unitId == id } }
            val savedLesson = saved.lessonId?.let { id -> pack.lessons.singleOrNull { it.lessonId == id } }
            val pathIsValid =
                (saved.bookId == null || pack.books.any { it.bookId == saved.bookId }) &&
                (saved.unitId == null || (savedUnit != null && savedUnit.bookId == saved.bookId)) &&
                (saved.lessonId == null || (savedLesson != null && savedLesson.unitId == saved.unitId)) &&
                (saved.guidedTaskId == null || pack.guidedTasks.any {
                    it.activityId == saved.guidedTaskId &&
                        (saved.bookId == null || it.bookId == saved.bookId) &&
                        (saved.unitId == null || it.unitId == saved.unitId) &&
                        (saved.lessonId == null || it.lessonId == saved.lessonId)
                })
            val savedBook = saved.bookId?.let { id -> pack.books.singleOrNull { it.bookId == id } }
            val domainMatchesBook = savedBook == null || saved.selectedDomain == null ||
                ContentPackSelectionPolicy.subjectForDomain(savedBook.subject, learnerPathway) == saved.selectedDomain
            val savedActivityQueue = if (saved.lessonId != null) {
                ContentPackSelectionPolicy.englishActivities(pack)
                    .filter { it.lessonId == saved.lessonId }
                    .map { it.activityId }
            } else {
                val savedDomain = saved.selectedDomain
                if (savedDomain == null) emptyList() else {
                    val savedSkills = pack.skills.associateBy { it.skillId }
                    ContentPackSelectionPolicy.englishActivities(pack)
                        .filter { activity ->
                            val domain = savedSkills[activity.skillId]?.domain ?: "General practice"
                            ContentPackSelectionPolicy.subjectForDomain(domain, learnerPathway) == savedDomain
                        }
                        .filter { it.bookId == null }
                        .map { it.activityId }
                }
            }
            val cursorIsValid = pathIsValid && domainMatchesBook &&
                LearningSessionCheckpointPolicy.isRestorable(
                    checkpoint = saved,
                    learnerId = learnerId,
                    contentPackId = pack.packId,
                    contentPackVersion = pack.version,
                    availableActivityIds = pack.activities.map { it.activityId }.toSet(),
                    expectedActivityIds = savedActivityQueue
                )

            if (cursorIsValid) {
                selectedDomain = saved.selectedDomain
                selectedBookId = saved.bookId
                selectedUnitId = saved.unitId
                selectedLessonId = saved.lessonId
                selectedActivityId = saved.currentActivityId
                selectedGuidedTaskId = saved.guidedTaskId
            } else {
                // Invalidate only the navigation checkpoint; Room attempts and learner progress remain intact.
                userPreferences.clearLearningSessionCheckpoint(learnerId)
            }
        }
        checkpointRestoreComplete = true
    }

    LaunchedEffect(
        loadedPack,
        learnerId,
        checkpointRestoreComplete,
        selectedDomain,
        selectedBookId,
        selectedUnitId,
        selectedLessonId,
        selectedActivityId,
        selectedGuidedTaskId,
        selectedActivitySequence
    ) {
        val pack = loadedPack ?: return@LaunchedEffect
        if (!checkpointRestoreComplete) return@LaunchedEffect
        // Preserve the last active lesson checkpoint while the learner browses back to higher catalogue levels.
        if (selectedLessonId == null && selectedActivityId == null && selectedGuidedTaskId == null) {
            return@LaunchedEffect
        }

        val activityIds = selectedActivitySequence.map { it.activityId }
        val activityIndex = selectedActivityId?.let { activityIds.indexOf(it) } ?: -1
        if (selectedActivityId != null && activityIndex < 0) return@LaunchedEffect

        try {
            userPreferences.saveLearningSessionCheckpoint(
                LearningSessionCheckpoint(
                    learnerId = learnerId,
                    contentPackId = pack.packId,
                    contentPackVersion = pack.version,
                    selectedDomain = selectedDomain,
                    bookId = selectedBookId,
                    unitId = selectedUnitId,
                    lessonId = selectedLessonId,
                    activityIds = activityIds,
                    currentActivityId = selectedActivityId,
                    currentActivityIndex = activityIndex,
                    guidedTaskId = selectedGuidedTaskId,
                    updatedAtEpochMillis = System.currentTimeMillis()
                )
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Learning progress remains in Room; checkpoint failure must not interrupt the activity.
        }
    }

    fun navigateBack() {
        when {
            selectedGuidedTaskId != null -> {
                selectedGuidedTaskId = null
                selectedLessonId = null
            }
            selectedActivityId != null -> {
                selectedActivityId = null
                selectedLessonId = null
            }
            selectedLessonId != null -> selectedLessonId = null
            selectedUnitId != null -> selectedUnitId = null
            selectedBookId != null -> selectedBookId = null
            selectedDomain != null -> selectedDomain = null
            else -> onExit()
        }
    }

    BackHandler {
        navigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
.background(Color(0xFFF7F8FC))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                "←",
                modifier = Modifier.clickable { navigateBack() },
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF66758B)
            )
            Text(
                stringResource(
                    when {
                        selectedActivityId != null -> R.string.back_to_activities
                        selectedLessonId != null -> R.string.back_to_lessons
                        selectedUnitId != null -> R.string.back_to_units
                        selectedBookId != null -> R.string.back_to_books
                        selectedDomain != null -> R.string.back_to_learning_areas
                        else -> R.string.back_to_learning_space
                    }
                ),
                modifier = Modifier.clickable { navigateBack() },
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF66758B)
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    if (learnerPathway == "KG2") "ALI · KG2" else "ABOUDY · GRADE 2",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (learnerPathway == "KG2") Color(0xFFF17D69) else Color(0xFF568BD1)
                )
                Text(
                    when {
                        selectedActivity != null -> "One question at a time"
                        selectedLesson != null -> selectedLesson.title?.takeIf { it.isNotBlank() } ?: "Lesson"
                        selectedUnit != null -> selectedUnit.title?.takeIf { it.isNotBlank() } ?: "Unit"
                        selectedBook != null -> selectedBook.title?.takeIf { it.isNotBlank() } ?: "Book"
                        selectedDomain != null -> selectedDomain?.takeIf { it.isNotBlank() } ?: "Learning"
                        else -> if (learnerPathway == "KG2") "Ali's World" else "Aboudy's World"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                    color = Color(0xFF253D5B)
                )
                Text("Your books and discoveries", style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78859A))
            }
        }

        when {
            isLoading -> {
                Text(stringResource(R.string.loading_content_pack), style = MaterialTheme.typography.bodyLarge)
            }

            loadError || loadedPack == null -> {
                Text(
                    stringResource(R.string.content_pack_load_error),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }

            selectedGuidedTask != null -> {
                Text(
                    selectedDomain.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                GuidedTaskRenderer(
                    learnerId = learnerId,
                    contentPack = loadedPack,
                    task = selectedGuidedTask,
                    completionService = guidedTaskCompletionService,
                    isCompleted = selectedGuidedTask.activityId in completedGuidedTaskIds,
                    existingObservation = latestGuidedTaskObservations[selectedGuidedTask.activityId],
                    onCompleted = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }

            selectedActivity != null -> {
                Text(
                    selectedDomain.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (selectedActivityPosition >= 0) {
                    Text(
                        stringResource(
                            R.string.activity_sequence_progress,
                            selectedActivityPosition + 1,
                            selectedActivitySequence.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ActivitySession(
                    learnerId = learnerId,
                    contentPack = loadedPack,
                    activity = selectedActivity,
                    submissionService = submissionService,
                    hasNextActivity = selectedActivityPosition >= 0 &&
                        selectedActivityPosition < selectedActivitySequence.lastIndex,
                    onNextActivity = {
                        selectedActivitySequence.getOrNull(selectedActivityPosition + 1)
                            ?.let { next -> selectedActivityId = next.activityId }
                            ?: run {
                                selectedActivityId = null
                                selectedLessonId = null
                            }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            selectedLesson != null -> {
                val lessonGuidedTasks = guidedTasks.filter { it.lessonId == selectedLessonId }
                LaunchedEffect(selectedLessonId, lessonActivities, lessonGuidedTasks) {
                    if (selectedActivityId == null && selectedGuidedTaskId == null) {
                        if (lessonActivities.isNotEmpty()) {
                            selectedActivityId = lessonActivities.first().activityId
                        } else {
                            selectedGuidedTaskId = lessonGuidedTasks.firstOrNull()?.activityId
                        }
                    }
                }
                if (lessonActivities.isEmpty() && lessonGuidedTasks.isEmpty()) {
                    Text(
                        "Not ready yet · no approved activities are mapped to this lesson.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF78859A)
                    )
                }
            }

            selectedUnit != null -> {
                Text(stringResource(R.string.choose_lesson), style = MaterialTheme.typography.headlineSmall)
                unitLessons.forEach { lesson ->
                    val lessonItems = activities.filter { it.lessonId == lesson.lessonId }
                    val lessonTasks = guidedTasks.filter { it.lessonId == lesson.lessonId }
                    val practicedCount = lessonItems.count { it.activityId in practicedActivityIds } +
                        lessonTasks.count { it.activityId in completedGuidedTaskIds }
                    LessonCard(
                        lesson = lesson,
                        practicedCount = practicedCount,
                        activityCount = lessonItems.size + lessonTasks.size,
                        enabled = lessonItems.isNotEmpty() || lessonTasks.isNotEmpty(),
                        reviewPending = lesson.reviewStatus == "REVIEW_PENDING",
                        onClick = {
                            selectedLessonId = lesson.lessonId
                            if (lessonItems.isNotEmpty()) {
                                selectedActivityId = lessonItems.first().activityId
                                selectedGuidedTaskId = null
                            } else {
                                selectedActivityId = null
                                selectedGuidedTaskId = lessonTasks.firstOrNull()?.activityId
                            }
                        }
                    )
                }
            }

            selectedBook != null -> {
                Text(stringResource(R.string.choose_unit), style = MaterialTheme.typography.headlineSmall)
                bookUnits.forEach { unit ->
                    val unitItems = activities.filter { it.unitId == unit.unitId }
                    val unitTasks = guidedTasks.filter { it.unitId == unit.unitId }
                    val practicedCount = unitItems.count { it.activityId in practicedActivityIds } +
                        unitTasks.count { it.activityId in completedGuidedTaskIds }
                    UnitCard(
                        unit = unit,
                        practicedCount = practicedCount,
                        activityCount = unitItems.size + unitTasks.size,
                        enabled = unitItems.isNotEmpty() || unitTasks.isNotEmpty(),
                        reviewPending = unit.reviewStatus == "REVIEW_PENDING",
                        onClick = { selectedUnitId = unit.unitId }
                    )
                }
                if (bookUnits.isEmpty() || (selectedBookActivities.isEmpty() && selectedBookGuidedTasks.isEmpty())) {
                    Text(
                        stringResource(R.string.book_activities_in_preparation),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selectedDomainUnassignedActivities.isNotEmpty()) {
                    Text(
                        stringResource(R.string.additional_practice),
                        style = MaterialTheme.typography.titleMedium
                    )
                    selectedDomainUnassignedActivities.forEachIndexed { index, activity ->
                        ActivityCatalogueCard(
                            index = index + 1,
                            activity = activity,
                            isPractised = activity.activityId in practicedActivityIds,
                            onClick = { selectedActivityId = activity.activityId }
                        )
                    }
                }
            }

            selectedDomain != null -> {
                Text(stringResource(R.string.choose_activity), style = MaterialTheme.typography.headlineSmall)
                domainBooks.chunked(2).forEach { rowBooks ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        rowBooks.forEach { book ->
                            val bookItems = activities.filter { it.bookId == book.bookId }
                            val bookTasks = guidedTasks.filter { it.bookId == book.bookId }
                            val practicedCount = bookItems.count { it.activityId in practicedActivityIds } +
                                bookTasks.count { it.activityId in completedGuidedTaskIds }
                            BookCard(
                                modifier = Modifier.weight(1f),
                                book = book,
                                practicedCount = practicedCount,
                                activityCount = bookItems.size + bookTasks.size,
                                onClick = { selectedBookId = book.bookId }
                            )
                        }
                        if (rowBooks.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
                val unassignedActivities = selectedDomainUnassignedActivities
                if (unassignedActivities.isNotEmpty()) {
                    Text(
                        stringResource(R.string.additional_practice),
                        style = MaterialTheme.typography.titleMedium
                    )
                    unassignedActivities.forEachIndexed { index, activity ->
                        ActivityCatalogueCard(
                            index = index + 1,
                            activity = activity,
                            isPractised = activity.activityId in practicedActivityIds,
                            onClick = { selectedActivityId = activity.activityId }
                        )
                    }
                }
                if (domainBooks.isEmpty() && unassignedActivities.isEmpty()) {
                    Text(stringResource(R.string.no_activities_available), style = MaterialTheme.typography.bodyLarge)
                }
            }

            activities.isEmpty() && guidedTasks.isEmpty() -> {
                Text(stringResource(R.string.no_activities_available), style = MaterialTheme.typography.bodyLarge)
            }

            else -> {
                Text(stringResource(R.string.choose_learning_area), style = MaterialTheme.typography.headlineSmall)
                activitiesByDomain.entries.toList().chunked(2).forEach { rowDomains ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        rowDomains.forEach { (domain, domainActivities) ->
                            val domainTasks = guidedTasks.filter { task ->
                                ContentPackSelectionPolicy.subjectForDomain(
                                    skillById[task.skillId]?.domain ?: "General practice",
                                    learnerPathway
                                ) == domain
                            }
                            val practicedCount = domainActivities.count { it.activityId in practicedActivityIds } +
                                domainTasks.count { it.activityId in completedGuidedTaskIds }
                            LearningDomainCard(
                                modifier = Modifier.weight(1f),
                                domain = domain,
                                practicedCount = practicedCount,
                                activityCount = domainActivities.size + domainTasks.size,
                                onClick = {
                                    selectedDomain = domain
                                    selectedBookId = null
                                    selectedUnitId = null
                                    selectedLessonId = null
                                }
                            )
                        }
                        if (rowDomains.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningDomainCard(
    modifier: Modifier = Modifier,
    domain: String,
    practicedCount: Int,
    activityCount: Int,
    onClick: () -> Unit
) {
    val icon = when {
        domain.contains("English", true) || domain.contains("Language", true) -> "📖"
        domain.contains("Math", true) || domain.contains("Numeracy", true) -> "🔢"
        domain.contains("Science", true) || domain.contains("Discovery", true) -> "🔬"
        else -> "🌍"
    }
    val tint = when (icon) {
        "📖" -> Color(0xFFFFF0EA)
        "🔢" -> Color(0xFFEAF6F2)
        "🔬" -> Color(0xFFEDF3FF)
        else -> Color(0xFFFFF7E5)
    }
    Card(
        modifier = modifier.fillMaxWidth().heightIn(min = 145.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = tint)) {
                Text(icon, modifier = Modifier.padding(13.dp), style = MaterialTheme.typography.headlineMedium)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(domain, style = MaterialTheme.typography.titleLarge, color = Color(0xFF263D5B))
                Text(
                    stringResource(R.string.learning_area_progress, practicedCount, activityCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8290A2)
                )
            }
            Text("›", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF7891AC))
        }
    }
}

@Composable
private fun BookCard(
    modifier: Modifier = Modifier,
    book: BookDefinition,
    practicedCount: Int,
    activityCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth().heightIn(min = 150.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("📚", style = MaterialTheme.typography.headlineMedium)
            Text(book.title, style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF263D5B), maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(R.string.learning_area_progress, practicedCount, activityCount),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8290A2)
            )
        }
    }
}

@Composable
private fun UnitCard(
    unit: UnitDefinition,
    practicedCount: Int,
    activityCount: Int,
    enabled: Boolean = true,
    reviewPending: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (enabled) Color.White else Color(0xFFF2F4F7)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 2.dp else 0.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("🗺️", style = MaterialTheme.typography.headlineMedium)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.unit_number_title, unit.sequence, unit.title),
                    style = MaterialTheme.typography.titleMedium, color = Color(0xFF263D5B))
                Text(
                    when {
                        !enabled -> "Not ready yet · no approved activities"
                        reviewPending -> "Review pending · $activityCount activities"
                        else -> stringResource(R.string.learning_area_progress, practicedCount, activityCount)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!enabled) Color(0xFF9AA5B4)
                    else if (reviewPending) Color(0xFF9A713A) else Color(0xFF8290A2)
                )
            }
            Text(if (enabled) "›" else "…", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF9AA5B4))
        }
    }
}

@Composable
private fun LessonCard(
    lesson: LessonDefinition,
    practicedCount: Int,
    activityCount: Int,
    enabled: Boolean = true,
    reviewPending: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (enabled) Color.White else Color(0xFFF2F4F7)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 2.dp else 0.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("✨", style = MaterialTheme.typography.headlineMedium)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.lesson_number_title, lesson.sequence, lesson.title),
                    style = MaterialTheme.typography.titleMedium, color = Color(0xFF263D5B))
                Text(
                    when {
                        !enabled -> "Not ready yet · no approved activities"
                        reviewPending -> "Review pending · $activityCount activities"
                        else -> stringResource(R.string.learning_area_progress, practicedCount, activityCount)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!enabled) Color(0xFF9AA5B4)
                    else if (reviewPending) Color(0xFF9A713A) else Color(0xFF8290A2)
                )
            }
            Text(if (enabled) "›" else "…", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF9AA5B4))
        }
    }
}

@Composable
private fun GuidedTaskCatalogueCard(
    index: Int,
    task: GuidedTaskDefinition,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF6F2))) {
                Text(index.toString(), modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                    style = MaterialTheme.typography.titleLarge, color = Color(0xFF398A6A))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF263D5B), maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(if (isCompleted) R.string.guided_task_completed else R.string.guided_task_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCompleted) Color(0xFF398A6A) else Color(0xFF8290A2)
                )
            }
            Text("✎", style = MaterialTheme.typography.titleLarge, color = Color(0xFF7891AC))
        }
    }
}

@Composable
private fun ActivityCatalogueCard(
    index: Int,
    activity: ActivityDefinition,
    isPractised: Boolean,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3D8))) {
                Text(index.toString(), modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                    style = MaterialTheme.typography.titleLarge, color = Color(0xFF946B22))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(activity.prompt, style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF263D5B), maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (isPractised) {
                    Text(stringResource(R.string.activity_practised), style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF398A6A))
                } else {
                    Text("Tap to start", style = MaterialTheme.typography.labelMedium, color = Color(0xFF8290A2))
                }
            }
            Text("▶", style = MaterialTheme.typography.titleLarge, color = Color(0xFF7891AC))
        }
    }
}
