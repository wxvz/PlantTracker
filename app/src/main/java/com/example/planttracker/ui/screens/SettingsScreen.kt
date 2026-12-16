package com.example.planttracker.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.ThemeChoice
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Lets the user choose light or dark colours, and see the introduction again. */
@Composable
fun SettingsScreen(
    theme: ThemeChoice,
    onThemeChanged: (ThemeChoice) -> Unit,
    onShowIntroductionClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // The limit stops the settings stretching across the whole screen in landscape.
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.titleMedium
            )
            // Only one theme can be selected at a time.
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeChoice.entries.forEachIndexed { index, choice ->
                    SegmentedButton(
                        selected = choice == theme,
                        onClick = { onThemeChanged(choice) },
                        shape = SegmentedButtonDefaults.itemShape(index, ThemeChoice.entries.size)
                    ) {
                        Text(stringResource(themeName(choice)))
                    }
                }
            }
            OutlinedButton(
                onClick = onShowIntroductionClicked,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.show_introduction))
            }
        }
    }
}

/** The word shown for each theme. */
@StringRes
private fun themeName(theme: ThemeChoice): Int = when (theme) {
    ThemeChoice.SYSTEM -> R.string.theme_system
    ThemeChoice.LIGHT -> R.string.theme_light
    ThemeChoice.DARK -> R.string.theme_dark
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    PlantTrackerTheme {
        SettingsScreen(
            theme = ThemeChoice.SYSTEM,
            onThemeChanged = {},
            onShowIntroductionClicked = {}
        )
    }
}
