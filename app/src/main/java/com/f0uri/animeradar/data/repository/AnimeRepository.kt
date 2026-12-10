package com.f0uri.animeradar.data.repository
import com.f0uri.animeradar.data.db.NotificationType

import com.f0uri.animeradar.data.api.AniListApiClient
import com.f0uri.animeradar.data.api.JikanApiClient
import com.f0uri.animeradar.data.db.AnimeDatabase
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import com.f0uri.animeradar.data.db.NotificationEntity
import com.f0uri.animeradar.data.db.WatchStatusEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class AnimeRepository(
    private val database: AnimeDatabase,
    private val anilistClient: AniListApiClient,
    private val jikanClient: JikanApiClient,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
) {
    
    // Anime DAO
    private val animeDao = database.animeDao()
    private val watchStatusDao = database.watchStatusDao()
    private val episodeDao = database.episodeDao()
    private val notificationDao = database.notificationDao()

    // Home Screen Data
    fun getFollowedAnimeCount(): Flow<Int> = animeDao.getFollowedCount()

    fun getTodaysEpisodes(timezone: String): Flow<List<AnimeEntity>> {
        val (startOfDay, endOfDay) = getDayBounds(timezone)
        return animeDao.getTodaysEpisodes(startOfDay, endOfDay)
    }

    fun getUpcomingEpisodes(limit: Int = 10): Flow<List<AnimeEntity>> = animeDao.getUpcoming(System.currentTimeMillis(), limit)

    fun getLatestNotifications(limit: Int = 10): Flow<List<NotificationEntity>> = notificationDao.getAll().map { it.take(limit) }

    fun getFavorites(): Flow<List<AnimeEntity>> = animeDao.getFavorites()

    // Library Screen Data
    fun getLibraryByStatus(status: String?): Flow<List<AnimeEntity>> {
        return if (status == null || status == "ALL") {
            animeDao.getAll()
        } else {
            animeDao.getByWatchStatus(status)
        }
    }

    fun getWatchStatus(animeId: Int): Flow<WatchStatusEntity?> = watchStatusDao.getByAnimeId(animeId)

    suspend fun updateWatchStatus(status: WatchStatusEntity) {
        watchStatusDao.insert(status)
    }

    suspend fun removeFromWatchlist(animeId: Int) {
        watchStatusDao.deleteByAnimeId(animeId)
    }

    fun getAllWatchStatuses(): Flow<List<WatchStatusEntity>> = watchStatusDao.getAll()

    // Schedule Screen Data
    fun getWeekEpisodes(startOfWeek: Long, endOfWeek: Long): Flow<List<EpisodeEntity>> = 
        episodeDao.getWeeksEpisodes(startOfWeek, endOfWeek)

    // Details Screen Data
    fun getAnimeById(animeId: Int): Flow<AnimeEntity?> = animeDao.getById(animeId)

    fun getEpisodesByAnimeId(animeId: Int): Flow<List<EpisodeEntity>> = episodeDao.getByAnimeId(animeId)

    fun getNextEpisode(animeId: Int, currentEpisode: Int): Flow<EpisodeEntity?> = 
        episodeDao.getNextEpisode(animeId, currentEpisode)

    fun getLatestAiredEpisode(animeId: Int): Flow<EpisodeEntity?> = episodeDao.getLatestAiredEpisode(animeId)

    // Notifications
    fun getAllNotifications(): Flow<List<NotificationEntity>> = notificationDao.getAll()

    suspend fun markNotificationAsRead(id: Int) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun deleteNotification(id: Int) {
        notificationDao.deleteById(id)
    }

    // Search
    fun searchAnime(query: String): Flow<List<AnimeEntity>> = animeDao.search(query)

    // Sync Operations
    suspend fun syncTrendingAnime() {
        anilistClient.getTrending(1, 50).collect { result ->
            result.onSuccess { animeList ->
                animeDao.insertAll(animeList)
            }.onFailure { error ->
                // Log error
            }
        }
    }

    suspend fun syncAnimeDetails(animeId: Int) {
        anilistClient.getAnimeById(animeId).collect { result ->
            result.onSuccess { anime ->
                anime?.let { animeDao.insert(it) }
            }.onFailure { error ->
                // Log error
            }
        }
        // Also get airing schedule
        anilistClient.getAiringSchedule(animeId).collect { result ->
            result.onSuccess { episodes ->
                episodeDao.insertAll(episodes)
            }.onFailure { error ->
                // Log error
            }
        }
    }

    suspend fun syncWeeklySchedule(timezone: String) {
        jikanClient.getSchedule().collect { result ->
            result.onSuccess { scheduleMap ->
                // Process schedule and save episodes
                scheduleMap.forEach { (day, items) ->
                    items.forEach { item ->
                        // Convert to EpisodeEntity and save
                        // This is a simplified version - would need proper date parsing
                    }
                }
            }.onFailure { error ->
                // Log error
            }
        }
    }

    // Notification Helpers
    suspend fun checkAndCreateNotifications(timezone: String) {
        val now = System.currentTimeMillis()
        val (startOfDay, endOfDay) = getDayBounds(timezone)
        
        // Get episodes airing today
        val todaysEpisodes = episodeDao.getTodaysEpisodes(startOfDay, endOfDay).first()
        
        for (episode in todaysEpisodes) {
            // Check if notification already exists
            val existing = notificationDao.checkExists(
                episode.animeId, 
                episode.episodeNumber, 
                NotificationType.EPISODE_RELEASED.name
            ).first()
            
            if (existing == null && episode.isAired) {
                // Get anime info
                val anime = animeDao.getById(episode.animeId).first()
                anime?.let {
                    val notification = NotificationEntity(
                        animeId = episode.animeId,
                        episodeNumber = episode.episodeNumber,
                        title = it.titleRomaji,
                        message = "تم إصدار الحلقة ${episode.episodeNumber} من ${it.titleRomaji}",
                        type = NotificationType.EPISODE_RELEASED
                    )
                    notificationDao.insert(notification)
                }
            }
        }
        
        // Check for expected episodes (not yet confirmed as aired)
        val upcomingEpisodes = episodeDao.getUpcomingEpisodes(now, 20).first()
        
        for (episode in upcomingEpisodes) {
            if (!episode.isAired && episode.isConfirmed) {
                val existing = notificationDao.checkExists(
                    episode.animeId,
                    episode.episodeNumber,
                    NotificationType.EPISODE_EXPECTED.name
                ).first()
                
                if (existing == null) {
                    val anime = animeDao.getById(episode.animeId).first()
                    anime?.let {
                        val notification = NotificationEntity(
                            animeId = episode.animeId,
                            episodeNumber = episode.episodeNumber,
                            title = it.titleRomaji,
                            message = "الحلقة ${episode.episodeNumber} من ${it.titleRomaji} متوقعة قريباً",
                            type = NotificationType.EPISODE_EXPECTED
                        )
                        notificationDao.insert(notification)
                    }
                }
            }
        }
    }

    private fun getDayBounds(timezone: String): Pair<Long, Long> {
        val zone = java.time.ZoneId.of(timezone)
        val now = java.time.ZonedDateTime.now(zone)
        val startOfDay = now.toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfDay = now.toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return startOfDay to endOfDay
    }

    // Initialize with some trending anime if empty
    suspend fun initializeIfEmpty() {
        val count = animeDao.getAll().first().size
        if (count == 0) {
            syncTrendingAnime()
        }
    }
}
