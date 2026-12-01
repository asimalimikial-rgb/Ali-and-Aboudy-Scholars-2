package com.asimalimikial.aas2.ui

/** Defines the automatic spoken order for a single-choice learning activity. */
internal object ActivityAudioSequence {
    fun question(promptPath: String?, optionPaths: List<String?>): List<String> =
        listOfNotNull(promptPath) + optionPaths.filterNotNull()

    fun afterAnswer(feedbackPath: String?, correctAnswerPath: String?): List<String> =
        listOfNotNull(feedbackPath, correctAnswerPath)
}
