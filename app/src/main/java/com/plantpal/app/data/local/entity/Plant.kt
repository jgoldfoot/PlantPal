package com.plantpal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val species: String? = null,
    val photoUri: String? = null,
    val sensorMacAddress: String? = null,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastWatered: Long? = null,
    val isDroughtMode: Boolean = false,
    val droughtStartDate: Long? = null,
    val droughtDurationDays: Int? = null,
    val notes: String? = null
)
