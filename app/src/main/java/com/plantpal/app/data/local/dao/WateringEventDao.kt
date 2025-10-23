package com.plantpal.app.data.local.dao

import androidx.room.*
import com.plantpal.app.data.local.entity.WateringEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface WateringEventDao {
    @Query("SELECT * FROM watering_events WHERE plantId = :plantId ORDER BY timestamp DESC")
    fun getWateringEventsByPlantId(plantId: Long): Flow<List<WateringEvent>>

    @Query("SELECT * FROM watering_events WHERE plantId = :plantId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastWateringEvent(plantId: Long): WateringEvent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWateringEvent(event: WateringEvent): Long

    @Delete
    suspend fun deleteWateringEvent(event: WateringEvent)

    @Query("DELETE FROM watering_events WHERE plantId = :plantId")
    suspend fun deleteWateringEventsByPlantId(plantId: Long)
}
