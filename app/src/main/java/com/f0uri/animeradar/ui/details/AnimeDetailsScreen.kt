package com.f0uri.animeradar.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f0uri.animeradar.data.api.MediaRichDetails
import com.f0uri.animeradar.data.api.RelatedAnime
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import com.f0uri.animeradar.ui.common.PosterThumb
import com.f0uri.animeradar.ui.common.SectionTitle
import com.f0uri.animeradar.ui.common.displayTitle
import com.f0uri.animeradar.ui.common.formatFullDate
import com.f0uri.animeradar.ui.common.formatLabel
import com.f0uri.animeradar.ui.common.statusLabel
import com.f0uri.animeradar.ui.common.timeUntilText
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable
import com.f0uri.animeradar.util.CalendarHelper
import com.f0uri.animeradar.util.ShareCardGenerator
import kotlinx.coroutines.launch

/**
 * Anime details as a bottom sheet, ~92% max height (Claude HTML .sheet / .scrim).
 * Hero 112dp poster, next-episode gradient card, info rows, synopsis, follow CTA.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailsSheet(
    animeId: Int,
    repository: AnimeRepository,
    onDismiss: () -> Unit,
    onAnimeClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val viewModel: AnimeDetailsViewModel = viewModel(
        key = "details_$animeId",
        factory = viewModelFactory { initializer { AnimeDetailsViewModel(repository, animeId, context) } }
    )
    val anime by viewModel.anime.collectAsState()
    val isFollowed by viewModel.isFollowed.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val translation by viewModel.translation.collectAsState()
    val translationState by viewModel.translationState.collectAsState()
    val richDetails by viewModel.richDetails.collectAsState()

    val colors = naghmaColors()
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.92f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.card,
        dragHandle = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button: 44dp circle, fill bg, arrow icon, tap sound — closes the sheet
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(colors.fill, RoundedCornerShape(50.dp))
                        .tapClickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = colors.ink,
                        modifier = Modifier.size(24.dp)
                    )
                }
                // Grab handle, centered
                Box(
                    modifier = Modifier
                        .size(38.dp, 5.dp)
                        .background(colors.mute.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                )
                // Balance spacer so the grab handle stays centered
                Spacer(modifier = Modifier.size(44.dp))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 24.dp)
        ) {
            when {
                anime == null && isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = colors.acc, modifier = Modifier.size(32.dp))
                        Text(text = "جارٍ التحميل…", color = colors.mute, fontSize = 17.sp)
                    }
                }
                anime == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = error ?: "لم يتم العثور على الأنمي",
                            color = colors.mute,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.fill,
                            modifier = Modifier.tapClickable { viewModel.refresh() }
                        ) {
                            Text(
                                text = "إعادة المحاولة",
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.ink
                            )
                        }
                    }
                }
                else -> {
                    SheetContent(
                        anime = anime!!,
                        isFollowed = isFollowed,
                        onToggleFollow = { viewModel.toggleFollow() },
                        translation = translation,
                        translationState = translationState,
                        onTranslateClick = { viewModel.translateSynopsis() },
                        richDetails = richDetails,
                        onAnimeClick = onAnimeClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SheetContent(
    anime: AnimeEntity,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    translation: String?,
    translationState: TranslationState,
    onTranslateClick: () -> Unit,
    richDetails: MediaRichDetails?,
    onAnimeClick: (Int) -> Unit
) {
    val colors = naghmaColors()
    var showTrailer by remember { mutableStateOf(false) }
    val shareScope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }
    val shareContext = LocalContext.current
    val nextEp = anime.nextAiringEpisode
    val nextAt = anime.nextAiringAt
    val genres = anime.genres.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
    val studio = anime.studios.split(",").map { it.trim() }.firstOrNull { it.isNotEmpty() }
    val synopsis = anime.description?.replace(Regex("<[^>]*>"), "")?.trim().orEmpty()

    // Hero: 112dp poster 2:3, 18dp radius + title + romaji + genre chips (HTML .hero)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(anime.coverImageUrl)
                .crossfade(true)
                .build(),
            contentDescription = displayTitle(anime),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(112.dp, 168.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.fill)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayTitle(anime),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = anime.titleRomaji,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mute,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (genres.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    genres.forEach { genre ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.fill
                        ) {
                            Text(
                                text = genre,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 13.sp,
                                color = colors.ink
                            )
                        }
                    }
                }
            }
        }
    }

    // Next episode gradient card (HTML .nx): purple #7C5CFF to #C04BFF
    if (nextEp != null && nextAt != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF7C5CFF), Color(0xFFC04BFF))
                    ),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "الحلقة $nextEp · ${timeUntilText(nextAt)}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = formatFullDate(nextAt),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 17.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }

    // Trailer (YouTube): thumbnail + play button, opens an in-app WebView player
    val trailerId = richDetails?.trailerId
    if (richDetails?.trailerSite == "youtube" && !trailerId.isNullOrBlank()) {
        val thumbUrl = richDetails.trailerThumbnail
            ?: "https://i.ytimg.com/vi/$trailerId/hqdefault.jpg"
        SectionTitle("التريلر")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.fill)
                .tapClickable { showTrailer = true },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(thumbUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "التريلر",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Color(0x73000000), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "تشغيل التريلر",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        if (showTrailer) {
            TrailerPlayerDialog(videoId = trailerId, onDismiss = { showTrailer = false })
        }
    }

    // Info rows group (HTML .grp + R()): only rows with a value, in HTML order
    val infoRows = buildList {
        statusLabel(anime.status).takeIf { it.isNotEmpty() }?.let { add("الحالة" to it) }
        formatLabel(anime).takeIf { it.isNotEmpty() }?.let { add("النوع" to it) }
        anime.episodes?.takeIf { it > 0 }?.let { add("عدد الحلقات" to it.toString()) }
        anime.duration?.let { add("مدة الحلقة" to "$it د") }
        studio?.let { add("الاستوديو" to it) }
        anime.averageScore?.let { add("التقييم" to "$it%") }
    }
    if (infoRows.isNotEmpty()) {
        NaghmaCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                infoRows.forEachIndexed { index, (label, value) ->
                    InfoRow(label = label, value = value, isFirst = index == 0)
                }
            }
        }
    }

    // Synopsis (HTML .syn): 15sp, mute, ltr, left-aligned
    if (synopsis.isNotEmpty()) {
        Text(
            text = synopsis,
            color = colors.mute,
            fontSize = 15.sp,
            lineHeight = 26.sp,
            textAlign = TextAlign.Left,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp)
        )

        // One-tap Arabic translation (ML Kit on-device): button + result below
        when (translationState) {
            is TranslationState.DownloadingModel, is TranslationState.Translating -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = colors.acc,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (translationState is TranslationState.DownloadingModel) {
                            "جارٍ تنزيل نموذج الترجمة…"
                        } else {
                            "جارٍ الترجمة…"
                        },
                        color = colors.mute,
                        fontSize = 14.sp
                    )
                }
            }
            is TranslationState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (translationState as TranslationState.Error).message,
                        color = colors.acc,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.fill,
                        modifier = Modifier.tapClickable { onTranslateClick() }
                    ) {
                        Text(
                            text = "إعادة المحاولة",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.ink
                        )
                    }
                }
            }
            else -> {
                if (translation == null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.fill,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .tapClickable { onTranslateClick() }
                    ) {
                        Text(
                            text = "ترجمة إلى العربية",
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.acc
                        )
                    }
                }
            }
        }
        if (translation != null) {
            Text(
                text = "الترجمة إلى العربية",
                color = colors.mute,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp)
            )
            Text(
                text = translation,
                color = colors.ink,
                fontSize = 15.sp,
                lineHeight = 26.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
            )
        }
    }

    // Characters: top 8, Arabic voice actor first when available, else Japanese
    if (richDetails != null && richDetails.characters.isNotEmpty()) {
        SectionTitle("الشخصيات")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            richDetails.characters.forEach { character ->
                Column(
                    modifier = Modifier.width(72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(character.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = character.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.fill)
                    )
                    Text(
                        text = character.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    character.voiceActor?.let { va ->
                        Text(
                            text = va,
                            fontSize = 11.sp,
                            color = colors.mute,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Related parts: PREQUEL / SEQUEL as tappable rows opening their details
    if (richDetails != null && richDetails.relations.isNotEmpty()) {
        SectionTitle("الأجزاء المرتبطة")
        NaghmaCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                richDetails.relations.forEachIndexed { index, related ->
                    RelationRow(
                        related = related,
                        isFirst = index == 0,
                        onClick = { onAnimeClick(related.id) }
                    )
                }
            }
        }
    }

    // Similar anime: horizontal carousel, tappable
    if (richDetails != null && richDetails.similar.isNotEmpty()) {
        SectionTitle("أنميات مشابهة")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            richDetails.similar.forEach { similar ->
                Column(
                    modifier = Modifier
                        .width(100.dp)
                        .tapClickable { onAnimeClick(similar.id) }
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(similar.coverUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = similar.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(100.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.fill)
                    )
                    Text(
                        text = similar.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }

    // Follow CTA: full-width 56dp pill, purple; fill bg when followed (HTML .cta / .cta.f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .height(56.dp)
            .tapClickable { onToggleFollow() },
        shape = RoundedCornerShape(999.dp),
        color = if (isFollowed) colors.fill else colors.acc,
        shadowElevation = if (isFollowed) 0.dp else 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isFollowed) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                contentDescription = null,
                tint = if (isFollowed) colors.ink else Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isFollowed) "تتم متابعته" else "متابعة الأنمي",
                color = if (isFollowed) colors.ink else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }

    // Add the next episode to the phone calendar (no permission needed)
    if (nextEp != null && nextAt != null) {
        val calendarContext = LocalContext.current
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(56.dp)
                .tapClickable {
                    CalendarHelper.addEpisodeToCalendar(
                        calendarContext,
                        displayTitle(anime),
                        nextEp,
                        nextAt,
                        anime.duration
                    )
                },
            shape = RoundedCornerShape(999.dp),
            color = colors.fill
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = null,
                    tint = colors.acc,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إضافة إلى التقويم",
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }

    // Share the anime card (cover + title + next episode, Sukun branding)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .height(56.dp)
            .tapClickable {
                if (!isSharing) {
                    isSharing = true
                    shareScope.launch {
                        try {
                            val file = ShareCardGenerator.generateCard(shareContext, anime)
                            ShareCardGenerator.shareCard(shareContext, file)
                        } catch (e: Exception) {
                        } finally {
                            isSharing = false
                        }
                    }
                }
            },
        shape = RoundedCornerShape(999.dp),
        color = colors.fill
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSharing) {
                CircularProgressIndicator(
                    color = colors.acc,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = colors.acc,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSharing) "جارٍ تجهيز البطاقة…" else "مشاركة بطاقة الأنمي",
                color = colors.ink,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
private fun RelationRow(related: RelatedAnime, isFirst: Boolean, onClick: () -> Unit) {
    val colors = naghmaColors()
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(start = 16.dp)
                    .background(colors.sep)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tapClickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PosterThumb(imageUrl = related.coverUrl, contentDescription = related.title)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = related.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 17.sp
                )
                Text(
                    text = when (related.relationType) {
                        "PREQUEL" -> "الجزء السابق"
                        "SEQUEL" -> "الجزء التالي"
                        else -> related.relationType
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mute,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/** In-app YouTube player for the trailer (no API key, nocookie embed). */
@Composable
private fun TrailerPlayerDialog(videoId: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        webChromeClient = WebChromeClient()
                        webViewClient = WebViewClient()
                        loadUrl("https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&rel=0")
                    }
                },
                modifier = Modifier.matchParentSize(),
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                }
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, isFirst: Boolean) {
    val colors = naghmaColors()
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(start = 16.dp)
                    .background(colors.sep)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.mute,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}
