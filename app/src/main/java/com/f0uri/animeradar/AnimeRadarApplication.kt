package com.f0uri.animeradar

import android.app.Application
import android.content.Context
import com.f0uri.animeradar.util.LocaleHelper
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.ImageLoader
import okhttp3.OkHttpClient

class AnimeRadarApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()

        // Preload the tap click sound so the first tap already plays it
        com.f0uri.animeradar.util.ClickSound.init(this)

        // Initialize Coil with OkHttp (no logging interceptor: it logged full
        // response bodies even in release builds, and logging-interceptor is
        // debugImplementation-only so it must not be referenced here)
        val okHttpClient = OkHttpClient.Builder().build()

        SingletonImageLoader.setSafe {
            ImageLoader.Builder(it)
                .components {
                    add(OkHttpNetworkFetcherFactory(okHttpClient))
                }
                .build()
        }
    }
}
