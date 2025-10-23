package com.plantpal.app.data.local.dao

import androidx.room.*
import com.plantpal.app.data.local.entity.CarePlan
import kotlinx.coroutines.flow.Flow

@Dao
interface CarePlanDao {
    @Query("SELECT * FROM care_plans WHERE plantId = :plantId LIMIT 1")
    fun getCarePlanByPlantId(plantId: Long): Flow<CarePlan?>

    @Query("SELECT * FROM care_plans WHERE plantId = :plantId LIMIT 1")
    suspend fun getCarePlanByPlantIdSync(plantId: Long): CarePlan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCarePlan(carePlan: CarePlan): Long

    @Update
    suspend fun updateCarePlan(carePlan: CarePlan)

    @Delete
    suspend fun deleteCarePlan(carePlan: CarePlan)

    @Query("DELETE FROM care_plans WHERE plantId = :plantId")
    suspend fun deleteCarePlanByPlantId(plantId: Long)
}
