package com.example.planttracker.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.CareEntry
import com.example.planttracker.data.CareType
import com.example.planttracker.ui.CareLogUiState
import com.example.planttracker.ui.theme.PlantTrackerTheme
import java.text.DateFormat
import java.util.Date

/** Care history of one plant, newest first. */
@Composable
fun CareLogScreen(
    uiState: CareLogUiState,
    onAddClicked: () -> Unit,
    onEditClicked: (CareEntry) -> Unit,
    onDeleteClicked: (CareEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.entries == null) {
            // The database has not answered yet.
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (uiState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.no_entries),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp)
            )
        } else {
            // One column in portrait and two in landscape, like the plant list.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.entries) { entry ->
                    CareEntryCard(
                        entry = entry,
                        onEditClicked = { onEditClicked(entry) },
                        onDeleteClicked = { onDeleteClicked(entry) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddClicked,
            // Screen readers skip the text in this kind of button, so the icon needs the description.
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_entry)
                )
            },
            text = { Text(stringResource(R.string.add_entry)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

/** One entry: what was done, when, and a note if there is one. */
@Composable
private fun CareEntryCard(
    entry: CareEntry,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(careTypeName(entry.type)),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    // Writes the date the way the phone's language does.
                    text = DateFormat.getDateInstance().format(Date(entry.date)),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (entry.note.isNotEmpty()) {
                    Text(text = entry.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onClick = onEditClicked) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_entry))
            }
            IconButton(onClick = onDeleteClicked) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_entry))
            }
        }
    }
}

/** Dialog for adding an entry or changing one. */
@Composable
fun CareEntryDialog(
    entry: CareEntry,
    onTypeChanged: (CareType) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSaveClicked: () -> Unit,
    onDismissed: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissed,
        title = {
            Text(stringResource(if (entry.id == 0) R.string.add_entry else R.string.edit_entry))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Photos are added with the camera, so a photo entry can only change its note.
                if (entry.type != CareType.PHOTO) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (type in listOf(CareType.WATER, CareType.FEED, CareType.REPOT)) {
                            FilterChip(
                                selected = entry.type == type,
                                onClick = { onTypeChanged(type) },
                                label = { Text(stringResource(careTypeName(type))) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = entry.note,
                    onValueChange = onNoteChanged,
                    label = { Text(stringResource(R.string.note_label)) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSaveClicked) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismissed) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/** The word shown for each kind of care. */
@StringRes
private fun careTypeName(type: CareType): Int = when (type) {
    CareType.WATER -> R.string.care_water
    CareType.FEED -> R.string.care_feed
    CareType.REPOT -> R.string.care_repot
    CareType.PHOTO -> R.string.care_photo
}

@Preview(showBackground = true)
@Preview(showBackground = true, device = "spec:width=900dp,height=400dp,orientation=landscape")
@Composable
fun CareLogScreenPreview() {
    val now = System.currentTimeMillis()
    PlantTrackerTheme {
        CareLogScreen(
            uiState = CareLogUiState(
                entries = listOf(
                    CareEntry(id = 1, plantId = 1, type = CareType.WATER, date = now),
                    CareEntry(id = 2, plantId = 1, type = CareType.FEED, date = now, note = "Half dose")
                )
            ),
            onAddClicked = {},
            onEditClicked = {},
            onDeleteClicked = {}
        )
    }
}
