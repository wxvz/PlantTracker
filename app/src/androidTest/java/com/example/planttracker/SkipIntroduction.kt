package com.example.planttracker

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/** Opens the plant list. The introduction only shows the first time, so skip it if it is there. */
fun ComposeTestRule.skipIntroduction() {
    if (onAllNodesWithText("Get started").fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithText("Get started").performClick()
    }
}
