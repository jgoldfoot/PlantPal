package com.plantpal.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.plantpal.app.data.local.dao.*
import com.plantpal.app.data.local.entity.*

@Database(
    entities = [
        Plant::class,
        CarePlan::class,
        SensorReading::class,
        WateringEvent::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PlantPalDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun carePlanDao(): CarePlanDao
    abstract fun sensorReadingDao(): SensorReadingDao
    abstract fun wateringEventDao(): WateringEventDao

    companion object {
        @Volatile
        private var INSTANCE: PlantPalDatabase? = null

        fun getDatabase(context: Context): PlantPalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlantPalDatabase::class.java,
                    "plantpal_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
