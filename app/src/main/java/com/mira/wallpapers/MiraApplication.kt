package com.mira.wallpapers

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class MiraApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request: Request = chain.request().newBuilder()
                    .header("User-Agent", "MIRA-Wallpapers/1.2 (Android; wallpaper discovery app)")
                    .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                    .build()
                chain.proceed(request)
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(client)
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("mira_wallpaper_image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .crossfade(180)
            .respectCacheHeaders(false)
            .build()
    }
}
