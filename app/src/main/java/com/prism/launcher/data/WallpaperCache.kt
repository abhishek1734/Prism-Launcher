package com.prism.launcher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pre-computes a blurred + saturated wallpaper bitmap once off the main thread
 * so resting Liquid Glass surfaces never need to run live blur per frame.
 */
object WallpaperCache {

    @Volatile
    private var cachedBitmap: ImageBitmap? = null

    suspend fun getBlurredWallpaper(
        context: Context,
        saturation: Float = 1.65f,
        downsampleFactor: Int = 8
    ): ImageBitmap = withContext(Dispatchers.IO) {
        cachedBitmap?.let { return@withContext it }

        val raw = try {
            val wm = WallpaperManager.getInstance(context)
            val drawable = wm.peekDrawable() ?: wm.drawable
            if (drawable != null) {
                val w = (drawable.intrinsicWidth.coerceAtLeast(360) / downsampleFactor).coerceIn(90, 240)
                val h = (drawable.intrinsicHeight.coerceAtLeast(720) / downsampleFactor).coerceIn(180, 480)
                Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bmp ->
                    val canvas = Canvas(bmp)
                    drawable.setBounds(0, 0, w, h)
                    drawable.draw(canvas)
                }
            } else {
                createFallbackWallpaper()
            }
        } catch (_: Exception) {
            // Android 13+ may throw SecurityException without READ_MEDIA_IMAGES
            createFallbackWallpaper()
        }

        val saturated = applySaturation(raw, saturation)
        val blurred = fastBoxBlur(saturated, radius = 6)
        blurred.asImageBitmap().also { cachedBitmap = it }
    }

    fun invalidate() {
        cachedBitmap = null
    }

    private fun createFallbackWallpaper(): Bitmap {
        val w = 144
        val h = 312
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF0F2027.toInt(), 0xFF203A43.toInt(), 0xFF2C5364.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        return bmp
    }

    private fun applySaturation(source: Bitmap, saturation: Float): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(saturation) })
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    /**
     * Lightweight 2-pass box blur on a downsampled bitmap.
     * Very fast (~1-2 ms) and produces a smooth frosted result when upscaled.
     */
    private fun fastBoxBlur(source: Bitmap, radius: Int): Bitmap {
        val w = source.width
        val h = source.height
        val pix = IntArray(w * h)
        source.getPixels(pix, 0, w, 0, 0, w, h)
        val temp = IntArray(w * h)

        repeat(2) {
            // Horizontal pass
            for (y in 0 until h) {
                var rSum = 0; var gSum = 0; var bSum = 0
                val row = y * w
                for (i in -radius..radius) {
                    val c = pix[row + i.coerceIn(0, w - 1)]
                    rSum += (c shr 16) and 0xFF
                    gSum += (c shr 8) and 0xFF
                    bSum += c and 0xFF
                }
                val div = radius * 2 + 1
                for (x in 0 until w) {
                    temp[row + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val outIdx = row + (x - radius).coerceIn(0, w - 1)
                    val inIdx = row + (x + radius + 1).coerceIn(0, w - 1)
                    val cOut = pix[outIdx]
                    val cIn = pix[inIdx]
                    rSum += ((cIn shr 16) and 0xFF) - ((cOut shr 16) and 0xFF)
                    gSum += ((cIn shr 8) and 0xFF) - ((cOut shr 8) and 0xFF)
                    bSum += (cIn and 0xFF) - (cOut and 0xFF)
                }
            }
            // Vertical pass
            for (x in 0 until w) {
                var rSum = 0; var gSum = 0; var bSum = 0
                for (i in -radius..radius) {
                    val c = temp[i.coerceIn(0, h - 1) * w + x]
                    rSum += (c shr 16) and 0xFF
                    gSum += (c shr 8) and 0xFF
                    bSum += c and 0xFF
                }
                val div = radius * 2 + 1
                for (y in 0 until h) {
                    pix[y * w + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val outIdx = (y - radius).coerceIn(0, h - 1) * w + x
                    val inIdx = (y + radius + 1).coerceIn(0, h - 1) * w + x
                    val cOut = temp[outIdx]
                    val cIn = temp[inIdx]
                    rSum += ((cIn shr 16) and 0xFF) - ((cOut shr 16) and 0xFF)
                    gSum += ((cIn shr 8) and 0xFF) - ((cOut shr 8) and 0xFF)
                    bSum += (cIn and 0xFF) - (cOut and 0xFF)
                }
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pix, 0, w, 0, 0, w, h)
        }
    }
}
