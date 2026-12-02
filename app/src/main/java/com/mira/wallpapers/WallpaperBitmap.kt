package com.mira.wallpapers

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.net.HttpURLConnection
import java.net.URL

/**
 * Decodes remote wallpapers near the device display size instead of allocating
 * a full-resolution bitmap that can exhaust the app heap.
 */
internal fun decodeWallpaperBitmap(
    url: String,
    maxWidth: Int = 2160,
    maxHeight: Int = 3840
): Bitmap? {
    fun connection(): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20000
            readTimeout = 40000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "MIRA-Wallpapers/1.2 (Android; wallpaper app)")
        }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    connection().let { conn ->
        try {
            conn.inputStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        } finally {
            conn.disconnect()
        }
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxWidth &&
        bounds.outHeight / (sample * 2) >= maxHeight) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val conn = connection()
    return try {
        conn.inputStream.use { BitmapFactory.decodeStream(it, null, options) }
    } finally {
        conn.disconnect()
    }
}
