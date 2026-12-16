package com.example.planttracker

import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import com.example.planttracker.data.daysUntilWater
import org.junit.Assert.assertEquals
import org.junit.Test

/** Checks the sum that decides when a plant needs water. */
class WateringScheduleTest {
    private val day = 24 * 60 * 60 * 1000L

    // Added on day 100 and needs water every 7 days.
    private val plant = Plant(
        id = 1,
        name = "Monstera",
        location = "Living room",
        lightNeed = LightNeed.MEDIUM,
        waterEveryDays = 7,
        dateAdded = 100 * day
    )

    // Watered on day 110, so it is due on day 117. On day 114 that is 3 days away.
    @Test
    fun wateredPlant_countsFromLastWatering() {
        assertEquals(3, daysUntilWater(plant, lastWatered = 110 * day, now = 114 * day))
    }

    // Due on day 117, so by day 119 it is 2 days overdue.
    @Test
    fun latePlant_givesNegativeDays() {
        assertEquals(-2, daysUntilWater(plant, lastWatered = 110 * day, now = 119 * day))
    }
}
