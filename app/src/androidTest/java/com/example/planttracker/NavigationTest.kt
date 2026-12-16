package com.example.planttracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Checks that the main screens can be reached and that Back and Cancel return correctly. */
class NavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // A plant for the tests to open. The high id keeps it apart from real plants.
    private val testPlant = Plant(
        id = 999999,
        name = "Plant used by tests",
        location = "Kitchen",
        lightNeed = LightNeed.MEDIUM,
        waterEveryDays = 7,
        dateAdded = System.currentTimeMillis()
    )

    private val repository
        get() = (composeTestRule.activity.application as PlantTrackerApplication).repository

    @Before
    fun addTestPlant() = runBlocking { repository.insertPlant(testPlant) }

    @After
    fun removeTestPlant() = runBlocking { repository.deletePlant(testPlant) }

    /** Waits for text that comes from the database, which can take a moment to load. */
    private fun waitFor(text: String) = composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** Taps the button or label with this text. */
    private fun tap(text: String) = composeTestRule.onNodeWithText(text).performClick()

    /** Checks that this text is on the screen. */
    private fun assertShown(text: String) =
        composeTestRule.onNodeWithText(text).assertIsDisplayed()

    // Cancel on the form should return to the plant list.
    @Test
    fun cancelOnForm_returnsToPlantList() {
        tap("Get started")
        composeTestRule.onNodeWithContentDescription("Add plant").performClick()
        assertShown("Add or edit plant")
        tap("Cancel")
        assertShown("My plants")
    }

    // The care log opens from a plant, and Back returns to that plant.
    @Test
    fun backFromCareLog_returnsToPlant() {
        tap("Get started")
        waitFor(testPlant.name)
        tap(testPlant.name)
        tap("Care log")
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertShown("Edit plant")
    }
}
