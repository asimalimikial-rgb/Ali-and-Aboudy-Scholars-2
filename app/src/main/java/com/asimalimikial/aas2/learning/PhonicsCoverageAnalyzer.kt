package com.asimalimikial.aas2.learning

import java.util.Locale

/**
 * Checks an explicitly segmented word against the graphemes already taught to a learner.
 *
 * Segmentation is authored/reviewed curriculum data; this class does not guess English
 * pronunciation or split ambiguous spellings. That keeps decodability decisions auditable.
 */
object PhonicsCoverageAnalyzer {
    data class WordPattern(
        val word: String,
        val graphemes: List<String>
    )

    data class Result(
        val normalizedWord: String,
        val normalizedGraphemes: List<String>,
        val unsupportedGraphemes: List<String>,
        val segmentationIsValid: Boolean,
        val isDecodableFromTaughtGraphemes: Boolean
    )

    fun analyze(
        pattern: WordPattern,
        taughtGraphemes: Set<String>
    ): Result {
        val word = normalize(pattern.word)
        val graphemes = pattern.graphemes.map(::normalize)
        val normalizedInventory = taughtGraphemes.map(::normalize).toSet()

        val segmentationIsValid = graphemes.isNotEmpty() &&
            graphemes.all(String::isNotEmpty) &&
            graphemes.joinToString(separator = "") == word

        val unsupported = graphemes
            .filterNot { it in normalizedInventory }
            .distinct()

        return Result(
            normalizedWord = word,
            normalizedGraphemes = graphemes,
            unsupportedGraphemes = unsupported,
            segmentationIsValid = segmentationIsValid,
            isDecodableFromTaughtGraphemes = segmentationIsValid && unsupported.isEmpty()
        )
    }

    private fun normalize(value: String): String =
        value.trim().lowercase(Locale.ROOT)
}
