package com.example.planttracker.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planttracker.R
import com.example.planttracker.data.CareEntry
import com.example.planttracker.data.loadSmallPhoto
import com.example.planttracker.ui.theme.PlantTrackerTheme
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A plant's photos in a row that scrolls sideways, newest first, to show how it has grown. */
@Composable
fun PhotoTimeline(photos: List<CareEntry>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.photos),
            style = MaterialTheme.typography.titleMedium
        )
        if (photos.isEmpty()) {
            Text(stringResource(R.string.no_photos))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos, key = { it.id }) { photo -> TimelinePhoto(photo) }
            }
        }
    }
}

/** One photo with the date it was taken. */
@Composable
private fun TimelinePhoto(entry: CareEntry, modifier: Modifier = Modifier) {
    // Opening a file is slow, so it happens away from the main thread. Null until it is ready.
    val photo by produceState<Bitmap?>(initialValue = null, entry.photoPath) {
        value = withContext(Dispatchers.IO) { entry.photoPath?.let { loadSmallPhoto(it) } }
    }
    val date = DateFormat.getDateInstance().format(Date(entry.date))

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // The coloured surface fills the space while the photo loads, or if it is missing.
        Surface(
            modifier = Modifier.size(width = 120.dp, height = 160.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box {
                photo?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = stringResource(R.string.photo_taken_on, date),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Text(text = date, style = MaterialTheme.typography.bodySmall)
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoTimelinePreview() {
    PlantTrackerTheme {
        PhotoTimeline(photos = emptyList())
    }
}
