package com.example.myapplication.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object CameraHelper {
    private const val AUTHORITY = "com.example.myapplication.fileprovider"

    fun createImageFile(context: Context): File? {
        return try {
            val storageDir = context.getExternalFilesDir("images")
            File.createTempFile("IMG_", ".jpg", storageDir)
        } catch (e: IOException) {
            null
        }
    }

    fun getImageUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, AUTHORITY, file)
    }

    fun saveBitmapToFile(context: Context, bitmap: Bitmap, fileName: String): String? {
        return try {
            val storageDir = context.getExternalFilesDir("images")
            val file = File(storageDir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun loadBitmapFromPath(path: String?): Bitmap? {
        if (path == null) return null
        return try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            null
        }
    }
}
