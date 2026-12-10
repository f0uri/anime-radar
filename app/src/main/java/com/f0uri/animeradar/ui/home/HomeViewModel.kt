package com.f0uri.animeradar.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.NotificationEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: AnimeRepository) : ViewModel() {

    private val _greeting = MutableStateFlow(getGreetingByTime())
    val greeting: StateFlow<String> = _greeting

    private val _followedCount = MutableStateFlow(0)
    val followedCount: StateFlow<Int> = _followedCount

    private val _todaysEpisodes = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val todaysEpisodes: StateFlow<List<AnimeEntity>> = _todaysEpisodes

    private val _upcomingEpisodes = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val upcomingEpisodes: StateFlow<List<AnimeEntity>> = _upcomingEpisodes

    private val _latestNotifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    val latestNotifications: StateFlow<List<NotificationEntity>> = _latestNotifications

    private val _favorites = MutableStateFlow<List<AnimeEntity>>(emptyList())
    val favorites: StateFlow<List<AnimeEntity>> = _favorites

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _greeting.value = getGreetingByTime()
        }

        viewModelScope.launch {
            repository.getFollowedAnimeCount().collect { count ->
                _followedCount.value = count
            }
        }

        viewModelScope.launch {
            val timezone = "Asia/Tokyo" // Default timezone, could be from settings
            repository.getTodaysEpisodes(timezone).collect { episodes ->
                _todaysEpisodes.value = episodes
            }
        }

        viewModelScope.launch {
            repository.getUpcomingEpisodes(10).collect { episodes ->
                _upcomingEpisodes.value = episodes
            }
        }

        viewModelScope.launch {
            repository.getLatestNotifications(5).collect { notifications ->
                _latestNotifications.value = notifications
            }
        }

        viewModelScope.launch {
            repository.getFavorites().collect { favorites ->
                _favorites.value = favorites
            }
        }
    }

    private fun getGreetingByTime(): String {
        val hour = java.time.LocalTime.now().hour
        return when (hour) {
            in 0..11 -> "صباح الخير"
            in 12..17 -> "نهارك سعيد"
            else -> "مساء الخير"
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.initializeIfEmpty()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
