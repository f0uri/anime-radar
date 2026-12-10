package com.f0uri.animeradar.data.api

import com.f0uri.animeradar.data.db.AnimeEntity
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
    val updatedAt: Long,
    val isAdult: Boolean = false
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

@Serializable
data class AniListSchedulePageInfo(
    val hasNextPage: Boolean
)

@Serializable
data class AniListAiringScheduleItem(
    val airingAt: Long,
    val episode: Int,
    val media: AniListMedia
)

@Serializable
data class AniListSchedulePage(
    val pageInfo: AniListSchedulePageInfo,
    val airingSchedules: List<AniListAiringScheduleItem>
)

@Serializable
data class AniListDayScheduleData(
    val Page: AniListSchedulePage?
)

/** One airing entry of a day schedule, with its media already converted to an entity. */
data class AiringScheduleItem(
    val airingAtSec: Long,
    val episode: Int,
    val anime: AnimeEntity
)

/** One page of a day schedule. */
data class DayScheduleResult(
    val items: List<AiringScheduleItem>,
    val hasNextPage: Boolean
)

@Serializable
data class AniListStudioMediaData(
    val Studio: AniListStudioMedia? = null
)

@Serializable
data class AniListStudioMedia(
    val media: AniListMediaConnection? = null
)

// ===== Rich details (Media.trailer / characters / relations / recommendations) =====

@Serializable
data class AniListTrailer(
    val id: String? = null,
    val site: String? = null,
    val thumbnail: String? = null
)

@Serializable
data class AniListCharacterName(
    val full: String? = null
)

@Serializable
data class AniListCharacterImage(
    val large: String? = null
)

@Serializable
data class AniListVoiceActor(
    val name: AniListCharacterName = AniListCharacterName(),
    val languageV2: String? = null
)

@Serializable
data class AniListCharacter(
    val name: AniListCharacterName = AniListCharacterName(),
    val image: AniListCharacterImage? = null,
    val voiceActors: List<AniListVoiceActor> = emptyList()
)

@Serializable
data class AniListCharacterConnection(
    val nodes: List<AniListCharacter> = emptyList()
)

@Serializable
data class AniListRelationNode(
    val id: Int,
    val title: AniListTitle,
    val coverImage: AniListImage
)

@Serializable
data class AniListRelationEdge(
    val relationType: String? = null,
    val node: AniListRelationNode? = null
)

@Serializable
data class AniListRelationConnection(
    val edges: List<AniListRelationEdge> = emptyList()
)

@Serializable
data class AniListRecommendationNode(
    val mediaRecommendation: AniListRelationNode? = null
)

@Serializable
data class AniListRecommendationConnection(
    val nodes: List<AniListRecommendationNode> = emptyList()
)

@Serializable
data class AniListMediaDetails(
    val trailer: AniListTrailer? = null,
    val characters: AniListCharacterConnection? = null,
    val relations: AniListRelationConnection? = null,
    val recommendations: AniListRecommendationConnection? = null
)

@Serializable
data class AniListMediaDetailsData(
    val Media: AniListMediaDetails? = null
)

/** UI-ready rich details for one anime. */
data class CharacterInfo(
    val name: String,
    val imageUrl: String?,
    val voiceActor: String?
)

data class RelatedAnime(
    val id: Int,
    val relationType: String,
    val title: String,
    val coverUrl: String?
)

data class SimilarAnime(
    val id: Int,
    val title: String,
    val coverUrl: String?
)

data class MediaRichDetails(
    val trailerId: String?,
    val trailerSite: String?,
    val trailerThumbnail: String?,
    val characters: List<CharacterInfo>,
    val relations: List<RelatedAnime>,
    val similar: List<SimilarAnime>
)
