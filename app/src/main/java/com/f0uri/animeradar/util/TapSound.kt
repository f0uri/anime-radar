package com.f0uri.animeradar.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.f0uri.animeradar.R

object TapSound {
    private var soundPool: SoundPool? = null
    private var soundId: Int = 0
    private var loaded: Boolean = false
    private var pendingPlay: Boolean = false

    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences("anime_radar_settings", Context.MODE_PRIVATE)
            .getBoolean("tap_sound_enabled", true)
    }

    fun preload(context: Context) {
        try {
            ensurePool(context.applicationContext)
        } catch (e: Exception) {
        }
    }

    private fun ensurePool(context: Context): SoundPool {
        val pool = soundPool ?: SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
            .also { soundPool = it }
        if (!loaded) {
            loaded = true
            pool.setOnLoadCompleteListener { _, _, _ ->
                if (pendingPlay) {
                    pendingPlay = false
                    pool.play(soundId, 0.7f, 0.7f, 1, 0, 1f)
                }
            }
            soundId = pool.load(context, R.raw.tap_click, 1)
        }
        return pool
    }

    fun play(context: Context) {
        if (!isEnabled(context)) return
        try {
            val pool = ensurePool(context.applicationContext)
            if (soundId == 0) {
                pendingPlay = true
                return
            }
            pool.play(soundId, 0.7f, 0.7f, 1, 0, 1f)
        } catch (e: Exception) {
        }
    }
}
