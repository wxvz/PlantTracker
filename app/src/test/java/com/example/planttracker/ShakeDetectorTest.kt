package com.example.planttracker

import com.example.planttracker.ui.ShakeDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks which accelerometer readings count as a shake. */
class ShakeDetectorTest {
    private val shaken = floatArrayOf(20f, 20f, 20f)

    // One shake gives many strong readings, but it should only count once.
    @Test
    fun strongReadings_countOncePerShake() {
        val detector = ShakeDetector()

        assertTrue(detector.isShake(shaken, now = 0))
        assertFalse(detector.isShake(shaken, now = 500))
        assertTrue(detector.isShake(shaken, now = 3_000))
    }
}
