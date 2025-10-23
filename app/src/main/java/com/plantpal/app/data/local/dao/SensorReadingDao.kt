package com.plantpal.app.data.local.dao

import androidx.room.*
import com.plantpal.app.data.local.entity.SensorReading
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorReadingDao {
    @Query("SELECT * FROM sensor_readings WHERE plantId = :plantId ORDER BY timestamp DESC")
    fun getReadingsByPlantId(plantId: Long): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings WHERE plantId = :plantId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestReadingByPlantId(plantId: Long): Flow<SensorReading?>

    @Query("SELECT * FROM sensor_readings WHERE plantId = :plantId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReadingByPlantIdSync(plantId: Long): SensorReading?

    @Query("SELECT * FROM sensor_readings WHERE plantId = :plantId AND timestamp >= :startTime ORDER BY timestamp ASC")
    fun getReadingsByPlantIdSince(plantId: Long, startTime: Long): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings WHERE plantId = :plantId AND timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp ASC")
    suspend fun getReadingsInTimeRange(plantId: Long, startTime: Long, endTime: Long): List<SensorReading>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: SensorReading): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(readings: List<SensorReading>)

    @Delete
    suspend fun deleteReading(reading: SensorReading)

    @Query("DELETE FROM sensor_readings WHERE plantId = :plantId")
    suspend fun deleteReadingsByPlantId(plantId: Long)

    @Query("DELETE FROM sensor_readings WHERE timestamp < :cutoffTime")
    suspend fun deleteOldReadings(cutoffTime: Long)
}
