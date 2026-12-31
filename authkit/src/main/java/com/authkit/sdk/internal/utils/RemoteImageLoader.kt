package com.authkit.sdk.internal.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

internal object RemoteImageLoader {
    private val cache = LruCache<String, ImageBitmap>(24)

    fun resolveUrl(baseUrl: String, rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("/")) {
            val cleanBase = baseUrl.trim().trimEnd('/')
            return if (cleanBase.isNotEmpty()) "$cleanBase$trimmed" else trimmed
        }
        return trimmed
    }

    suspend fun load(url: String, maxDimension: Int = 1280): ImageBitmap? {
        if (url.isBlank()) return null
        cache.get(url)?.let { return it }

        return withContext(Dispatchers.IO) {
            runCatching {
                val bytes: ByteArray? = when {
                    url.startsWith("data:image/") && url.contains(";base64,") -> {
                        val b64 = url.substringAfter(";base64,")
                        Base64.decode(b64, Base64.DEFAULT)
                    }
                    url.startsWith("http://") || url.startsWith("https://") -> {
                        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 8_000
                            readTimeout = 10_000
                            instanceFollowRedirects = true
                        }
                        try {
                            if (conn.responseCode in 200..299) {
                                conn.inputStream.use { it.readBytes() }
                            } else {
                                null
                            }
                        } finally {
                            conn.disconnect()
                        }
                    }
                    else -> null
                }

                if (bytes == null || bytes.isEmpty()) return@withContext null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bmp: Bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                    ?: return@withContext null
                val imageBitmap = bmp.asImageBitmap()
                cache.put(url, imageBitmap)
                imageBitmap
            }.getOrNull()
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            var halfW = width / 2
            var halfH = height / 2
            while ((halfW / inSampleSize) >= maxDim && (halfH / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}

@Composable
internal fun rememberRemoteImage(rawUrl: String, baseUrl: String): ImageBitmap? {
    val resolved = remember(rawUrl, baseUrl) { RemoteImageLoader.resolveUrl(baseUrl, rawUrl) }
    var bitmap by remember(resolved) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(resolved) {
        bitmap = if (resolved.isNotBlank()) RemoteImageLoader.load(resolved) else null
    }
    return bitmap
}
