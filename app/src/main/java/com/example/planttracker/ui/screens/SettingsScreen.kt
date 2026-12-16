package com.example.planttracker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.planttracker.R
import com.example.planttracker.data.ThemeChoice
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** Lets the user turn reminders on or off, choose light or dark colours, and see the introduction again. */
@Composable
fun SettingsScreen(
    areRemindersOn: Boolean,
    onRemindersChanged: (Boolean) -> Unit,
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
            ReminderSetting(isOn = areRemindersOn, onChanged = onRemindersChanged)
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

/** The reminder switch. Asks for the notification permission when it is turned on. */
@Composable
private fun ReminderSetting(
    isOn: Boolean,
    onChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notifications = NotificationManagerCompat.from(context)
    var isAllowed by remember { mutableStateOf(notifications.areNotificationsEnabled()) }
    // True once the user has said no, so the screen can explain why the switch stays off.
    var isDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isAllowed = isGranted
        isDenied = !isGranted
        if (isGranted) onChanged(true)
    }

    // Check again when the user comes back, because they may have changed it in the settings.
    LifecycleResumeEffect(Unit) {
        isAllowed = notifications.areNotificationsEnabled()
        onPauseOrDispose { }
    }

    fun onSwitched(turnOn: Boolean) {
        if (!turnOn || isAllowed) {
            onChanged(turnOn)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Before Android 13 there is no question to show, only the phone's settings.
            isDenied = true
        }
    }

    Column(modifier = modifier) {
        Row(
            // The whole row can be tapped, not just the small switch.
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = isOn, role = Role.Switch, onValueChange = ::onSwitched),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.care_reminders),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(stringResource(R.string.care_reminders_description))
            }
            // The row handles the tap, so the switch itself does not need to.
            Switch(checked = isOn, onCheckedChange = null)
        }
        if (!isAllowed && (isDenied || isOn)) {
            Text(
                text = stringResource(R.string.notifications_denied),
                color = MaterialTheme.colorScheme.error
            )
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
            areRemindersOn = true,
            onRemindersChanged = {},
            theme = ThemeChoice.SYSTEM,
            onThemeChanged = {},
            onShowIntroductionClicked = {}
        )
    }
}
