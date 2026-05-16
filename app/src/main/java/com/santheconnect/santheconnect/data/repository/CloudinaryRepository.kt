package com.santheconnect.santheconnect.data.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream

object CloudinaryConfig {
    // ⚠️ Replace with your actual values from Cloudinary Dashboard
    const val CLOUD_NAME = "dpywvvgy8"
    const val UPLOAD_PRESET = "santhe_upload"
    const val UPLOAD_URL =
        "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
}

class CloudinaryRepository {

    private val client = OkHttpClient()

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Read image bytes from Uri
            val inputStream: InputStream? =
                context.contentResolver.openInputStream(imageUri)
            val imageBytes = inputStream?.readBytes()
                ?: return@withContext Result.failure(
                    Exception("Cannot read image")
                )
            inputStream.close()

            // Get mime type
            val mimeType = context.contentResolver
                .getType(imageUri) ?: "image/jpeg"

            // Build multipart request
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    "upload.jpg",
                    imageBytes.toRequestBody(mimeType.toMediaTypeOrNull())
                )
                .addFormDataPart(
                    "upload_preset",
                    CloudinaryConfig.UPLOAD_PRESET
                )
                .build()

            val request = Request.Builder()
                .url(CloudinaryConfig.UPLOAD_URL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                val secureUrl = json.getString("secure_url")
                Result.success(secureUrl)
            } else {
                Result.failure(Exception("Upload failed: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}