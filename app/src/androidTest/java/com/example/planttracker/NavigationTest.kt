package com.example.planttracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

/** Checks that the main screens can be reached and that Back and Cancel return correctly. */
class NavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /** Taps the button or label with this text. */
    private fun tap(text: String) = composeTestRule.onNodeWithText(text).performClick()

    /** Checks that this text is on the screen. */
    private fun assertShown(text: String) =
        composeTestRule.onNodeWithText(text).assertIsDisplayed()

    // Get started should open the plant list.
    @Test
    fun getStarted_opensPlantList() {
        tap("Get started")
        assertShown("My plants")
    }

    // Cancel on the form should return to the plant list.
    @Test
    fun cancelOnForm_returnsToPlantList() {
        tap("Get started")
        tap("Add plant")
        assertShown("Add or edit plant")
        tap("Cancel")
        assertShown("My plants")
    }

    // The care log opens from a plant, and Back returns to that plant.
    @Test
    fun backFromCareLog_returnsToPlant() {
        tap("Get started")
        tap("Open plant")
        tap("Care log")
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertShown("Edit plant")
    }
}
