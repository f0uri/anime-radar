package com.f0uri.animeradar.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.WatchStatusEntity
import com.f0uri.animeradar.data.db.WatchStatus
import com.f0uri.animeradar.data.repository.AnimeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: AnimeRepository) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<FilterOption>(FilterOption.ALL)
    val selectedFilter: StateFlow<FilterOption> = _selectedFilter

    private val _animeList = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val animeList: StateFlow<List<AnimeEntity>> = _animeList

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    enum class FilterOption(val label: String, val value: String?) {
        ALL("الكل", null),
        WATCHING("أشاهد الآن", "WATCHING"),
        COMPLETED("مكتمل", "COMPLETED"),
        ON_HOLD("متوقف مؤقتاً", "ON_HOLD"),
        PLAN_TO_WATCH("أخطط للمشاهدة", "PLAN_TO_WATCH")
    }

    init {
        loadLibrary()
    }

    private fun loadLibrary() {
        viewModelScope.launch {
            repository.getLibraryByStatus(_selectedFilter.value.value).collect { animeList ->
                // Filter by search query if any
                val query = _searchQuery.value.trim()
                _animeList.value = if (query.isEmpty()) {
                    animeList
                } else {
                    animeList.filter { anime ->
                        anime.titleRomaji.contains(query, ignoreCase = true) ||
                        anime.titleEnglish?.contains(query, ignoreCase = true) == true ||
                        anime.titleNative.contains(query, ignoreCase = true)
                    }
                }
            }
        }
    }

    fun setFilter(filter: FilterOption) {
        _selectedFilter.value = filter
        loadLibrary()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadLibrary()
    }

    fun updateWatchStatus(animeId: Int, status: WatchStatus, isFavorite: Boolean = false) {
        viewModelScope.launch {
            val existing = repository.getWatchStatus(animeId).first()
            val updatedStatus = WatchStatusEntity(
                animeId = animeId,
                status = status,
                currentEpisode = existing?.currentEpisode ?: 0,
                currentSeason = existing?.currentSeason ?: 1,
                isFavorite = isFavorite || (existing?.isFavorite ?: false),
                addedAt = existing?.addedAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.updateWatchStatus(updatedStatus)
        }
    }

    fun removeFromWatchlist(animeId: Int) {
        viewModelScope.launch {
            repository.removeFromWatchlist(animeId)
        }
    }

    fun toggleFavorite(animeId: Int) {
        viewModelScope.launch {
            val existing = repository.getWatchStatus(animeId).first()
            existing?.let { status ->
                val updated = status.copy(
                    isFavorite = !status.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateWatchStatus(updated)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.initializeIfEmpty()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
