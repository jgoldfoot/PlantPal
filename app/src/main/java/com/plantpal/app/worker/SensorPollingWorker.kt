package com.plantpal.app.worker

import android.content.Context
import androidx.work.*
import com.plantpal.app.bluetooth.MiFloraService
import com.plantpal.app.calendar.CalendarService
import com.plantpal.app.data.local.PlantPalDatabase
import com.plantpal.app.data.local.entity.SensorReading
import com.plantpal.app.data.local.entity.WateringEvent
import com.plantpal.app.data.preferences.PreferencesManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class SensorPollingWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val WORK_NAME = "sensor_polling_work"

        fun schedulePeriodicPolling(context: Context, intervalHours: Long = 1) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .build()

            val pollingRequest = PeriodicWorkRequestBuilder<SensorPollingWorker>(
                intervalHours, TimeUnit.HOURS,
                15, TimeUnit.MINUTES // Flex interval
            )
                .setConstraints(constraints)
                .addTag(WORK_NAME)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                pollingRequest
            )
        }

        fun cancelPolling(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        return try {
            val database = PlantPalDatabase.getDatabase(applicationContext)
            val plantDao = database.plantDao()
            val sensorReadingDao = database.sensorReadingDao()
            val wateringEventDao = database.wateringEventDao()
            val carePlanDao = database.carePlanDao()

            val preferencesManager = PreferencesManager(applicationContext)
            val isMockMode = preferencesManager.isMockSensorMode.first()

            val miFloraService = MiFloraService(applicationContext)
            val calendarService = CalendarService(applicationContext)

            // Get all plants with sensors
            val plants = plantDao.getAllPlants().first()
            val plantsWithSensors = plants.filter { it.sensorMacAddress != null }

            for (plant in plantsWithSensors) {
                try {
                    val reading = if (isMockMode) {
                        // Use mock data for testing
                        miFloraService.generateMockReading()
                    } else {
                        // Read from actual sensor
                        val result = miFloraService.readSensorData(plant.sensorMacAddress!!)
                        result.getOrNull() ?: continue
                    }

                    // Save sensor reading
                    val sensorReading = SensorReading(
                        plantId = plant.id,
                        sensorMacAddress = plant.sensorMacAddress!!,
                        soilMoisturePercent = reading.soilMoisture,
                        temperatureCelsius = reading.temperature,
                        lightLux = reading.lightLux,
                        soilConductivity = reading.soilConductivity,
                        batteryLevel = reading.batteryLevel
                    )
                    sensorReadingDao.insertReading(sensorReading)

                    // Check if watering is needed
                    val carePlan = carePlanDao.getCarePlanByPlantIdSync(plant.id)
                    if (carePlan != null && !plant.isDroughtMode) {
                        val needsWatering = checkIfWateringNeeded(
                            reading.soilMoisture,
                            carePlan.minSoilMoisturePercent
                        )

                        if (needsWatering) {
                            // Check if we haven't already created an event recently
                            val lastEvent = wateringEventDao.getLastWateringEvent(plant.id)
                            val hoursSinceLastEvent = lastEvent?.let {
                                (System.currentTimeMillis() - it.timestamp) / (1000 * 60 * 60)
                            } ?: Long.MAX_VALUE

                            // Only create event if last one was more than 12 hours ago
                            if (hoursSinceLastEvent > 12) {
                                val nextWateringDate = calendarService.calculateNextWateringDate(
                                    plant.lastWatered,
                                    carePlan.wateringFrequencyDays,
                                    summerAdjustment = carePlan.summerWateringAdjustment,
                                    winterAdjustment = carePlan.winterWateringAdjustment
                                )

                                val eventId = calendarService.createWateringEvent(
                                    plant,
                                    nextWateringDate,
                                    reminderMinutesBefore = 60 // 1 hour before
                                )

                                if (eventId != null) {
                                    // Record the watering event request
                                    wateringEventDao.insertWateringEvent(
                                        WateringEvent(
                                            plantId = plant.id,
                                            calendarEventId = eventId,
                                            wasAutomatic = true
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Check drought mode expiry
                    if (plant.isDroughtMode) {
                        val droughtEndDate = plant.droughtStartDate?.let { start ->
                            plant.droughtDurationDays?.let { duration ->
                                start + (duration * 24 * 60 * 60 * 1000L)
                            }
                        }

                        if (droughtEndDate != null && System.currentTimeMillis() > droughtEndDate) {
                            // End drought mode
                            plantDao.updateDroughtMode(plant.id, false, null, null)
                        }
                    }

                } catch (e: Exception) {
                    // Log error but continue with other plants
                    e.printStackTrace()
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private fun checkIfWateringNeeded(
        currentMoisture: Int,
        minMoisture: Int?
    ): Boolean {
        val threshold = minMoisture ?: 30 // Default threshold
        return currentMoisture < threshold
    }
}
