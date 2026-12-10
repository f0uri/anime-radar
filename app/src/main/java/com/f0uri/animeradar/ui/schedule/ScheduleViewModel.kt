package com.f0uri.animeradar.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.data.db.EpisodeEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class ScheduleViewModel(private val repository: AnimeRepository) : ViewModel() {

    private val _selectedWeekOffset = MutableStateFlow(0)
    val selectedWeekOffset: StateFlow<Int> = _selectedWeekOffset

    private val _selectedDayIndex = MutableStateFlow(0) // 0 = Monday, 6 = Sunday
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex

    private val _episodesByDay = MutableStateFlow<Map<LocalDate, List<EpisodeEntity>>>(emptyMap())
    val episodesByDay: StateFlow<Map<LocalDate, List<EpisodeEntity>>> = _episodesByDay

    private val _currentWeekDates = MutableStateFlow<List<LocalDate>>(emptyList())
    val currentWeekDates: StateFlow<List<LocalDate>> = _currentWeekDates

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _timezone = MutableStateFlow("Asia/Tokyo")
    val timezone: StateFlow<String> = _timezone

    init {
        loadWeek()
    }

    private fun loadWeek() {
        viewModelScope.launch {
            val zone = ZoneId.of(_timezone.value)
            val today = LocalDate.now(zone)
            val monday = today.minusDays(today.dayOfWeek.value - 1L).plusWeeks(_selectedWeekOffset.value.toLong())
            
            val weekDates = (0 until 7).map { monday.plusDays(it.toLong()) }
            _currentWeekDates.value = weekDates

            // Set selected day to today if in current week, otherwise Monday
            if (_selectedWeekOffset.value == 0) {
                _selectedDayIndex.value = today.dayOfWeek.value - 1
            } else {
                _selectedDayIndex.value = 0
            }

            val startOfWeek = monday.atStartOfDay(zone).toInstant().toEpochMilli()
            val endOfWeek = monday.plusWeeks(1).atStartOfDay(zone).toInstant().toEpochMilli()

            repository.getWeekEpisodes(startOfWeek, endOfWeek).collect { episodes ->
                val episodesByDay = episodes.groupBy { episode ->
                    episode.airDate?.let { timestamp ->
                        java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.of(_timezone.value)).toLocalDate()
                    } ?: monday
                }
                _episodesByDay.value = episodesByDay
            }
        }
    }

    fun previousWeek() {
        _selectedWeekOffset.value -= 1
        loadWeek()
    }

    fun nextWeek() {
        _selectedWeekOffset.value += 1
        loadWeek()
    }

    fun goToToday() {
        _selectedWeekOffset.value = 0
        loadWeek()
    }

    fun setTimezone(timezone: String) {
        _timezone.value = timezone
        loadWeek()
    }

    fun selectDay(index: Int) {
        _selectedDayIndex.value = index
    }

    fun getWeekLabel(): String {
        val dates = _currentWeekDates.value
        if (dates.isEmpty()) return ""
        
        val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ar"))
        val start = dates.first().format(formatter)
        val end = dates.last().format(formatter)
        
        return when (_selectedWeekOffset.value) {
            0 -> "هذا الأسبوع: $start - $end"
            -1 -> "الأسبوع الماضي: $start - $end"
            1 -> "الأسبوع القادم: $start - $end"
            else -> if (_selectedWeekOffset.value > 0) {
                "بعد ${_selectedWeekOffset.value} أسابيع: $start - $end"
            } else {
                "قبل ${-_selectedWeekOffset.value} أسابيع: $start - $end"
            }
        }
    }

    fun getDayName(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE", Locale("ar"))
        return date.format(formatter)
    }

    fun getDayShortName(date: LocalDate): String {
        val dayOfWeek = date.dayOfWeek
        return when (dayOfWeek.value) {
            1 -> "الاثنين"
            2 -> "الثلاثاء"
            3 -> "الأربعاء"
            4 -> "الخميس"
            5 -> "الجمعة"
            6 -> "السبت"
            7 -> "الأحد"
            else -> ""
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Sync schedule from API would go here
                loadWeek()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
