package com.asimalimikial.aas2.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityAudioSequenceTest {
    @Test
    fun questionIsReadBeforeOptionsInTheirDisplayedOrder() {
        assertEquals(
            listOf("question.ogg", "option-a.ogg", "option-b.ogg", "option-c.ogg"),
            ActivityAudioSequence.question(
                "question.ogg",
                listOf("option-a.ogg", "option-b.ogg", "option-c.ogg")
            )
        )
    }

    @Test
    fun missingOptionalClipDoesNotBreakTheRemainingSequence() {
        assertEquals(
            listOf("question.ogg", "option-c.ogg"),
            ActivityAudioSequence.question("question.ogg", listOf(null, "option-c.ogg"))
        )
    }

    @Test
    fun optionsStillPlayInOrderWhenQuestionRecordingIsAbsent() {
        assertEquals(
            listOf("option-a.ogg", "option-b.ogg", "option-c.ogg"),
            ActivityAudioSequence.question(null, listOf("option-a.ogg", "option-b.ogg", "option-c.ogg"))
        )
    }

    @Test
    fun answerFeedbackPrecedesTheSpokenCorrectAnswer() {
        assertEquals(
            listOf("well-done.ogg", "option-b.ogg"),
            ActivityAudioSequence.afterAnswer("well-done.ogg", "option-b.ogg")
        )
    }

    @Test
    fun absentFeedbackOrAnswerClipsAreSkipped() {
        assertEquals(
            listOf("option-b.ogg"),
            ActivityAudioSequence.afterAnswer(null, "option-b.ogg")
        )
    }
}
