package com.example.planttracker

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test

private const val FIRST_NAME = "Plant added by test"
private const val NEW_NAME = "Plant renamed by test"

/** Adds, edits and deletes a plant by using the screens the way a person would. */
class PlantCrudTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /** Removes the test's plant in case the test stopped before deleting it. */
    @After
    fun removeTestPlant() = runBlocking {
        val application = composeTestRule.activity.application as PlantTrackerApplication
        application.repository.getAllPlants().first()
            .filter { it.name == FIRST_NAME || it.name == NEW_NAME }
            .forEach { application.repository.deletePlant(it) }
    }

    /** Waits until this text is on the screen, because the database can take a moment. */
    private fun waitFor(text: String) = composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** Waits until this text is no longer on the screen. */
    private fun waitUntilGone(text: String) = composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isEmpty()
    }

    @Test
    fun plant_canBeAddedEditedAndDeleted() {
        // Add
        composeTestRule.onNodeWithText("Get started").performClick()
        composeTestRule.onNodeWithContentDescription("Add plant").performClick()
        composeTestRule.onNodeWithText("Name").performTextInput(FIRST_NAME)
        composeTestRule.onNodeWithText("Where it lives").performTextInput("Kitchen")
        composeTestRule.onNodeWithText("Save").performScrollTo().performClick()
        waitFor(FIRST_NAME)

        // Edit
        composeTestRule.onNodeWithText(FIRST_NAME).performClick()
        waitFor("Edit plant")
        composeTestRule.onNodeWithText("Edit plant").performScrollTo().performClick()
        waitFor(FIRST_NAME)
        composeTestRule.onNodeWithText(FIRST_NAME).performTextReplacement(NEW_NAME)
        composeTestRule.onNodeWithText("Save").performScrollTo().performClick()
        waitFor("Delete plant")
        waitFor(NEW_NAME)

        // Delete
        composeTestRule.onNodeWithText("Delete plant").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Delete").performClick()
        waitFor("My plants")
        waitUntilGone(NEW_NAME)
    }
}
