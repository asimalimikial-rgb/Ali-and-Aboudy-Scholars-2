package com.asimalimikial.aas2.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.asimalimikial.aas2.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonalBookShelfFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun learningCatalogueShowsOnlyTheSelectedLearnersBooks() {
        waitForText("Ali · KG2")
        composeRule.onNodeWithText("Ali · KG2").performClick()
        waitForText("All Subjects")

        waitForText("English & Literacy")
        composeRule.onNodeWithText("English & Literacy").performClick()
        waitForText("Hop, Skip and Jump — Senior KG Complete Kit")
        composeRule.onNodeWithText("Hop, Skip and Jump — Senior KG Complete Kit").assertIsDisplayed()
        composeRule.onNodeWithText("Hop, Skip and Jump — Senior KG Complete Kit").performClick()
        assertTrue(composeRule.onAllNodesWithText("Macmillan English World — Level 2 Pupil's Book Pack").fetchSemanticsNodes().isEmpty())
        returnToLearningAreasFromSingleBook()

        waitForText("Mathematics")
        composeRule.onNodeWithText("Mathematics").performClick()
        waitForText("Maths Xpress — Senior KG")
        composeRule.onNodeWithText("Maths Xpress — Senior KG").assertIsDisplayed()
        composeRule.onNodeWithText("Maths Xpress — Senior KG").performClick()
        assertTrue(composeRule.onAllNodesWithText("Macmillan Mathematics — Level 2A").fetchSemanticsNodes().isEmpty())

        returnToLearningAreasFromSingleBook()
        waitForText("Back to learning space")
        composeRule.onNodeWithText("Back to learning space").performClick()
        waitForText("Switch learner")
        composeRule.onNodeWithText("Switch learner").performClick()

        waitForText("Aboudy · Grade 2")
        composeRule.onNodeWithText("Aboudy · Grade 2").performClick()
        waitForText("All Subjects")

        waitForText("English")
        composeRule.onNodeWithText("English").performClick()
        waitForText("Macmillan English World — Level 2 Pupil's Book Pack")
        composeRule.onNodeWithText("Macmillan English World — Level 2 Pupil's Book Pack").assertIsDisplayed()
        composeRule.onNodeWithText("Macmillan English World — Level 2 Pupil's Book Pack").performClick()
        assertTrue(composeRule.onAllNodesWithText("Hop, Skip and Jump — Senior KG Complete Kit").fetchSemanticsNodes().isEmpty())
        returnToLearningAreasFromSingleBook()

        waitForText("Mathematics")
        composeRule.onNodeWithText("Mathematics").performClick()
        waitForText("Macmillan Mathematics — Level 2A")
        composeRule.onNodeWithText("Macmillan Mathematics — Level 2A").assertIsDisplayed()
        composeRule.onNodeWithText("Macmillan Mathematics — Level 2A").performClick()
        assertTrue(composeRule.onAllNodesWithText("Maths Xpress — Senior KG").fetchSemanticsNodes().isEmpty())
    }

    private fun returnToLearningAreasFromSingleBook() {
        composeRule.onNodeWithText("Back to books").performClick()
        composeRule.onNodeWithText("Back to learning areas").performClick()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 30_000, conditionDescription = "Expected text: $text") {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
