package com.plantpal.app

import android.app.Application
import com.plantpal.app.bluetooth.MiFloraService
import com.plantpal.app.calendar.CalendarService
import com.plantpal.app.data.api.ClaudeApiService
import com.plantpal.app.data.local.PlantPalDatabase
import com.plantpal.app.data.preferences.PreferencesManager
import com.plantpal.app.data.repository.ClaudeRepository
import com.plantpal.app.data.repository.PlantRepository
import com.plantpal.app.worker.SensorPollingWorker

class PlantPalApplication : Application() {

    // Database
    val database: PlantPalDatabase by lazy {
        PlantPalDatabase.getDatabase(this)
    }

    // Preferences
    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(this)
    }

    // Repositories
    val plantRepository: PlantRepository by lazy {
        PlantRepository(
            database.plantDao(),
            database.carePlanDao(),
            database.sensorReadingDao(),
            database.wateringEventDao()
        )
    }

    val claudeRepository: ClaudeRepository by lazy {
        ClaudeRepository(ClaudeApiService.create())
    }

    // Services
    val miFloraService: MiFloraService by lazy {
        MiFloraService(this)
    }

    val calendarService: CalendarService by lazy {
        CalendarService(this)
    }

    override fun onCreate() {
        super.onCreate()

        // Schedule periodic sensor polling
        SensorPollingWorker.schedulePeriodicPolling(this, intervalHours = 1)
    }
}
