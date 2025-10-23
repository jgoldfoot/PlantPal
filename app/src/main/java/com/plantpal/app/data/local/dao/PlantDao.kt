package com.plantpal.app.data.local.dao

import androidx.room.*
import com.plantpal.app.data.local.entity.Plant
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY dateAdded DESC")
    fun getAllPlants(): Flow<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :plantId")
    fun getPlantById(plantId: Long): Flow<Plant?>

    @Query("SELECT * FROM plants WHERE id = :plantId")
    suspend fun getPlantByIdSync(plantId: Long): Plant?

    @Query("SELECT * FROM plants WHERE sensorMacAddress = :macAddress")
    suspend fun getPlantBySensorMac(macAddress: String): Plant?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: Plant): Long

    @Update
    suspend fun updatePlant(plant: Plant)

    @Delete
    suspend fun deletePlant(plant: Plant)

    @Query("UPDATE plants SET lastWatered = :timestamp WHERE id = :plantId")
    suspend fun updateLastWatered(plantId: Long, timestamp: Long)

    @Query("UPDATE plants SET sensorMacAddress = :macAddress WHERE id = :plantId")
    suspend fun updateSensorMacAddress(plantId: Long, macAddress: String?)

    @Query("UPDATE plants SET isDroughtMode = :isDroughtMode, droughtStartDate = :startDate, droughtDurationDays = :durationDays WHERE id = :plantId")
    suspend fun updateDroughtMode(
        plantId: Long,
        isDroughtMode: Boolean,
        startDate: Long?,
        durationDays: Int?
    )
}
