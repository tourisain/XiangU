package com.tourisain.xiangu.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

data class OptimizedImage(
    val path: String,
    val tone: Int
)

/**
 * Copies a picked photo into private storage, downsizes it for a phone screen,
 * applies EXIF orientation, compresses it, and derives one soft background tone.
 */
object FragranceImageStore {
    private const val MAX_DIMENSION = 1600
    private const val JPEG_QUALITY = 86
    private const val LIME_WHITE = 0xFFF1F0E9.toInt()

    fun optimize(context: Context, uri: Uri): OptimizedImage? {
        val decoded = runCatching { decode(context, uri) }.getOrNull() ?: return null
        return persist(context, decoded)
    }

    /**
     * Downloads the first working remote image and runs the same optimization
     * pipeline. The thumbnail URL is a fallback for hotlink-protected hosts.
     */
    fun optimizeRemote(context: Context, urls: List<String>): OptimizedImage? {
        val candidates = urls.filter { it.startsWith("https://") }.distinct()
        if (candidates.isEmpty()) return null
        val directory = File(context.cacheDir, "xiangu-remote").apply { mkdirs() }
        for (url in candidates) {
            val raw = File(directory, "remote-${System.currentTimeMillis()}.img")
            if (!download(url, raw)) {
                raw.delete()
                continue
            }
            val decoded = runCatching { decodeFile(raw) }.getOrNull()
            raw.delete()
            if (decoded != null) {
                return persist(context, decoded)
            }
        }
        return null
    }

    /** Installs a bundled default photo into private storage. */
    fun installAsset(context: Context, assetPath: String, id: Long): String {
        if (assetPath.isBlank()) return ""
        val directory = File(context.filesDir, "fragrance-images").apply { mkdirs() }
        val target = File(directory, "default_${id}.jpg")
        if (target.exists() && target.length() > 0L) return target.absolutePath
        val copied = runCatching {
            context.assets.open(assetPath).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }.isSuccess
        return if (copied && target.length() > 0L) target.absolutePath else ""
    }

    fun toneOfFile(path: String): Int {
        if (path.isBlank() || !File(path).exists()) return 0
        val options = BitmapFactory.Options().apply {
            inSampleSize = 8
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = BitmapFactory.decodeFile(path, options) ?: return 0
        val tone = extractTone(bitmap)
        bitmap.recycle()
        return tone
    }

    private fun persist(context: Context, source: Bitmap): OptimizedImage? {
        val bitmap = flattenIfNeeded(source)

        val directory = File(context.cacheDir, "xiangu-pending").apply { mkdirs() }
        val file = File(directory, "pending-${System.currentTimeMillis()}.jpg")
        val written = runCatching {
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            }
        }.getOrDefault(false)

        val tone = extractTone(bitmap)
        bitmap.recycle()

        if (!written || !file.exists() || file.length() == 0L) {
            file.delete()
            return null
        }
        return OptimizedImage(file.absolutePath, tone)
    }

    fun commit(context: Context, tempPath: String, id: Long): String {
        val temp = File(tempPath)
        if (!temp.exists()) return ""
        val directory = File(context.filesDir, "fragrance-images").apply { mkdirs() }
        val target = File(directory, "xiangu_${id}_${System.currentTimeMillis()}.jpg")
        if (temp.renameTo(target)) return target.absolutePath
        return runCatching {
            temp.copyTo(target, overwrite = true)
            temp.delete()
            target.absolutePath
        }.getOrDefault("")
    }

    fun delete(path: String) {
        if (path.isBlank()) return
        runCatching { File(path).delete() }
    }

