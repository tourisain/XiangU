package com.tourisain.xiangu.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

private const val UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private val imageCache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

@Composable
fun rememberRemoteImage(url: String?, maxDimension: Int = 480): ImageBitmap? {
    return produceState<ImageBitmap?>(initialValue = null, url, maxDimension) {
        value = if (url.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                loadRemoteBitmap(url, maxDimension)?.asImageBitmap()
            }
        }
    }.value
}

private fun loadRemoteBitmap(url: String, maxDimension: Int): Bitmap? {
    val key = "$url@$maxDimension"
    imageCache.get(key)?.let { return it }
    val bytes = download(url) ?: return null
    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val longest = max(decoded.width, decoded.height)
    val bitmap = if (longest > maxDimension) {
        val scale = maxDimension.toFloat() / longest
        val width = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val height = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(decoded, width, height, true).also {
            if (it !== decoded) decoded.recycle()
        }
    } else {
        decoded
    }
    imageCache.put(key, bitmap)
    return bitmap
}

private fun download(url: String): ByteArray? {
    val connection = runCatching { URL(url).openConnection() as HttpURLConnection }.getOrNull()
        ?: return null
    connection.connectTimeout = 12_000
    connection.readTimeout = 18_000
    connection.instanceFollowRedirects = true
    connection.setRequestProperty("User-Agent", UA)
    connection.setRequestProperty("Accept", "image/*,*/*;q=0.8")
    connection.setRequestProperty("Referer", "https://www.bing.com/")
    return try {
        if (connection.responseCode !in 200..299) return null
        if (connection.contentLengthLong > 8L * 1024 * 1024) return null
        val output = ByteArrayOutputStream()
        connection.inputStream.use { input ->
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > 8 * 1024 * 1024) return null
                output.write(buffer, 0, read)
            }
        }
        output.toByteArray()
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}
