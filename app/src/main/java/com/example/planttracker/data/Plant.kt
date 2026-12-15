package com.example.planttracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** How much light a plant needs. */
enum class LightNeed { LOW, MEDIUM, BRIGHT }

/** One plant. Each property is a column in the "plants" table. */
@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val location: String,
    val lightNeed: LightNeed,
    val waterEveryDays: Int,
    // When the plant was added, in milliseconds. Used to work out when a
    // plant is due if it has never been watered.
    val dateAdded: Long
)