    private fun decodeFile(file: File): Bitmap? {
        val orientation = runCatching {
            ExifInterface(file).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_DIMENSION * 2) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, options) ?: return null
        return applyExifOrientation(scaleDown(decoded, MAX_DIMENSION), orientation)
    }

    private fun download(url: String, target: File): Boolean {
        val connection = runCatching { URL(url).openConnection() as HttpURLConnection }
            .getOrNull() ?: return false
        connection.connectTimeout = 15_000
        connection.readTimeout = 22_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        )
        connection.setRequestProperty("Accept", "image/*,*/*;q=0.8")
        connection.setRequestProperty("Referer", "https://www.bing.com/")
        return try {
            if (connection.responseCode !in 200..299) return false
            if (connection.contentLengthLong > 12L * 1024 * 1024) return false
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > 12L * 1024 * 1024) return false
                        output.write(buffer, 0, read)
                    }
                }
            }
            target.length() > 0L
        } catch (_: Exception) {
            false
        } finally {
            connection.disconnect()
            if (target.length() == 0L) target.delete()
        }
    }

    private fun decode(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= 28) {
            ModernImageDecoder.decode(context, uri)
        } else {
            decodeLegacy(context, uri)
        }
    }

    @RequiresApi(28)
    private object ModernImageDecoder {
        fun decode(context: Context, uri: Uri): Bitmap? {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
                val width = info.size.width
                val height = info.size.height
                val longest = max(width, height)
                if (longest > MAX_DIMENSION) {
                    val scale = MAX_DIMENSION.toFloat() / longest
                    decoder.setTargetSize(
                        (width * scale).roundToInt().coerceAtLeast(1),
                        (height * scale).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        }
    }

    private fun decodeLegacy(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_DIMENSION * 2) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val scaled = scaleDown(decoded, MAX_DIMENSION)
        return applyExifOrientation(scaled, orientation)
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / longest
        val width = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bitmap, width, height, true)
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    /** JPEG has no alpha; flatten transparent photos onto the app's lime white. */
    private fun flattenIfNeeded(bitmap: Bitmap): Bitmap {
        if (!bitmap.hasAlpha()) return bitmap
        val flattened = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(flattened)
        canvas.drawColor(LIME_WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG))
        bitmap.recycle()
        return flattened
    }

    /**
     * A small, contrast-aware color sample. Neutrals are ignored so a white
     * studio backdrop does not become the tint; the chosen swatch is softened
     * toward lime white so typography stays readable.
     */
    private fun extractTone(source: Bitmap): Int {
        val width = 80
        val height = 80
        val sample = Bitmap.createScaledBitmap(source, width, height, true)
        val pixels = IntArray(width * height)
        sample.getPixels(pixels, 0, width, 0, 0, width, height)
        if (sample !== source) sample.recycle()

        val bins = HashMap<Int, LongArray>(256)
        var fallbackR = 0L
        var fallbackG = 0L
        var fallbackB = 0L
        var fallbackCount = 0L
        val hsv = FloatArray(3)

        pixels.forEach { pixel ->
            val alpha = Color.alpha(pixel)
            if (alpha < 200) return@forEach
            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            val luminance = 0.299f * r + 0.587f * g + 0.114f * b
            if (luminance < 12f || luminance > 246f) return@forEach

            Color.colorToHSV(pixel, hsv)
            if (hsv[1] < 0.10f) {
                fallbackR += r
                fallbackG += g
                fallbackB += b
                fallbackCount++
                return@forEach
            }

            val key = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
            val bin = bins.getOrPut(key) { LongArray(4) }
            bin[0]++
            bin[1] += r
            bin[2] += g
            bin[3] += b
        }

        val best = bins.values.maxByOrNull { it[0] }
        val (r, g, b) = if (best != null && best[0] >= 12) {
            Triple(
                (best[1] / best[0]).toInt(),
                (best[2] / best[0]).toInt(),
                (best[3] / best[0]).toInt()
            )
        } else if (fallbackCount > 0) {
            Triple(
                (fallbackR / fallbackCount).toInt(),
                (fallbackG / fallbackCount).toInt(),
                (fallbackB / fallbackCount).toInt()
            )
        } else {
            return 0
        }

        Color.colorToHSV(Color.rgb(r, g, b), hsv)
        hsv[1] = hsv[1].coerceIn(0.12f, 0.34f)
        hsv[2] = hsv[2].coerceIn(0.76f, 0.94f)
        val adjusted = Color.HSVToColor(hsv)
        return blend(adjusted, LIME_WHITE, 0.50f)
    }

    private fun blend(color: Int, base: Int, baseWeight: Float): Int {
        val weight = baseWeight.coerceIn(0f, 1f)
        val keep = 1f - weight
        return Color.rgb(
            (Color.red(color) * keep + Color.red(base) * weight).roundToInt(),
            (Color.green(color) * keep + Color.green(base) * weight).roundToInt(),
            (Color.blue(color) * keep + Color.blue(base) * weight).roundToInt()
        )
    }
}
