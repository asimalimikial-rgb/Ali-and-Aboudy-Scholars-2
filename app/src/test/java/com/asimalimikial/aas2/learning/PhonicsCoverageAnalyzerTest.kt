package com.asimalimikial.aas2.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GraphemeCoverageAnalyzerTest {
    @Test
    fun fullyTaughtDigraphPatternPassesCoverageGate() {
        val result = GraphemeCoverageAnalyzer.analyze(
            pattern = GraphemeCoverageAnalyzer.WordPattern("Ship", listOf("sh", "i", "p")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertTrue(result.segmentationIsValid)
        assertTrue(result.isFullyCoveredByTaughtGraphemes)
        assertEquals(emptyList<String>(), result.unsupportedGraphemes)
    }

    @Test
    fun reportsGraphemesNotYetTaught() {
        val result = GraphemeCoverageAnalyzer.analyze(
            pattern = GraphemeCoverageAnalyzer.WordPattern("ship", listOf("sh", "i", "p")),
            taughtGraphemes = setOf("sh", "i")
        )

        assertFalse(result.isFullyCoveredByTaughtGraphemes)
        assertEquals(listOf("p"), result.unsupportedGraphemes)
    }

    @Test
    fun rejectsSegmentationThatDoesNotReconstructTheWord() {
        val result = GraphemeCoverageAnalyzer.analyze(
            pattern = GraphemeCoverageAnalyzer.WordPattern("ship", listOf("sh", "i")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertFalse(result.segmentationIsValid)
        assertFalse(result.isFullyCoveredByTaughtGraphemes)
    }

    @Test
    fun normalizesCaseAndWhitespaceWithoutGuessingSegmentation() {
        val result = GraphemeCoverageAnalyzer.analyze(
            pattern = GraphemeCoverageAnalyzer.WordPattern("  SHIP ", listOf(" SH ", "I", "p ")),
            taughtGraphemes = setOf("sh", "i", "p")
        )

        assertTrue(result.isFullyCoveredByTaughtGraphemes)
        assertEquals("ship", result.normalizedWord)
        assertEquals(listOf("sh", "i", "p"), result.normalizedGraphemes)
    }
}
