package com.plantpal.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "watering_events",
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId"), Index("timestamp")]
)
data class WateringEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plantId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val calendarEventId: Long? = null,
    val wasAutomatic: Boolean = false, // true if triggered by sensor
    val notes: String? = null
)
