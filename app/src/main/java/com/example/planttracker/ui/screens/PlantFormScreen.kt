package com.example.planttracker.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.LightNeed
import com.example.planttracker.ui.MAX_WATER_DAYS
import com.example.planttracker.ui.PlantFormUiState
import com.example.planttracker.ui.isLandscape
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Form for adding or editing a plant. The fields sit side by side in landscape. */
@Composable
fun PlantFormScreen(
    uiState: PlantFormUiState,
    onNameChanged: (String) -> Unit,
    onLocationChanged: (String) -> Unit,
    onLightNeedChanged: (LightNeed) -> Unit,
    onWaterEveryDaysChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // Makes room for the keyboard so that every field can still be scrolled to.
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLandscape()) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NameAndLocationFields(
                    uiState = uiState,
                    onNameChanged = onNameChanged,
                    onLocationChanged = onLocationChanged,
                    modifier = Modifier.weight(1f)
                )
                CareFields(
                    uiState = uiState,
                    onLightNeedChanged = onLightNeedChanged,
                    onWaterEveryDaysChanged = onWaterEveryDaysChanged,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            NameAndLocationFields(
                uiState = uiState,
                onNameChanged = onNameChanged,
                onLocationChanged = onLocationChanged
            )
            CareFields(
                uiState = uiState,
                onLightNeedChanged = onLightNeedChanged,
                onWaterEveryDaysChanged = onWaterEveryDaysChanged
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = onCancelClicked, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.cancel))
            }
            Button(onClick = onSaveClicked, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

/** The plant's name and where it lives. */
@Composable
private fun NameAndLocationFields(
    uiState: PlantFormUiState,
    onNameChanged: (String) -> Unit,
    onLocationChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChanged,
            label = { Text(stringResource(R.string.name_label)) },
            isError = uiState.isNameWrong,
            supportingText = {
                if (uiState.isNameWrong) Text(stringResource(R.string.name_error))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.location,
            onValueChange = onLocationChanged,
            label = { Text(stringResource(R.string.location_label)) },
            isError = uiState.isLocationWrong,
            supportingText = {
                if (uiState.isLocationWrong) Text(stringResource(R.string.location_error))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** How often the plant needs water and how much light it needs. */
@Composable
private fun CareFields(
    uiState: PlantFormUiState,
    onLightNeedChanged: (LightNeed) -> Unit,
    onWaterEveryDaysChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = uiState.waterEveryDays,
            onValueChange = onWaterEveryDaysChanged,
            label = { Text(stringResource(R.string.water_every_label)) },
            isError = uiState.isWaterEveryDaysWrong,
            supportingText = {
                if (uiState.isWaterEveryDaysWrong) {
                    Text(stringResource(R.string.water_every_error, MAX_WATER_DAYS))
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.light_need_label),
                style = MaterialTheme.typography.titleSmall
            )
            // Only one choice can be selected at a time.
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                LightNeed.entries.forEachIndexed { index, lightNeed ->
                    SegmentedButton(
                        selected = uiState.lightNeed == lightNeed,
                        onClick = { onLightNeedChanged(lightNeed) },
                        shape = SegmentedButtonDefaults.itemShape(index, LightNeed.entries.size)
                    ) {
                        Text(stringResource(lightNeedName(lightNeed)))
                    }
                }
            }
        }
    }
}

/** The word shown for each light need. */
@StringRes
fun lightNeedName(lightNeed: LightNeed): Int = when (lightNeed) {
    LightNeed.LOW -> R.string.light_low
    LightNeed.MEDIUM -> R.string.light_medium
    LightNeed.BRIGHT -> R.string.light_bright
}

@Preview(showBackground = true)
@Preview(showBackground = true, device = "spec:width=900dp,height=400dp,orientation=landscape")
@Composable
fun PlantFormScreenPreview() {
    PlantTrackerTheme {
        PlantFormScreen(
            uiState = PlantFormUiState(location = "Living room", isNameWrong = true),
            onNameChanged = {},
            onLocationChanged = {},
            onLightNeedChanged = {},
            onWaterEveryDaysChanged = {},
            onSaveClicked = {},
            onCancelClicked = {}
        )
    }
}
