package com.example.planttracker.ui.screens

import android.hardware.Sensor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import com.example.planttracker.data.daysUntilWater
import com.example.planttracker.data.isBrightEnough
import com.example.planttracker.data.minimumLux
import com.example.planttracker.ui.PlantDetailUiState
import com.example.planttracker.ui.SensorReadings
import com.example.planttracker.ui.hasSensor
import com.example.planttracker.ui.isLandscape
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Shows one plant and the things you can do with it. Uses two columns in landscape. */
@Composable
fun PlantDetailScreen(
    uiState: PlantDetailUiState,
    onMarkWateredClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onCareLogClicked: () -> Unit,
    onTakePhotoClicked: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable keeps the question open when the phone is rotated.
    var isDeleteDialogOpen by rememberSaveable { mutableStateOf(false) }

    if (uiState.plant == null || uiState.entries == null) {
        // The database has not answered yet.
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (isLandscape()) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Each half scrolls on its own.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PlantInformation(uiState.plant, uiState.lastWatered)
                LightCard(lightNeed = uiState.plant.lightNeed)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PlantActions(
                    isWateredToday = uiState.isWateredToday,
                    onMarkWateredClicked = onMarkWateredClicked,
                    onEditClicked = onEditClicked,
                    onCareLogClicked = onCareLogClicked,
                    onTakePhotoClicked = onTakePhotoClicked,
                    onDeleteClicked = { isDeleteDialogOpen = true }
                )
                PhotoTimeline(photos = uiState.photos)
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            PlantInformation(uiState.plant, uiState.lastWatered)
            LightCard(lightNeed = uiState.plant.lightNeed)
            PlantActions(
                isWateredToday = uiState.isWateredToday,
                onMarkWateredClicked = onMarkWateredClicked,
                onEditClicked = onEditClicked,
                onCareLogClicked = onCareLogClicked,
                onTakePhotoClicked = onTakePhotoClicked,
                onDeleteClicked = { isDeleteDialogOpen = true }
            )
            PhotoTimeline(photos = uiState.photos)
        }
    }

    if (isDeleteDialogOpen && uiState.plant != null) {
        DeleteDialog(
            title = stringResource(R.string.delete_plant_question, uiState.plant.name),
            message = stringResource(R.string.delete_plant_message),
            onConfirmed = {
                isDeleteDialogOpen = false
                onDeleteConfirmed()
            },
            onDismissed = { isDeleteDialogOpen = false }
        )
    }
}

/** The plant's name, where it lives, what it needs and when it needs water. */
@Composable
private fun PlantInformation(plant: Plant, lastWatered: Long?, modifier: Modifier = Modifier) {
    val daysUntilWater = daysUntilWater(plant, lastWatered, System.currentTimeMillis())
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = plant.name, style = MaterialTheme.typography.headlineMedium)
        Text(text = plant.location, style = MaterialTheme.typography.titleMedium)
        Text(
            text = wateringText(daysUntilWater),
            style = MaterialTheme.typography.titleMedium,
            color = if (daysUntilWater < 0) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
        Text(
            pluralStringResource(
                R.plurals.water_every_days,
                plant.waterEveryDays,
                plant.waterEveryDays
            )
        )
        Text(
            stringResource(
                when (plant.lightNeed) {
                    LightNeed.LOW -> R.string.needs_low_light
                    LightNeed.MEDIUM -> R.string.needs_medium_light
                    LightNeed.BRIGHT -> R.string.needs_bright_light
                }
            )
        )
    }
}

/** Uses the light sensor to show whether the phone's spot is bright enough for the plant. */
@Composable
private fun LightCard(lightNeed: LightNeed, modifier: Modifier = Modifier) {
    val hasLightSensor = hasSensor(LocalContext.current, Sensor.TYPE_LIGHT)
    // Null until the sensor sends its first reading.
    var lux by remember { mutableStateOf<Float?>(null) }
    SensorReadings(Sensor.TYPE_LIGHT) { values -> lux = values[0] }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.light_here_now),
                style = MaterialTheme.typography.titleMedium
            )
            val reading = lux
            if (!hasLightSensor) {
                Text(stringResource(R.string.no_light_sensor))
            } else if (reading == null) {
                Text(stringResource(R.string.waiting_for_light))
            } else {
                // A full bar means the plant gets all the light it needs.
                LinearProgressIndicator(
                    progress = { (reading / minimumLux(lightNeed)).coerceAtMost(1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    stringResource(
                        if (isBrightEnough(reading, lightNeed)) {
                            R.string.bright_enough
                        } else {
                            R.string.too_dark
                        }
                    )
                )
            }
        }
    }
}

/** The buttons on the plant page. */
@Composable
private fun PlantActions(
    isWateredToday: Boolean,
    onMarkWateredClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onCareLogClicked: () -> Unit,
    onTakePhotoClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onMarkWateredClicked,
            // One watering a day is enough, so the button turns off after it is used.
            enabled = !isWateredToday,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(
                    if (isWateredToday) R.string.watered_today else R.string.mark_watered
                )
            )
        }
        Text(
            text = stringResource(R.string.shake_hint),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        OutlinedButton(onClick = onTakePhotoClicked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.take_photo))
        }
        OutlinedButton(onClick = onCareLogClicked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.care_log_title))
        }
        OutlinedButton(onClick = onEditClicked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.edit_plant))
        }
        TextButton(onClick = onDeleteClicked, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.delete_plant),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Asks before something is deleted, because it cannot be brought back. */
@Composable
fun DeleteDialog(
    title: String,
    message: String,
    onConfirmed: () -> Unit,
    onDismissed: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissed,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirmed) {
                Text(
                    text = stringResource(R.string.delete),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissed) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, device = "spec:width=900dp,height=400dp,orientation=landscape")
@Composable
fun PlantDetailScreenPreview() {
    PlantTrackerTheme {
        PlantDetailScreen(
            uiState = PlantDetailUiState(
                plant = Plant(
                    id = 1,
                    name = "Monstera",
                    location = "Living room",
                    lightNeed = LightNeed.MEDIUM,
                    waterEveryDays = 7,
                    dateAdded = System.currentTimeMillis()
                ),
                entries = emptyList()
            ),
            onMarkWateredClicked = {},
            onEditClicked = {},
            onCareLogClicked = {},
            onTakePhotoClicked = {},
            onDeleteConfirmed = {}
        )
    }
}
