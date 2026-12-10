package com.f0uri.animeradar.data.translate

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * One-tap English -> Arabic synopsis translation, fully on-device (ML Kit).
 * The Arabic model downloads once on first use (no API key, no paid service)
 * and the translated text is cached per anime id in SharedPreferences.
 */
class SynopsisTranslator(context: Context) {

    private val prefs = context.getSharedPreferences("translations", Context.MODE_PRIVATE)

    private val translator = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.ARABIC)
            .build()
    )

    fun cachedTranslation(animeId: Int): String? =
        prefs.getString("tr_$animeId", null)

    /**
     * Translates [text] and caches it. [onDownloadingModel] is invoked while
     * the model itself is being downloaded (first use only).
     */
    suspend fun translate(
        animeId: Int,
        text: String,
        onDownloadingModel: () -> Unit
    ): Result<String> {
        cachedTranslation(animeId)?.let { return Result.success(it) }
        return try {
            onDownloadingModel()
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).awaitTask()
            val translated = translator.translate(text).awaitTask()
            prefs.edit().putString("tr_$animeId", translated).apply()
            Result.success(translated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        try {
            translator.close()
        } catch (e: Exception) {
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { result -> cont.resume(result) }
            addOnFailureListener { e -> cont.resumeWithException(e) }
            addOnCanceledListener { cont.cancel() }
        }
}
