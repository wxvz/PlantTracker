package com.example.planttracker.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import java.io.File
import java.io.IOException

// Longest side of a saved photo, in pixels. Sharp enough for a phone without filling it up.
private const val MAX_PHOTO_SIZE = 1600

private const val JPEG_QUALITY = 90

/** The app's own folder for photos. Other apps cannot see it. */
fun photosFolder(filesDir: File): File = File(filesDir, "photos")

/**
 * Saves a photo the right way up and returns where it is.
 * The camera always gives the picture in the direction its sensor is fitted, and rotation says how
 * far it has to be turned. This is slow, so do not call it on the main thread.
 */
fun savePhoto(photo: Bitmap, rotation: Int, folder: File): String {
    val scale = (MAX_PHOTO_SIZE.toFloat() / maxOf(photo.width, photo.height)).coerceAtMost(1f)
    val changes = Matrix().apply {
        postScale(scale, scale)
        postRotate(rotation.toFloat())
    }
    val uprightPhoto = Bitmap.createBitmap(photo, 0, 0, photo.width, photo.height, changes, true)

    folder.mkdirs()
    // The time makes every file name different.
    val file = File(folder, "${System.currentTimeMillis()}.jpg")
    file.outputStream().use { output ->
        val isSaved = uprightPhoto.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        if (!isSaved) throw IOException("The photo could not be saved")
    }
    return file.path
}

/** Opens a small version of a saved photo, or returns null if the file is missing. */
fun loadSmallPhoto(path: String): Bitmap? {
    // 4 means a quarter of the width and height, which uses much less memory.
    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
    return BitmapFactory.decodeFile(path, options)
}

/** Deletes old photos that are not in usedPaths, and returns how many were deleted. */
fun deleteUnusedPhotos(folder: File, usedPaths: List<String>, olderThan: Long): Int {
    val usedNames = usedPaths.map { File(it).name }
    // The folder does not exist until the first photo is taken, and then there is nothing to do.
    val files = folder.listFiles() ?: return 0
    return files.count { file ->
        file.name !in usedNames && file.lastModified() < olderThan && file.delete()
    }
}
