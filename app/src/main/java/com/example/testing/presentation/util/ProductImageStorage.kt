package com.example.testing.presentation.util

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun copyProductImageToAppStorage(
    context: Context,
    sourceUri: Uri
): String? = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val extension = when (resolver.getType(sourceUri)) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> "jpg"
    }
    val directory = File(context.filesDir, "product_images").apply { mkdirs() }
    val target = File(directory, "product_${System.currentTimeMillis()}.$extension")

    runCatching {
        resolver.openInputStream(sourceUri)?.use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext null
        target.toUri().toString()
    }.getOrNull()
}
