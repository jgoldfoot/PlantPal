package com.plantpal.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sensor_readings",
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
data class SensorReading(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plantId: Long,
    val sensorMacAddress: String,

    // Sensor data
    val soilMoisturePercent: Int,
    val temperatureCelsius: Float,
    val lightLux: Int,
    val soilConductivity: Int, // µS/cm (fertility)

    val timestamp: Long = System.currentTimeMillis(),
    val batteryLevel: Int? = null
)
