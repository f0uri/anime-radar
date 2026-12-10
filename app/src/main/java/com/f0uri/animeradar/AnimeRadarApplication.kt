package com.f0uri.animeradar

import android.app.Application
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.ImageLoader
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

class AnimeRadarApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Preload the tap sound so the first tap already plays it
        com.f0uri.animeradar.util.TapSound.preload(this)

        // Initialize Coil with OkHttp
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()

        SingletonImageLoader.setSafe {
            ImageLoader.Builder(it)
                .components {
                    add(OkHttpNetworkFetcherFactory(okHttpClient))
                }
                .build()
        }
    }
}
