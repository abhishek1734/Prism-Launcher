package com.prism.launcher.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

enum class IconThemeMode {
    ORIGINAL,
    DARK,
    TINTED
}

/**
 * Pre-rasterizes icons into themed ImageBitmaps with an LRU cache
 * so icons are never re-masked or re-tinted per frame.
 */
object IconThemer {
    private const val MAX_CACHE_ENTRIES = 160
    private val cache = LruCache<String, ImageBitmap>(MAX_CACHE_ENTRIES)

    fun getThemedBitmap(
        key: String,
        source: Bitmap,
        mode: IconThemeMode,
        tintColor: Int = 0xFF64D2FF.toInt()
    ): ImageBitmap {
        val cacheKey = "${key}_${mode.name}_${tintColor}"
        cache.get(cacheKey)?.let { return it }

        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (mode) {
            IconThemeMode.ORIGINAL -> {
                canvas.drawBitmap(source, 0f, 0f, paint)
            }
            IconThemeMode.DARK -> {
                canvas.drawColor(0xFF141820.toInt())
                val matrix = ColorMatrix().apply {
                    setSaturation(0.75f)
                }
                paint.colorFilter = ColorMatrixColorFilter(matrix)
                canvas.drawBitmap(source, 0f, 0f, paint)
            }
            IconThemeMode.TINTED -> {
                canvas.drawColor(0xFF0D1117.toInt())
                val mono = ColorMatrix().apply { setSaturation(0f) }
                paint.colorFilter = ColorMatrixColorFilter(mono)
                canvas.drawBitmap(source, 0f, 0f, paint)

                val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.MULTIPLY)
                }
                canvas.drawBitmap(out, 0f, 0f, tintPaint)
            }
        }

        return out.asImageBitmap().also { cache.put(cacheKey, it) }
    }

    fun clear() {
        cache.evictAll()
    }
}
