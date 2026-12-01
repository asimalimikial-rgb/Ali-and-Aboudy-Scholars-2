package com.asimalimikial.aas2.ui

/**
 * Defines the automatic spoken order for a single-choice activity.
 * The list order matches the visible prompt and option order; no manual replay control is required.
 */
internal object ActivityAudioSequence {
    fun question(promptPath: String?, optionPaths: List<String?>): List<String> =
        listOfNotNull(promptPath) + optionPaths.filterNotNull()

    fun afterAnswer(feedbackPath: String?, correctAnswerPath: String?): List<String> =
        listOfNotNull(feedbackPath, correctAnswerPath)
}
