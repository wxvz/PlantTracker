package com.example.planttracker.work

import android.content.Context
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.planttracker.PlantTrackerApplication
import com.example.planttracker.data.CareType
import com.example.planttracker.data.deleteUnusedPhotos
import com.example.planttracker.data.photosFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private const val TAG = "PhotoCleanup"
private const val ONE_DAY = 24 * 60 * 60 * 1000L

/**
 * Deletes photo files that no care entry uses any more. They are left behind when a plant or an
 * entry is deleted, because the database only stores where the photo is.
 */
class PhotoCleanupWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        return try {
            val repository = (applicationContext as PlantTrackerApplication).repository
            val usedPaths = repository.getEntriesOfType(CareType.PHOTO).first()
                .mapNotNull { it.photoPath }
            val deleted = withContext(Dispatchers.IO) {
                deleteUnusedPhotos(
                    folder = photosFolder(applicationContext.filesDir),
                    usedPaths = usedPaths,
                    // A new photo may not be in the database yet, so today's files are left alone.
                    olderThan = System.currentTimeMillis() - ONE_DAY
                )
            }
            Log.d(TAG, "Unused photos deleted: $deleted")
            Result.success()
        } catch (e: SQLiteException) {
            // Without the list of used photos nothing is deleted. Try again a little later.
            Log.e(TAG, "Could not read the care entries", e)
            Result.retry()
        }
    }
}
