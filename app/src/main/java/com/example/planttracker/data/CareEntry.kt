package com.example.planttracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** The kinds of care that can be logged. */
enum class CareType { WATER, FEED, REPOT, PHOTO }

/**
 * One thing done for a plant, such as a watering or a photo.
 * plantId links the entry to its plant. CASCADE means that deleting
 * a plant also deletes its entries.
 */
@Entity(
    tableName = "care_entries",
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class CareEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val type: CareType,
    // When it was done, in milliseconds.
    val date: Long,
    val note: String = "",
    // Where the photo is saved. Only used when type is PHOTO.
    val photoPath: String? = null
)
