package com.f0uri.animeradar.data.api

import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class AniListApiClient(private val client: OkHttpClient) {
    private val BASE_URL = "https://graphql.anilist.co"
    private val json = Json { ignoreUnknownKeys = true }
    private val mediaType = "application/json".toMediaType()

    private val SEARCH_QUERY = """
        query (\$search: String, \$page: Int, \$perPage: Int) {
            Page(page: \$page, perPage: \$perPage) {
                pageInfo { hasNextPage, lastPage }
                media(search: \$search, type: ANIME, sort: [POPULARITY_DESC]) {
                    id
                    title { romaji, english, native }
                    coverImage { large, medium }
                    bannerImage
                    description
                    season
                    seasonYear
                    format
                    status
                    episodes
                    duration
                    startDate { year, month, day }
                    endDate { year, month, day }
                    nextAiringEpisode { episode, airingAt, timeUntilAiring }
                    averageScore
                    popularity
                    genres
                    studios { nodes { name } }
                    source
                    updatedAt
                }
            }
        }
    """.trimIndent()

    private val GET_MEDIA_QUERY = """
        query (\$id: Int) {
            Media(id: \$id, type: ANIME) {
                id
                title { romaji, english, native }
                coverImage { large, medium }
                bannerImage
                description
                season
                seasonYear
                format
                status
                episodes
                duration
                startDate { year, month, day }
                endDate { year, month, day }
                nextAiringEpisode { episode, airingAt, timeUntilAiring }
                averageScore
                popularity
                genres
                studios { nodes { name } }
                source
                updatedAt
            }
        }
    """.trimIndent()

    private val GET_AIRING_SCHEDULE = """
        query (\$id: Int) {
            Media(id: \$id, type: ANIME) {
                id
                airingSchedule(notYetAired: true, perPage: 50) {
                    nodes { episode, airingAt, timeUntilAiring }
                    pageInfo { hasNextPage }
                }
            }
        }
    """.trimIndent()

    private val GET_TRENDING = """
        query (\$page: Int, \$perPage: Int) {
            Page(page: \$page, perPage: \$perPage) {
                pageInfo { hasNextPage, lastPage }
                media(type: ANIME, sort: [TRENDING_DESC, POPULARITY_DESC]) {
                    id
                    title { romaji, english, native }
                    coverImage { large, medium }
                    bannerImage
                    description
                    season
                    seasonYear
                    format
                    status
                    episodes
                    duration
                    startDate { year, month, day }
                    endDate { year, month, day }
                    nextAiringEpisode { episode, airingAt, timeUntilAiring }
                    averageScore
                    popularity
                    genres
                    studios { nodes { name } }
                    source
                    updatedAt
                }
            }
        }
    """.trimIndent()

    suspend fun searchAnime(query: String, page: Int = 1, perPage: Int = 20): Flow<Result<List<AnimeEntity>>> = flow {
        try {
            val variables = mapOf(
                "search" to query,
                "page" to page,
                "perPage" to perPage
            )
            val response = executeQuery(SEARCH_QUERY, variables)
            val data = json.decodeFromString<AniListResponse<AniListData>>(response)
            
            if (data.errors != null && data.errors!!.isNotEmpty()) {
                emit(Result.failure(Exception(data.errors!![0].message)))
                return@flow
            }

            val mediaList = data.data?.Page?.media ?: emptyList()
            val animeList = mediaList.map { convertToEntity(it) }
            emit(Result.success(animeList))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getAnimeById(id: Int): Flow<Result<AnimeEntity?>> = flow {
        try {
            val variables = mapOf("id" to id)
            val response = executeQuery(GET_MEDIA_QUERY, variables)
            val data = json.decodeFromString<AniListResponse<AniListMediaData>>(response)

            if (data.errors != null && data.errors!!.isNotEmpty()) {
                emit(Result.failure(Exception(data.errors!![0].message)))
                return@flow
            }

            val media = data.data?.Media
            emit(Result.success(media?.let { convertToEntity(it) }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getAiringSchedule(id: Int): Flow<Result<List<EpisodeEntity>>> = flow {
        try {
            val variables = mapOf("id" to id)
            val response = executeQuery(GET_AIRING_SCHEDULE, variables)
            val data = json.decodeFromString<AniListResponse<AniListAiringScheduleData>>(response)

            if (data.errors != null && data.errors!!.isNotEmpty()) {
                emit(Result.failure(Exception(data.errors!![0].message)))
                return@flow
            }

            val nodes = data.data?.Media?.airingSchedule?.nodes ?: emptyList()
            val episodes = nodes.map { node ->
                EpisodeEntity(
                    animeId = id,
                    episodeNumber = node.episode,
                    title = null,
                    airDate = node.airingAt * 1000L,
                    isAired = false,
                    isConfirmed = true
                )
            }
            emit(Result.success(episodes))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getTrending(page: Int = 1, perPage: Int = 20): Flow<Result<List<AnimeEntity>>> = flow {
        try {
            val variables = mapOf("page" to page, "perPage" to perPage)
            val response = executeQuery(GET_TRENDING, variables)
            val data = json.decodeFromString<AniListResponse<AniListData>>(response)

            if (data.errors != null && data.errors!!.isNotEmpty()) {
                emit(Result.failure(Exception(data.errors!![0].message)))
                return@flow
            }

            val mediaList = data.data?.Page?.media ?: emptyList()
            val animeList = mediaList.map { convertToEntity(it) }
            emit(Result.success(animeList))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    private suspend fun executeQuery(query: String, variables: Map<String, Any>): String {
        val jsonObject = buildJsonObject {
            put("query", query)
            putJsonObject("variables") {
                variables.forEach { (key, value) ->
                    when (value) {
                        is String -> put(key, value)
                        is Int -> put(key, value)
                        is Long -> put(key, value)
                        is Boolean -> put(key, value)
                        else -> put(key, value.toString())
                    }
                }
            }
        }
        val requestBody = jsonObject.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(BASE_URL)
            .post(requestBody)
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .build()

        val response = client.newCall(request).execute()
        return response.body?.string() ?: throw Exception("Empty response")
    }

    private fun convertToEntity(media: AniListMedia): AnimeEntity {
        return AnimeEntity(
            id = media.id,
            titleRomaji = media.title.romaji,
            titleEnglish = media.title.english,
            titleNative = media.title.native,
            coverImageUrl = media.coverImage.large ?: media.coverImage.medium,
            bannerImageUrl = media.bannerImage,
            description = media.description?.replace("<br>", "\n")?.replace("<i>", "")?.replace("</i>", "")?.replace("~!", "")?.replace("!~", ""),
            season = media.season,
            seasonYear = media.seasonYear,
            format = media.format,
            status = media.status,
            episodes = media.episodes,
            duration = media.duration,
            startDate = media.startDate?.let { dateToString(it) },
            endDate = media.endDate?.let { dateToString(it) },
            nextAiringEpisode = media.nextAiringEpisode?.episode,
            nextAiringAt = media.nextAiringEpisode?.airingAt?.let { it * 1000L },
            averageScore = media.averageScore,
            popularity = media.popularity,
            genres = media.genres.joinToString(","),
            studios = media.studios.nodes.map { it.name }.joinToString(","),
            source = media.source,
            updatedAt = media.updatedAt
        )
    }

    private fun dateToString(date: AniListDate): String {
        return "${date.year ?: 0}-${"%02d".format(date.month ?: 1)}-${"%02d".format(date.day ?: 1)}"
    }
}
