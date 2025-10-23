package com.plantpal.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.plantpal.app.PlantPalApplication
import com.plantpal.app.ui.viewmodel.PlantDetailViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plantId: Long,
    onNavigateBack: () -> Unit,
    onPairSensor: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as PlantPalApplication

    val viewModel: PlantDetailViewModel = viewModel(
        factory = PlantDetailViewModel.Factory(
            plantId,
            application.plantRepository,
            application.miFloraService,
            application.calendarService,
            application.preferencesManager
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    val plantDetail = uiState.plantDetail

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plantDetail?.plant?.name ?: "Plant Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (plantDetail != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Plant photo
                plantDetail.plant.photoUri?.let { photoUri ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = plantDetail.plant.name,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Species info
                plantDetail.plant.species?.let { species ->
                    Text(
                        text = species,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Sensor section
                SensorSection(
                    plant = plantDetail.plant,
                    latestReading = plantDetail.latestReading,
                    isRefreshing = uiState.isRefreshingSensor,
                    onPairSensor = onPairSensor,
                    onRefresh = { viewModel.refreshSensorData() }
                )

                // Care plan section
                plantDetail.carePlan?.let { carePlan ->
                    CarePlanSection(carePlan = carePlan)
                }

                // Watering controls
                WateringControlsSection(
                    plant = plantDetail.plant,
                    onWaterPlant = { viewModel.recordWatering() },
                    onCreateReminder = { viewModel.createWateringReminder() },
                    onToggleDroughtMode = { enabled, days ->
                        viewModel.toggleDroughtMode(enabled, days)
                    }
                )

                // Historical data preview
                if (plantDetail.recentReadings.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Recent Readings",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${plantDetail.recentReadings.size} readings available",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Error message
                uiState.error?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = error,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            IconButton(onClick = { viewModel.clearError() }) {
                                Icon(Icons.Default.Close, "Dismiss")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SensorSection(
    plant: com.plantpal.app.data.local.entity.Plant,
    latestReading: com.plantpal.app.data.local.entity.SensorReading?,
    isRefreshing: Boolean,
    onPairSensor: () -> Unit,
    onRefresh: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sensor Data",
                    style = MaterialTheme.typography.titleMedium
                )

                if (plant.sensorMacAddress != null) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            }

            if (plant.sensorMacAddress == null) {
                OutlinedButton(
                    onClick = onPairSensor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Bluetooth, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pair Sensor")
                }
            } else if (latestReading != null) {
                // Show sensor readings
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SensorReadingRow(
                        icon = Icons.Default.WaterDrop,
                        label = "Soil Moisture",
                        value = "${latestReading.soilMoisturePercent}%"
                    )
                    SensorReadingRow(
                        icon = Icons.Default.Thermostat,
                        label = "Temperature",
                        value = "${latestReading.temperatureCelsius}°C"
                    )
                    SensorReadingRow(
                        icon = Icons.Default.WbSunny,
                        label = "Light",
                        value = "${latestReading.lightLux} lux"
                    )
                    SensorReadingRow(
                        icon = Icons.Default.Science,
                        label = "Conductivity",
                        value = "${latestReading.soilConductivity} µS/cm"
                    )

                    Divider()

                    Text(
                        text = "Last updated: ${formatTimestamp(latestReading.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                Text(
                    text = "No readings yet. Tap refresh to get data.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SensorReadingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(text = label)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun CarePlanSection(carePlan: com.plantpal.app.data.local.entity.CarePlan) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Care Requirements",
                style = MaterialTheme.typography.titleMedium
            )

            carePlan.wateringFrequencyDays?.let {
                Text("Water every $it days", style = MaterialTheme.typography.bodyMedium)
            }

            carePlan.sunlightRequirement?.let {
                Text(
                    "Light: ${it.replace("_", " ").capitalize()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            carePlan.careNotes?.let {
                Divider()
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun WateringControlsSection(
    plant: com.plantpal.app.data.local.entity.Plant,
    onWaterPlant: () -> Unit,
    onCreateReminder: () -> Unit,
    onToggleDroughtMode: (Boolean, Int?) -> Unit
) {
    var showDroughtDialog by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Watering",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onWaterPlant,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.WaterDrop, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Water Now")
                }

                OutlinedButton(
                    onClick = onCreateReminder,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Notifications, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Remind Me")
                }
            }

            if (plant.isDroughtMode) {
                FilledTonalButton(
                    onClick = { onToggleDroughtMode(false, null) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudOff, null)
                    Spacer(Modifier.width(8.dp))
                    Text("End Drought Mode")
                }
            } else {
                OutlinedButton(
                    onClick = { showDroughtDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.WbSunny, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Enable Drought Mode")
                }
            }
        }
    }

    if (showDroughtDialog) {
        AlertDialog(
            onDismissRequest = { showDroughtDialog = false },
            title = { Text("Enable Drought Mode") },
            text = { Text("Enter the duration in days (typically 7-14 days for cacti/succulents):") },
            confirmButton = {
                TextButton(onClick = {
                    onToggleDroughtMode(true, 14)
                    showDroughtDialog = false
                }) {
                    Text("14 Days")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDroughtDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
