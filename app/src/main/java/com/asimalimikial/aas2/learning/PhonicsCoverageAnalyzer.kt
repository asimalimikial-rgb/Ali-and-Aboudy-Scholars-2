package com.asimalimikial.aas2.learning

import java.util.Locale

/**
 * Checks explicit grapheme coverage for a word against the graphemes already taught to a learner.
 *
 * Segmentation is authored/reviewed curriculum data. This is a coverage gate only: it does not
 * validate phoneme correspondence, pronunciation, or split ambiguous English spellings.
 */
object GraphemeCoverageAnalyzer {
    data class WordPattern(
        val word: String,
        val graphemes: List<String>
    )

    data class Result(
        val normalizedWord: String,
        val normalizedGraphemes: List<String>,
        val unsupportedGraphemes: List<String>,
        val segmentationIsValid: Boolean,
        val isFullyCoveredByTaughtGraphemes: Boolean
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
            isFullyCoveredByTaughtGraphemes = segmentationIsValid && unsupported.isEmpty()
        )
    }

    private fun normalize(value: String): String =
        value.trim().lowercase(Locale.ROOT)
}
