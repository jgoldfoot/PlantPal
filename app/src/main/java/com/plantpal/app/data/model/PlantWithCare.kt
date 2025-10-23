package com.plantpal.app.data.model

import com.plantpal.app.data.local.entity.CarePlan
import com.plantpal.app.data.local.entity.Plant
import com.plantpal.app.data.local.entity.SensorReading

data class PlantWithCare(
    val plant: Plant,
    val carePlan: CarePlan?,
    val latestReading: SensorReading?
)

data class PlantDetail(
    val plant: Plant,
    val carePlan: CarePlan?,
    val latestReading: SensorReading?,
    val recentReadings: List<SensorReading>
)
