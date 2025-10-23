package com.plantpal.app.ui.navigation

sealed class Screen(val route: String) {
    object PlantLibrary : Screen("plant_library")
    object AddPlant : Screen("add_plant")
    object PlantDetail : Screen("plant_detail/{plantId}") {
        fun createRoute(plantId: Long) = "plant_detail/$plantId"
    }
    object SensorPairing : Screen("sensor_pairing/{plantId}") {
        fun createRoute(plantId: Long) = "sensor_pairing/$plantId"
    }
    object Settings : Screen("settings")
}
