package com.f0uri.animeradar.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Advanced filter state (Home). season: WINTER/SPRING/SUMMER/FALL or null. */
data class AnimeFilter(
    val genres: Set<String> = emptySet(),
    val season: String? = null,
    val seasonYear: Int? = null,
    val studio: String = ""
)

class HomeViewModel(private val repository: AnimeRepository) : ViewModel() {

    private val _trending = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val trending: StateFlow<List<AnimeEntity>> = _trending

    private val _upcoming = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val upcoming: StateFlow<List<AnimeEntity>> = _upcoming

    private val _topScored = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val topScored: StateFlow<List<AnimeEntity>> = _topScored

    private val _oldAnime = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val oldAnime: StateFlow<List<AnimeEntity>> = _oldAnime

    private val _searchResults = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val searchResults: StateFlow<List<AnimeEntity>> = _searchResults

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _followedIds = MutableStateFlow<Set<Int>>(emptySet())
    val followedIds: StateFlow<Set<Int>> = _followedIds

    private val _filter = MutableStateFlow<AnimeFilter?>(null)
    val filter: StateFlow<AnimeFilter?> = _filter

    private val _filterResults = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val filterResults: StateFlow<List<AnimeEntity>> = _filterResults

    private val _isFiltering = MutableStateFlow(false)
    val isFiltering: StateFlow<Boolean> = _isFiltering

    private var searchJob: Job? = null

    init {
        loadHome()
        viewModelScope.launch {
            repository.getAllWatchStatuses().collect { statuses ->
                _followedIds.value = statuses.map { it.animeId }.toSet()
            }
        }
    }

    fun loadHome() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val trendingResult = repository.getHomeAiringTrending()
            val upcomingResult = repository.getHomeUpcoming()
            val topResult = repository.getHomeTopScored()
            val oldResult = repository.getHomeOldAnime()
            trendingResult.onSuccess { _trending.value = it }
            upcomingResult.onSuccess { _upcoming.value = it }
            topResult.onSuccess { _topScored.value = it }
            oldResult.onSuccess { _oldAnime.value = it }
            if (_trending.value.isEmpty() && _upcoming.value.isEmpty() && _topScored.value.isEmpty() && _oldAnime.value.isEmpty()) {
                val firstError = listOf(trendingResult, upcomingResult, topResult, oldResult)
                    .firstOrNull { it.isFailure }?.exceptionOrNull()
                _error.value = firstError?.message ?: "تعذر الاتصال بالخادم"
            }
            _isLoading.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        _isSearching.value = true
        searchJob = viewModelScope.launch {
            delay(450)
            val trimmed = query.trim()
            val result = repository.searchNetwork(trimmed)
            if (_searchQuery.value.trim() != trimmed) return@launch
            result.onSuccess { _searchResults.value = it }
                .onFailure { _error.value = it.message }
            _isSearching.value = false
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _isSearching.value = false
    }

    fun toggleFollow(anime: AnimeEntity) {
        viewModelScope.launch {
            repository.toggleFollow(anime)
        }
    }

    fun applyFilter(filter: AnimeFilter) {
        viewModelScope.launch {
            _isFiltering.value = true
            _error.value = null
            _filter.value = filter
            val result = repository.filterAnime(
                genres = filter.genres.toList(),
                season = filter.season,
                seasonYear = filter.seasonYear,
                studio = filter.studio.ifBlank { null }
            )
            result.onSuccess { _filterResults.value = it }
                .onFailure { _error.value = it.message }
            _isFiltering.value = false
        }
    }

    fun clearFilter() {
        _filter.value = null
        _filterResults.value = emptyList()
    }

    /** Picks a random popular anime and opens its details. */
    fun surpriseMe(onAnimeClick: (Int) -> Unit) {
        viewModelScope.launch {
            repository.getSurpriseAnime()
                .onSuccess { anime -> anime?.let { onAnimeClick(it.id) } }
                .onFailure { _error.value = it.message }
        }
    }

    fun refresh() = loadHome()
}
