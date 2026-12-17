package com.example.planttracker.data

import java.util.TimeZone

private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L

/** Turns a time in milliseconds into a day number, so that two times on the same date are equal. */
private fun dayNumber(time: Long): Long {
    val localTime = time + TimeZone.getDefault().getOffset(time)
    return localTime / MILLIS_PER_DAY
}

/** True when both times are on the same date. */
fun isSameDay(first: Long, second: Long): Boolean = dayNumber(first) == dayNumber(second)

/**
 * Days until the plant needs water. 0 means today, and a negative number means it is overdue.
 * A plant that has never been watered is counted from the day it was added.
 */
fun daysUntilWater(plant: Plant, lastWatered: Long?, now: Long): Int {
    val countFrom = lastWatered ?: plant.dateAdded
    val dueDay = dayNumber(countFrom) + plant.waterEveryDays
    return (dueDay - dayNumber(now)).toInt()
}

/** The latest watering of each plant, found by plant id. The waterings must be newest first. */
fun lastWateredDates(waterings: List<CareEntry>): Map<Int, Long> =
    waterings.groupBy { it.plantId }.mapValues { (_, entries) -> entries.first().date }

/** The plants that need water today or are overdue. The waterings must be newest first. */
fun plantsToWater(plants: List<Plant>, waterings: List<CareEntry>, now: Long): List<Plant> {
    val lastWatered = lastWateredDates(waterings)
    return plants.filter { plant -> daysUntilWater(plant, lastWatered[plant.id], now) <= 0 }
}
