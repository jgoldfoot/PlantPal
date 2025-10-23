package com.plantpal.app.data.repository

import com.plantpal.app.data.local.dao.*
import com.plantpal.app.data.local.entity.*
import com.plantpal.app.data.model.PlantDetail
import com.plantpal.app.data.model.PlantWithCare
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class PlantRepository(
    private val plantDao: PlantDao,
    private val carePlanDao: CarePlanDao,
    private val sensorReadingDao: SensorReadingDao,
    private val wateringEventDao: WateringEventDao
) {

    fun getAllPlantsWithCare(): Flow<List<PlantWithCare>> {
        return plantDao.getAllPlants().map { plants ->
            plants.map { plant ->
                val carePlan = carePlanDao.getCarePlanByPlantIdSync(plant.id)
                val latestReading = sensorReadingDao.getLatestReadingByPlantIdSync(plant.id)
                PlantWithCare(plant, carePlan, latestReading)
            }
        }
    }

    fun getPlantDetail(plantId: Long): Flow<PlantDetail?> {
        return combine(
            plantDao.getPlantById(plantId),
            carePlanDao.getCarePlanByPlantId(plantId),
            sensorReadingDao.getLatestReadingByPlantId(plantId),
            sensorReadingDao.getReadingsByPlantId(plantId)
        ) { plant, carePlan, latestReading, readings ->
            plant?.let {
                PlantDetail(
                    plant = it,
                    carePlan = carePlan,
                    latestReading = latestReading,
                    recentReadings = readings.take(100) // Last 100 readings
                )
            }
        }
    }

    suspend fun insertPlant(plant: Plant): Long {
        return plantDao.insertPlant(plant)
    }

    suspend fun updatePlant(plant: Plant) {
        plantDao.updatePlant(plant)
    }

    suspend fun deletePlant(plant: Plant) {
        plantDao.deletePlant(plant)
    }

    suspend fun getPlantById(plantId: Long): Plant? {
        return plantDao.getPlantByIdSync(plantId)
    }

    suspend fun insertCarePlan(carePlan: CarePlan): Long {
        return carePlanDao.insertCarePlan(carePlan)
    }

    suspend fun updateCarePlan(carePlan: CarePlan) {
        carePlanDao.updateCarePlan(carePlan)
    }

    suspend fun getCarePlan(plantId: Long): CarePlan? {
        return carePlanDao.getCarePlanByPlantIdSync(plantId)
    }

    suspend fun insertSensorReading(reading: SensorReading): Long {
        return sensorReadingDao.insertReading(reading)
    }

    fun getLatestReading(plantId: Long): Flow<SensorReading?> {
        return sensorReadingDao.getLatestReadingByPlantId(plantId)
    }

    suspend fun getReadingsInTimeRange(plantId: Long, startTime: Long, endTime: Long): List<SensorReading> {
        return sensorReadingDao.getReadingsInTimeRange(plantId, startTime, endTime)
    }

    suspend fun insertWateringEvent(event: WateringEvent): Long {
        val eventId = wateringEventDao.insertWateringEvent(event)
        plantDao.updateLastWatered(event.plantId, event.timestamp)
        return eventId
    }

    fun getWateringEvents(plantId: Long): Flow<List<WateringEvent>> {
        return wateringEventDao.getWateringEventsByPlantId(plantId)
    }

    suspend fun updateSensorMacAddress(plantId: Long, macAddress: String?) {
        plantDao.updateSensorMacAddress(plantId, macAddress)
    }

    suspend fun updateDroughtMode(
        plantId: Long,
        isDroughtMode: Boolean,
        startDate: Long? = null,
        durationDays: Int? = null
    ) {
        plantDao.updateDroughtMode(plantId, isDroughtMode, startDate, durationDays)
    }

    suspend fun cleanupOldReadings(daysToKeep: Int = 90) {
        val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        sensorReadingDao.deleteOldReadings(cutoffTime)
    }
}
