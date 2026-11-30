package com.asimalimikial.aas2.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhonicsCoverageAnalyzerTest {
    @Test
    fun fullyTaughtDigraphPatternIsDecodable() {
        val result = PhonicsCoverageAnalyzer.analyze(
            pattern = PhonicsCoverageAnalyzer.WordPattern("Ship", listOf("sh", "i", "p")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertTrue(result.segmentationIsValid)
        assertTrue(result.isDecodableFromTaughtGraphemes)
        assertEquals(emptyList<String>(), result.unsupportedGraphemes)
    }

    @Test
    fun reportsGraphemesNotYetTaught() {
        val result = PhonicsCoverageAnalyzer.analyze(
            pattern = PhonicsCoverageAnalyzer.WordPattern("ship", listOf("sh", "i", "p")),
            taughtGraphemes = setOf("sh", "i")
        )

        assertFalse(result.isDecodableFromTaughtGraphemes)
        assertEquals(listOf("p"), result.unsupportedGraphemes)
    }

    @Test
    fun rejectsSegmentationThatDoesNotReconstructTheWord() {
        val result = PhonicsCoverageAnalyzer.analyze(
            pattern = PhonicsCoverageAnalyzer.WordPattern("ship", listOf("sh", "i")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertFalse(result.segmentationIsValid)
        assertFalse(result.isDecodableFromTaughtGraphemes)
    }

    @Test
    fun normalizesCaseAndWhitespaceWithoutGuessingSegmentation() {
        val result = PhonicsCoverageAnalyzer.analyze(
            pattern = PhonicsCoverageAnalyzer.WordPattern("  SHIP ", listOf(" SH ", "I", "p ")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertTrue(result.isDecodableFromTaughtGraphemes)
        assertEquals("ship", result.normalizedWord)
        assertEquals(listOf("sh", "i", "p"), result.normalizedGraphemes)
    }
}
