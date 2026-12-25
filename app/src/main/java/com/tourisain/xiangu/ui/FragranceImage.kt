package com.tourisain.xiangu.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun rememberStoredImage(path: String?, maxDimension: Int): ImageBitmap? {
    return produceState<ImageBitmap?>(initialValue = null, path, maxDimension) {
        value = if (path.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                decodeSampled(path, maxDimension)?.asImageBitmap()
            }
        }
    }.value
}

private fun decodeSampled(path: String, maxDimension: Int): Bitmap? {
    if (!File(path).exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val target = maxDimension.coerceAtLeast(1)
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) {
        sample *= 2
    }

    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val decoded = BitmapFactory.decodeFile(path, options) ?: return null
    val longest = max(decoded.width, decoded.height)
    if (longest <= target) return decoded

    val scale = target.toFloat() / longest
    val width = (decoded.width * scale).roundToInt().coerceAtLeast(1)
    val height = (decoded.height * scale).roundToInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(decoded, width, height, true)
    if (scaled !== decoded) decoded.recycle()
    return scaled
}
