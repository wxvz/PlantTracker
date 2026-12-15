package com.example.planttracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Home screen. Placeholder until the plants come from the database. */
@Composable
fun PlantListScreen(
    onPlantClicked: (Int) -> Unit,
    onAddPlantClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Temporary: opens plant 1 until the real list is added.
        Button(onClick = { onPlantClicked(1) }) {
            Text(stringResource(R.string.open_plant))
        }
        Button(onClick = onAddPlantClicked) {
            Text(stringResource(R.string.add_plant))
        }
        Button(onClick = onSettingsClicked) {
            Text(stringResource(R.string.settings_title))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlantListScreenPreview() {
    PlantTrackerTheme {
        PlantListScreen(onPlantClicked = {}, onAddPlantClicked = {}, onSettingsClicked = {})
    }
}
