package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.DrawableRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

enum class OpenLinkResult {
    OPENED,
    UNCONFIGURED,
    NO_HANDLER,
}

object PromptActionsHelper {

    fun openConfiguredUrl(context: Context, url: String): OpenLinkResult {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || (!trimmed.startsWith("https://") && !trimmed.startsWith("http://"))) {
            return OpenLinkResult.UNCONFIGURED
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            OpenLinkResult.OPENED
        }.getOrElse {
            OpenLinkResult.NO_HANDLER
        }
    }

    /**
     * Launches the target AI app if installed; otherwise falls back to its official HTTPS web destination.
     */
    fun openAiAssistant(
        context: Context,
        packageName: String,
        webFallbackUrl: String,
    ): Boolean {
        val appIntent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (appIntent != null) {
            val launched = runCatching { context.startActivity(appIntent) }.isSuccess
            if (launched) return true
        }
        return openConfiguredUrl(context, webFallbackUrl) == OpenLinkResult.OPENED
    }

    /**
     * Saves the original bundled prompt image to the device Gallery under Pictures/JahidAIStudio.
     * Uses scoped MediaStore on Android 10+ (zero runtime storage permissions required).
     */
    suspend fun saveDrawableToGallery(
        context: Context,
        @DrawableRes drawableRes: Int,
        fileBaseName: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val options = BitmapFactory.Options().apply { inScaled = false }
            val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes, options)
                ?: throw IOException("Unable to decode prompt image resource")
            saveBitmapToGallery(context, bitmap, fileBaseName)
        }
    }

    /**
     * Downloads a validated HTTPS/HTTP prompt image and saves it to Pictures/JahidAIStudio.
     */
    suspend fun saveUrlToGallery(
        context: Context,
        imageUrl: String,
        fileBaseName: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = imageUrl.trim()
            if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
                throw IOException("Unsupported image URL scheme")
            }
            val connection = java.net.URL(trimmed).openConnection().apply {
                connectTimeout = 10_000
                readTimeout = 15_000
            }
            val bitmap = connection.getInputStream().use { input ->
                BitmapFactory.decodeStream(input)
            } ?: throw IOException("Unable to decode remote prompt image")

            saveBitmapToGallery(context, bitmap, fileBaseName)
        }
    }

    private fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        fileBaseName: String,
    ): Uri {
        val safeName = fileBaseName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "jahid_prompt" }
        val filename = "${safeName}_${System.currentTimeMillis()}.jpg"

        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/JahidAIStudio",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val imageUri = resolver.insert(collection, contentValues)
            ?: throw IOException("MediaStore rejected gallery entry")

        try {
            resolver.openOutputStream(imageUri)?.use { stream ->
                val written = bitmap.compress(Bitmap.CompressFormat.JPEG, 96, stream)
                if (!written) throw IOException("Failed to encode JPEG image")
            } ?: throw IOException("Unable to open gallery output stream")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val finalizeValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(imageUri, finalizeValues, null, null)
            }
        } catch (e: Exception) {
            resolver.delete(imageUri, null, null)
            throw e
        } finally {
            bitmap.recycle()
        }

        return imageUri
    }
}
