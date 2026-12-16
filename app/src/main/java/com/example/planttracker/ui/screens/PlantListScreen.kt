package com.example.planttracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import com.example.planttracker.data.daysUntilWater
import com.example.planttracker.ui.PlantListUiState
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Home screen. Shows every plant and when it next needs water. */
@Composable
fun PlantListScreen(
    uiState: PlantListUiState,
    onPlantClicked: (Int) -> Unit,
    onAddPlantClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.plants == null || uiState.lastWatered == null) {
            // The database has not answered yet.
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (uiState.plants.isEmpty()) {
            Text(
                text = stringResource(R.string.no_plants),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp)
            )
        } else {
            val now = System.currentTimeMillis()
            // Adaptive fits as many columns as there is room for: one in portrait, two in landscape.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                // Extra space at the bottom keeps the last card clear of the button.
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.plants) { plant ->
                    PlantCard(
                        plant = plant,
                        daysUntilWater = daysUntilWater(plant, uiState.lastWatered[plant.id], now),
                        onClick = { onPlantClicked(plant.id) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddPlantClicked,
            // Screen readers skip the text in this kind of button, so the icon needs the description.
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_plant)
                )
            },
            text = { Text(stringResource(R.string.add_plant)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

/** One plant in the list. Tapping it opens the plant. */
@Composable
fun PlantCard(
    plant: Plant,
    daysUntilWater: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = plant.name, style = MaterialTheme.typography.titleLarge)
            Text(text = plant.location, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = wateringText(daysUntilWater),
                style = MaterialTheme.typography.labelLarge,
                // Overdue plants stand out, but the words say it too.
                color = if (daysUntilWater < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

/** Puts the number of days into words, such as "Overdue by 2 days". */
@Composable
fun wateringText(daysUntilWater: Int): String = when {
    daysUntilWater < 0 ->
        pluralStringResource(R.plurals.overdue_by_days, -daysUntilWater, -daysUntilWater)
    daysUntilWater == 0 -> stringResource(R.string.water_today)
    else -> pluralStringResource(R.plurals.water_in_days, daysUntilWater, daysUntilWater)
}

@Preview(showBackground = true)
@Preview(showBackground = true, widthDp = 900, heightDp = 400)
@Composable
fun PlantListScreenPreview() {
    val now = System.currentTimeMillis()
    PlantTrackerTheme {
        PlantListScreen(
            uiState = PlantListUiState(
                plants = listOf(
                    Plant(1, "Monstera", "Living room", LightNeed.MEDIUM, 7, now),
                    Plant(2, "Basil", "Kitchen", LightNeed.BRIGHT, 0, now)
                ),
                lastWatered = emptyMap()
            ),
            onPlantClicked = {},
            onAddPlantClicked = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyPlantListPreview() {
    PlantTrackerTheme {
        PlantListScreen(
            uiState = PlantListUiState(plants = emptyList(), lastWatered = emptyMap()),
            onPlantClicked = {},
            onAddPlantClicked = {}
        )
    }
}
