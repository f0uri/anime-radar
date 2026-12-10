package com.f0uri.animeradar.data.api

import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

class JikanApiClient(private val client: OkHttpClient) {
    private val BASE_URL = "https://api.jikan.moe/v4"
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getSchedule(): Flow<Result<Map<String, List<JikanScheduleItem>>>> = flow {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/schedules")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            val data = json.decodeFromString<JikanResponse<JikanScheduleResponse>>(body)
            emit(Result.success(data.data.data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getAnimeDetails(malId: Int): Flow<Result<JikanAnime>> = flow {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/anime/$malId/full")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            val data = json.decodeFromString<JikanResponse<JikanAnime>>(body)
            emit(Result.success(data.data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getEpisodes(malId: Int, page: Int = 1): Flow<Result<List<JikanEpisode>>> = flow {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/anime/$malId/episodes?page=$page")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            val data = json.decodeFromString<JikanResponse<JikanEpisodesResponse>>(body)
            emit(Result.success(data.data.data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun searchAnime(query: String, page: Int = 1): Flow<Result<List<JikanAnime>>> = flow {
        try {
            val encodedQuery = query.replace(" ", "%20")
            val request = Request.Builder()
                .url("$BASE_URL/anime?q=$encodedQuery&page=$page&sfw=true")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            val data = json.decodeFromString<JikanResponse<List<JikanAnime>>>(body)
            emit(Result.success(data.data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getSeasonalAnime(year: Int, season: String, page: Int = 1): Flow<Result<List<JikanAnime>>> = flow {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/seasons/$year/$season?page=$page&sfw=true")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            val data = json.decodeFromString<JikanResponse<List<JikanAnime>>>(body)
            emit(Result.success(data.data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    companion object {
        fun convertToAnimeEntity(jikan: JikanAnime): AnimeEntity {
            return AnimeEntity(
                id = jikan.mal_id,
                titleRomaji = jikan.title_japanese ?: jikan.title,
                titleEnglish = jikan.title_english,
                titleNative = jikan.title_japanese ?: jikan.title,
                coverImageUrl = jikan.images.jpg.large_image_url ?: jikan.images.jpg.image_url,
                bannerImageUrl = null,
                description = jikan.synopsis,
                season = jikan.season,
                seasonYear = jikan.year,
                format = jikan.type,
                status = jikan.status,
                episodes = jikan.episodes,
                duration = jikan.duration,
                startDate = jikan.aired?.from?.let { parseDate(it) },
                endDate = jikan.aired?.to?.let { parseDate(it) },
                nextAiringEpisode = null,
                nextAiringAt = null,
                averageScore = jikan.score,
                popularity = jikan.popularity,
                genres = jikan.genres.map { it.name }.joinToString(","),
                studios = jikan.studios.map { it.name }.joinToString(","),
                source = jikan.source ?: "Unknown",
                updatedAt = System.currentTimeMillis()
            )
        }

        fun convertToEpisodeEntities(jikan: JikanAnime, episodes: List<JikanEpisode>): List<EpisodeEntity> {
            return episodes.mapNotNull { ep ->
                ep.episode?.let { episodeNum ->
                    EpisodeEntity(
                        animeId = jikan.mal_id,
                        episodeNumber = episodeNum,
                        title = ep.title,
                        airDate = ep.aired?.let { parseDateTime(it) },
                        isAired = ep.aired != null && parseDateTime(ep.aired!!) <= System.currentTimeMillis(),
                        isConfirmed = ep.aired != null
                    )
                }
            }
        }

        private fun parseDate(dateStr: String): String {
            // Parse ISO date string and return YYYY-MM-DD
            try {
                val parts = dateStr.split("T")[0].split("-")
                if (parts.size == 3) {
                    return "${parts[0]}-${parts[1]}-${parts[2]}"
                }
            } catch (e: Exception) {
                // Ignore
            }
            return dateStr
        }

        private fun parseDateTime(dateStr: String): Long {
            try {
                // Try parsing ISO 8601 format
                return java.time.Instant.parse(dateStr.replace(" ", "T")).toEpochMilli()
            } catch (e: Exception) {
                // Fallback
                return System.currentTimeMillis()
            }
        }
    }
}
