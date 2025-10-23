package com.plantpal.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "care_plans",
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
data class CarePlan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plantId: Long,

    // Watering
    val wateringFrequencyDays: Int? = null,
    val minSoilMoisturePercent: Int? = null,
    val maxSoilMoisturePercent: Int? = null,

    // Sunlight requirements
    val sunlightRequirement: String? = null, // "full_sun", "partial_shade", "low_light"
    val minLightLux: Int? = null,

    // Temperature
    val minTemperatureCelsius: Float? = null,
    val maxTemperatureCelsius: Float? = null,

    // Seasonal adjustments
    val summerWateringAdjustment: Float? = null, // multiplier, e.g., 1.2 for 20% more
    val winterWateringAdjustment: Float? = null, // multiplier, e.g., 0.7 for 30% less

    // Care notes from AI
    val careNotes: String? = null,
    val specificTips: String? = null,

    // User customization flag
    val isUserCustomized: Boolean = false,

    val lastUpdated: Long = System.currentTimeMillis()
)
