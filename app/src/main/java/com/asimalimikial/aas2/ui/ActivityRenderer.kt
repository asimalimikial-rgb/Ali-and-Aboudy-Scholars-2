package com.asimalimikial.aas2.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import com.caverock.androidsvg.SVG
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.asimalimikial.aas2.R
import com.asimalimikial.aas2.content.ActivityDefinition
import com.asimalimikial.aas2.learning.ActivityEvaluationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Renders one validated single-choice activity; submission is delegated to the caller. */
@Composable
fun ActivityRenderer(
    activity: ActivityDefinition,
    evaluation: ActivityEvaluationResult?,
    onSubmitAnswer: (String) -> Unit,
    onRetry: () -> Unit,
    hasNextActivity: Boolean,
    onNextActivity: () -> Unit,
    modifier: Modifier = Modifier,
    isSubmitting: Boolean = false,
    submissionError: String? = null,
    canRetry: Boolean = true,
    hasNextActivity: Boolean = false,
    onNextActivity: () -> Unit = {}
) {
    val context = LocalContext.current
    val audioController = remember(activity.activityId) { OfflineAudioController(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(audioController, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) audioController.stop()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioController.release()
        }
    }
    var selectedOptionId by remember(activity.activityId, activity.options) { mutableStateOf<String?>(null) }
    val currentEvaluation = evaluation?.takeIf { it.activityId == activity.activityId }
    val isFinalIncorrect = currentEvaluation?.let { !it.isCorrect && !canRetry } == true
    LaunchedEffect(activity.activityId, currentEvaluation, canRetry) {
        if (currentEvaluation == null) {
            activity.promptAudioAssetPath?.let { audioController.play(it) }
        } else {
            // Stop the question clip even when this activity has no feedback recording.
            audioController.stop()
            val encouragementAudio = when {
                currentEvaluation.isCorrect -> activity.feedbackCorrectAudioAssetPath
                canRetry -> activity.feedbackIncorrectAudioAssetPath
                else -> null
            }
            encouragementAudio?.let { audioController.play(it) }
        }
    }
    val layoutDirection = if (activity.language == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
    val canChangeAnswer = currentEvaluation == null && !isSubmitting
    val checkAnswerLabel = stringResource(
        if (activity.language == "ar") R.string.activity_check_answer_ar else R.string.activity_check_answer_en
    )
    val savingAnswerLabel = stringResource(
        if (activity.language == "ar") R.string.activity_saving_answer_ar else R.string.activity_saving_answer_en
    )

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                activity.promptAudioAssetPath?.let { path ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        AudioClipButton(audioController, path, stringResource(R.string.audio_listen_question))
                    }
                }
                activity.promptImageAssetPath?.let { path ->
                    OptionImage(assetPath = path, contentDescription = activity.prompt)
                }
                Text(
                    activity.prompt,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF263D5B)
                )
                activity.options.forEach { option ->
                    val isSelected = selectedOptionId == option.optionId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                                .wrapContentHeight()
                                .semantics { selected = isSelected },
                            shape = RoundedCornerShape(18.dp),
                            enabled = canChangeAnswer,
                            onClick = { audioController.stop(); selectedOptionId = option.optionId },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) {
                                    Color(0xFFE7F6EF)
                                } else {
                                    Color(0xFFFAFBFD)
                                },
                                contentColor = if (isSelected) {
                                    Color(0xFF27684D)
                                } else {
                                    Color(0xFF344963)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                option.imageAssetPath?.let { path ->
                                    OptionImage(
                                        assetPath = path,
                                        contentDescription = option.text.ifBlank {
                                            stringResource(R.string.picture_answer_option)
                                        }
                                    )
                                }
                                val optionLabel = option.text.ifBlank {
                                    stringResource(R.string.picture_answer_option)
                                }
                                Text(if (isSelected) "✓  $optionLabel" else optionLabel)
                            }
                        }
                        activity.optionAudioAssetPaths[option.optionId]?.let { path ->
                            AudioClipButton(audioController, path, stringResource(R.string.audio_listen_option))
                        }
                    }
                }
                if (currentEvaluation == null) {
                    Button(
                        modifier = Modifier.fillMaxWidth().height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        enabled = selectedOptionId != null && !isSubmitting,
                        onClick = { selectedOptionId?.let { answerId -> audioController.stop(); onSubmitAnswer(answerId) } }
                    ) {
                        Text(if (isSubmitting) savingAnswerLabel else checkAnswerLabel)
                    }
                    if (submissionError != null) {
                        Text(
                            submissionError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Text(
                        if (isFinalIncorrect) stringResource(R.string.activity_final_incorrect_feedback)
                        else currentEvaluation.feedback,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (currentEvaluation.isCorrect) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val feedbackAudio = when {
                        currentEvaluation.isCorrect -> activity.feedbackCorrectAudioAssetPath
                        canRetry -> activity.feedbackIncorrectAudioAssetPath
                        else -> null
                    }
                    feedbackAudio?.let { path ->
                        AudioClipButton(audioController, path, stringResource(R.string.audio_listen_feedback))
                    }
                    if (isFinalIncorrect) {
                        val correctAnswer = activity.options.firstOrNull {
                            it.optionId == activity.correctOptionId
                        }?.text.orEmpty()
                        Text(
                            stringResource(R.string.activity_correct_answer, correctAnswer),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (currentEvaluation.isCorrect || !canRetry) {
                        Button(
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            onClick = {
                                audioController.stop()
                                onNextActivity()
                            }
                        ) {
                            Text(
                                stringResource(
                                    if (hasNextActivity) R.string.activity_next_question
                                    else R.string.activity_finish_lesson
                                )
                            )
                        }
                    } else {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                audioController.stop()
                                selectedOptionId = null
                                onRetry()
                            }
                        ) {
                            Text(stringResource(R.string.activity_try_again))
                        }
                    } else {
                        Button(
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            onClick = {
                                audioController.stop()
                                onNextActivity()
                            }
                        ) {
                            Text(
                                stringResource(
                                    if (hasNextActivity) R.string.activity_next_question
                                    else R.string.activity_finish_lesson
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Plays a generated, bundled audio file only. There is no TTS engine, network request,
 * or silent fallback in the Android playback path.
 */
@Composable
private fun AudioClipButton(
    controller: OfflineAudioController,
    assetPath: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val isActive = controller.activeAssetPath == assetPath
    val hasError = controller.failedAssetPath == assetPath
    val buttonLabel = when {
        isActive && controller.isLoading -> stringResource(R.string.audio_loading)
        isActive && controller.isPlaying -> stringResource(R.string.audio_stop)
        else -> label
    }
    Button(
        modifier = modifier.widthIn(min = 68.dp),
        enabled = true,
        onClick = { controller.toggle(assetPath) }
    ) {
        Text(buttonLabel)
    }
    if (hasError) {
        Text(
            stringResource(R.string.audio_error),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

/**
 * Loads an optional raster illustration from the app's bundled assets.
 * Missing, corrupt, or unsupported images resolve to null; the answer label remains usable.
 * The path is already checked by ContentPackValidator before a pack reaches this renderer.
 */
@Composable
private fun OptionImage(
    assetPath: String,
    contentDescription: String
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = assetPath) {
        value = withContext(Dispatchers.IO) {
            try {
                if (assetPath.endsWith(".svg", ignoreCase = true)) {
                    val picture = SVG.getFromAsset(context.assets, assetPath)
                        .renderToPicture(384, 180)
                    Bitmap.createBitmap(384, 180, Bitmap.Config.ARGB_8888).also { rendered ->
                        Canvas(rendered).drawPicture(picture)
                    }
                } else {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.assets.open(assetPath).use { input ->
                        BitmapFactory.decodeStream(input, null, bounds)
                    }
                    val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight)
                    context.assets.open(assetPath).use { input ->
                        BitmapFactory.decodeStream(
                            input,
                            null,
                            BitmapFactory.Options().apply { inSampleSize = sampleSize }
                        )
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }
    imageBitmap?.let { decoded ->
        Image(
            bitmap = decoded,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            contentScale = ContentScale.Fit
        )
    }
}

/** Keeps large supplied illustrations from allocating their full-resolution bitmap in memory. */
private fun calculateSampleSize(width: Int, height: Int): Int {
    if (width <= 0 || height <= 0) return 1
    var sampleSize = 1
    while (width / sampleSize > 1200 || height / sampleSize > 900) {
        sampleSize *= 2
    }
    return sampleSize
}
