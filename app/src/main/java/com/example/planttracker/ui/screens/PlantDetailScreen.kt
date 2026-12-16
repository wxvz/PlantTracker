package com.example.planttracker.ui.screens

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import com.example.planttracker.data.daysUntilWater
import com.example.planttracker.ui.PlantDetailUiState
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
                    .padding(vertical = 16.dp)
            ) {
                PlantInformation(uiState.plant, uiState.lastWatered)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp)
            ) {
                PlantActions(
                    onMarkWateredClicked = onMarkWateredClicked,
                    onEditClicked = onEditClicked,
                    onCareLogClicked = onCareLogClicked,
                    onTakePhotoClicked = onTakePhotoClicked,
                    onDeleteClicked = { isDeleteDialogOpen = true }
                )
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
            PlantActions(
                onMarkWateredClicked = onMarkWateredClicked,
                onEditClicked = onEditClicked,
                onCareLogClicked = onCareLogClicked,
                onTakePhotoClicked = onTakePhotoClicked,
                onDeleteClicked = { isDeleteDialogOpen = true }
            )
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

/** The buttons on the plant page. */
@Composable
private fun PlantActions(
    onMarkWateredClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onCareLogClicked: () -> Unit,
    onTakePhotoClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onMarkWateredClicked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.mark_watered))
        }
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
