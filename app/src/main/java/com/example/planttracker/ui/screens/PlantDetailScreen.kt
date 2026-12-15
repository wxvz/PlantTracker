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

/** Shows one plant. Placeholder for now. */
@Composable
fun PlantDetailScreen(
    onEditClicked: () -> Unit,
    onCareLogClicked: () -> Unit,
    onTakePhotoClicked: () -> Unit,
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
        Button(onClick = onEditClicked) {
            Text(stringResource(R.string.edit_plant))
        }
        Button(onClick = onCareLogClicked) {
            Text(stringResource(R.string.care_log_title))
        }
        Button(onClick = onTakePhotoClicked) {
            Text(stringResource(R.string.take_photo))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlantDetailScreenPreview() {
    PlantTrackerTheme {
        PlantDetailScreen(onEditClicked = {}, onCareLogClicked = {}, onTakePhotoClicked = {})
    }
}
