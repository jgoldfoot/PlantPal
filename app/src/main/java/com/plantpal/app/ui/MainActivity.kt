package com.plantpal.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.plantpal.app.PlantPalApplication
import com.plantpal.app.ui.navigation.Screen
import com.plantpal.app.ui.screen.*
import com.plantpal.app.ui.theme.PlantPalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PlantPalTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PlantPalApp()
                }
            }
        }
    }
}

@Composable
fun PlantPalApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.PlantLibrary.route
    ) {
        composable(Screen.PlantLibrary.route) {
            PlantLibraryScreen(
                onAddPlant = { navController.navigate(Screen.AddPlant.route) },
                onPlantClick = { plantId ->
                    navController.navigate(Screen.PlantDetail.createRoute(plantId))
                },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.AddPlant.route) {
            AddPlantScreen(
                onNavigateBack = { navController.popBackStack() },
                onPlantAdded = { plantId ->
                    navController.popBackStack()
                    navController.navigate(Screen.PlantDetail.createRoute(plantId))
                }
            )
        }

        composable(
            route = Screen.PlantDetail.route,
            arguments = listOf(navArgument("plantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getLong("plantId") ?: 0L
            PlantDetailScreen(
                plantId = plantId,
                onNavigateBack = { navController.popBackStack() },
                onPairSensor = {
                    navController.navigate(Screen.SensorPairing.createRoute(plantId))
                }
            )
        }

        composable(
            route = Screen.SensorPairing.route,
            arguments = listOf(navArgument("plantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getLong("plantId") ?: 0L
            SensorPairingScreen(
                plantId = plantId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
