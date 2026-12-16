package com.example.planttracker.data

import java.util.TimeZone

private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L

/** Turns a time in milliseconds into a day number, so that two times on the same date are equal. */
private fun dayNumber(time: Long): Long {
    val localTime = time + TimeZone.getDefault().getOffset(time)
    return localTime / MILLIS_PER_DAY
}

/**
 * Days until the plant needs water. 0 means today, and a negative number means it is overdue.
 * A plant that has never been watered is counted from the day it was added.
 */
fun daysUntilWater(plant: Plant, lastWatered: Long?, now: Long): Int {
    val countFrom = lastWatered ?: plant.dateAdded
    val dueDay = dayNumber(countFrom) + plant.waterEveryDays
    return (dueDay - dayNumber(now)).toInt()
}
