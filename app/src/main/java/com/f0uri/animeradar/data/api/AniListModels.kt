package com.f0uri.animeradar.data.api

import kotlinx.serialization.Serializable

@Serializable
data class AniListResponse<T>(
    val data: T?,
    val errors: List<AniListError>?
)

@Serializable
data class AniListError(
    val message: String,
    val status: Int?
)

@Serializable
data class AniListMedia(
    val id: Int,
    val title: AniListTitle,
    val coverImage: AniListImage,
    val bannerImage: String?,
    val description: String?,
    val season: String?,
    val seasonYear: Int?,
    val format: String?,
    val status: String?,
    val episodes: Int?,
    val duration: Int?,
    val startDate: AniListDate?,
    val endDate: AniListDate?,
    val nextAiringEpisode: AniListNextAiring?,
    val averageScore: Float?,
    val popularity: Int?,
    val genres: List<String>,
    val studios: AniListStudios,
    val source: String,
    val updatedAt: Long
)

@Serializable
data class AniListTitle(
    val romaji: String,
    val english: String?,
    val native: String
)

@Serializable
data class AniListImage(
    val large: String?,
    val medium: String?
)

@Serializable
data class AniListDate(
    val year: Int?,
    val month: Int?,
    val day: Int?
)

@Serializable
data class AniListNextAiring(
    val episode: Int,
    val airingAt: Long,
    val timeUntilAiring: Long
)

@Serializable
data class AniListStudios(
    val nodes: List<AniListStudio>
)

@Serializable
data class AniListStudio(
    val name: String
)

@Serializable
data class AniListPageInfo(
    val hasNextPage: Boolean,
    val lastPage: Int
)

@Serializable
data class AniListMediaConnection(
    val pageInfo: AniListPageInfo,
    val nodes: List<AniListMedia>
)

@Serializable
data class AniListData(
    val Page: AniListPage?
)

@Serializable
data class AniListPage(
    val pageInfo: AniListPageInfo,
    val media: List<AniListMedia>
)

@Serializable
data class AniListMediaData(
    val Media: AniListMedia?
)

@Serializable
data class AniListAiringScheduleData(
    val Media: AniListMediaWithSchedule?
)

@Serializable
data class AniListMediaWithSchedule(
    val id: Int,
    val airingSchedule: AniListAiringScheduleConnection
)

@Serializable
data class AniListAiringScheduleConnection(
    val nodes: List<AniListAiringScheduleNode>,
    val pageInfo: AniListPageInfo
)

@Serializable
data class AniListAiringScheduleNode(
    val episode: Int,
    val airingAt: Long,
    val timeUntilAiring: Long
)
