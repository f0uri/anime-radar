package com.f0uri.animeradar.ui.details

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import com.f0uri.animeradar.data.translate.SynopsisTranslator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Translation UI state for the synopsis (ML Kit on-device). */
sealed class TranslationState {
    object Idle : TranslationState()
    object DownloadingModel : TranslationState()
    object Translating : TranslationState()
    object Done : TranslationState()
    data class Error(val message: String) : TranslationState()
}

class AnimeDetailsViewModel(
    private val repository: AnimeRepository,
    private val animeId: Int,
    context: Context
) : ViewModel() {

    private val _anime = MutableStateFlow<AnimeEntity?>(null)
    val anime: StateFlow<AnimeEntity?> = _anime

    private val _isFollowed = MutableStateFlow(false)
    val isFollowed: StateFlow<Boolean> = _isFollowed

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val translator = SynopsisTranslator(context.applicationContext)

    private val _translation = MutableStateFlow<String?>(null)
    val translation: StateFlow<String?> = _translation

    private val _translationState = MutableStateFlow<TranslationState>(TranslationState.Idle)
    val translationState: StateFlow<TranslationState> = _translationState

    private val _richDetails = MutableStateFlow<com.f0uri.animeradar.data.api.MediaRichDetails?>(null)
    val richDetails: StateFlow<com.f0uri.animeradar.data.api.MediaRichDetails?> = _richDetails

    init {
        viewModelScope.launch {
            repository.getAnimeById(animeId).collect { _anime.value = it }
        }
        viewModelScope.launch {
            repository.getWatchStatus(animeId).collect { _isFollowed.value = it != null }
        }
        _translation.value = translator.cachedTranslation(animeId)
        if (_translation.value != null) _translationState.value = TranslationState.Done
        refresh()
    }

    fun toggleFollow() {
        val anime = _anime.value ?: return
        viewModelScope.launch {
            repository.toggleFollow(anime)
        }
    }

    /** Translates the English synopsis to Arabic on-device (ML Kit). */
    fun translateSynopsis() {
        val synopsis = _anime.value?.description
            ?.replace(Regex("<[^>]*>"), "")?.trim().orEmpty()
        if (synopsis.isEmpty()) return
        if (_translationState.value is TranslationState.DownloadingModel ||
            _translationState.value is TranslationState.Translating
        ) return
        viewModelScope.launch {
            _translationState.value = TranslationState.Translating
            val result = translator.translate(animeId, synopsis) {
                _translationState.value = TranslationState.DownloadingModel
            }
            result.onSuccess {
                _translation.value = it
                _translationState.value = TranslationState.Done
            }.onFailure {
                _translationState.value = TranslationState.Error(
                    "تعذّرت الترجمة. تحقّق من الاتصال وحاول مجددًا."
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.fetchAnimeById(animeId)
            if (result.isFailure && _anime.value == null) {
                _error.value = result.exceptionOrNull()?.message
            }
            _isLoading.value = false
        }
        viewModelScope.launch {
            repository.getMediaDetails(animeId)
                .onSuccess { _richDetails.value = it }
        }
    }

    override fun onCleared() {
        translator.close()
        super.onCleared()
    }
}
