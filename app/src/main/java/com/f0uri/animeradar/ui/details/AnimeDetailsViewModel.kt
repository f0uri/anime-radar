package com.f0uri.animeradar.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import com.f0uri.animeradar.data.db.WatchStatusEntity
import com.f0uri.animeradar.data.db.WatchStatus
import com.f0uri.animeradar.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AnimeDetailsViewModel(
    private val repository: AnimeRepository,
    private val animeId: Int
) : ViewModel() {

    private val _anime = MutableStateFlow<AnimeEntity?>(null)
    val anime: StateFlow<AnimeEntity?> = _anime

    private val _episodes = MutableStateFlow<List<EpisodeEntity>>(emptyList())
    val episodes: StateFlow<List<EpisodeEntity>> = _episodes

    private val _watchStatus = MutableStateFlow<WatchStatusEntity?>(null)
    val watchStatus: StateFlow<WatchStatusEntity?> = _watchStatus

    private val _isInWatchlist = MutableStateFlow(false)
    val isInWatchlist: StateFlow<Boolean> = _isInWatchlist

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadAnimeDetails()
    }

    private fun loadAnimeDetails() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load anime from database
                repository.getAnimeById(animeId).collect { animeEntity ->
                    _anime.value = animeEntity
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }

        viewModelScope.launch {
            repository.getEpisodesByAnimeId(animeId).collect { episodes ->
                _episodes.value = episodes.sortedBy { it.episodeNumber }
            }
        }

        viewModelScope.launch {
            repository.getWatchStatus(animeId).collect { status ->
                _watchStatus.value = status
                _isInWatchlist.value = status != null
                _isFavorite.value = status?.isFavorite ?: false
            }
        }
    }

    fun toggleWatchlist() {
        viewModelScope.launch {
            val currentStatus = _watchStatus.value
            if (currentStatus == null) {
                // Add to watchlist with default status
                val newStatus = WatchStatusEntity(
                    animeId = animeId,
                    status = WatchStatus.PLAN_TO_WATCH,
                    currentEpisode = 0,
                    currentSeason = 1,
                    isFavorite = false,
                    addedAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateWatchStatus(newStatus)
            } else {
                // Remove from watchlist
                repository.removeFromWatchlist(animeId)
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentStatus = _watchStatus.value
            if (currentStatus != null) {
                val updatedStatus = currentStatus.copy(
                    isFavorite = !currentStatus.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateWatchStatus(updatedStatus)
            } else {
                // Add as favorite if not in watchlist
                val newStatus = WatchStatusEntity(
                    animeId = animeId,
                    status = WatchStatus.PLAN_TO_WATCH,
                    currentEpisode = 0,
                    currentSeason = 1,
                    isFavorite = true,
                    addedAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateWatchStatus(newStatus)
            }
        }
    }

    fun updateWatchStatus(status: WatchStatus) {
        viewModelScope.launch {
            val currentStatus = _watchStatus.value
            val updatedStatus = if (currentStatus != null) {
                currentStatus.copy(
                    status = status,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                WatchStatusEntity(
                    animeId = animeId,
                    status = status,
                    currentEpisode = 0,
                    currentSeason = 1,
                    isFavorite = false,
                    addedAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            }
            repository.updateWatchStatus(updatedStatus)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.syncAnimeDetails(animeId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
