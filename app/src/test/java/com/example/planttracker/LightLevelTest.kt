package com.example.planttracker

import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.isBrightEnough
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks how a light reading is compared with what a plant needs. */
class LightLevelTest {
    // The same spot can suit one plant and be too dark for another.
    @Test
    fun sameLight_suitsSomePlantsOnly() {
        assertTrue(isBrightEnough(3_000f, LightNeed.LOW))
        assertTrue(isBrightEnough(3_000f, LightNeed.MEDIUM))
        assertFalse(isBrightEnough(3_000f, LightNeed.BRIGHT))
    }
}
