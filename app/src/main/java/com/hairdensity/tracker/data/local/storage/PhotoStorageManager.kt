package com.hairdensity.tracker.data.local.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoStorageManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val photosDir: File
        get() = File(context.filesDir, "photos").also { it.mkdirs() }

    fun savePhoto(bitmap: Bitmap, quality: Int = 90): String {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val fileName = "hair_density_$timestamp.jpg"
        val file = File(photosDir, fileName)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }

        return file.absolutePath
    }

    fun loadPhoto(path: String): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        return BitmapFactory.decodeFile(path)
    }

    fun deletePhoto(path: String): Boolean {
        val file = File(path)
        return file.exists() && file.delete()
    }

    fun getPhotoFile(path: String): File = File(path)
}
