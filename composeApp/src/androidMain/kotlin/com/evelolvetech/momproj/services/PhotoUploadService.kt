package com.evelolvetech.momproj.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

class PhotoUploadService(private val context: Context) {

    suspend fun convertUriToBase64(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                if (bitmap != null) {
                    val outputStream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                    val imageBytes = outputStream.toByteArray()

                    val base64String = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

                    "data:image/jpeg;base64,$base64String"
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PhotoUploadService? = null

        fun getInstance(context: Context): PhotoUploadService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PhotoUploadService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
