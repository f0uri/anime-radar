package com.f0uri.animeradar.ui.details

import com.f0uri.animeradar.ui.theme.tapClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import com.f0uri.animeradar.data.repository.AnimeRepository
import com.f0uri.animeradar.ui.theme.NaghmaButton
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaEmptyState
import com.f0uri.animeradar.ui.theme.NaghmaErrorState
import com.f0uri.animeradar.ui.theme.NaghmaLoading
import com.f0uri.animeradar.ui.theme.naghmaColors
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalContext

@Composable
fun AnimeDetailsScreen(
    animeId: Int,
    repository: AnimeRepository,
    onBackClick: () -> Unit
) {
    val viewModel: AnimeDetailsViewModel = viewModel(factory = viewModelFactory { initializer { AnimeDetailsViewModel(repository, animeId) } })
    val anime by viewModel.anime.collectAsState()
    val episodes by viewModel.episodes.collectAsState()
    val isInWatchlist by viewModel.isInWatchlist.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val colors = naghmaColors()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "تفاصيل الأنمي",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.ArrowBack,
                            contentDescription = "عودة",
                            tint = colors.ink
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.bg
                )
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                NaghmaLoading(message = "جاري تحميل التفاصيل...")
            }
            error != null -> {
                NaghmaErrorState(
                    message = "حدث خطأ: $error",
                    onRetry = { viewModel.refresh() }
                )
            }
            anime == null -> {
                NaghmaErrorState(
                    message = "لم يتم العثور على الأنمي",
                    onRetry = { viewModel.refresh() }
                )
            }
            else -> {
                val animeData = anime!!
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp)
                ) {
                    // Banner Image
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(colors.fill, RoundedCornerShape(22.dp))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(animeData.bannerImageUrl ?: animeData.coverImageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = animeData.titleRomaji,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(colors.fill, RoundedCornerShape(22.dp))
                            )
                            
                            // Gradient overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                colors.bg.copy(alpha = 0.8f)
                                            )
                                        ),
                                        RoundedCornerShape(22.dp)
                                    )
                            )
                        }
                    }
                    
                    // Poster and Title
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Poster
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(animeData.coverImageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = animeData.titleRomaji,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 120.dp, height = 160.dp)
                                    .background(colors.fill, RoundedCornerShape(14.dp))
                            )
                            
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Romaji title (main)
                                Text(
                                    text = animeData.titleRomaji,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                
                                // English title
                                animeData.titleEnglish?.let { english ->
                                    Text(
                                        text = english,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.mute,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                
                                // Native title
                                Text(
                                    text = animeData.titleNative,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mute,
                                    fontSize = 13.sp
                                )
                                
                                // Season and year
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    animeData.season?.let { season ->
                                        animeData.seasonYear?.let { year ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = colors.fill
                                            ) {
                                                Text(
                                                    text = "$season $year",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mute,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                    
                                    animeData.format?.let { format ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.fill
                                        ) {
                                            Text(
                                                text = format,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mute,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                    
                                    animeData.averageScore?.let { score ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.on
                                        ) {
                                            Text(
                                                text = "★ $score",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                
                                // Status
                                animeData.status?.let { status ->
                                    Text(
                                        text = getStatusLabel(status),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.acc,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                    
                    // Action Buttons
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NaghmaButton(
                                modifier = Modifier.weight(1f),
                                text = if (isInWatchlist) "في قائمتي" else "أضف إلى قائمتي",
                                onClick = { viewModel.toggleWatchlist() },
                                icon = {
                                    Icon(
                                        imageVector = if (isInWatchlist) {
                                            androidx.compose.material.icons.Icons.Filled.Check
                                        } else {
                                            androidx.compose.material.icons.Icons.Filled.Add
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            )
                            
                            Surface(
                                modifier = Modifier
                                    .size(58.dp)
                                    .tapClickable { viewModel.toggleFavorite() },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isFavorite) colors.acc else colors.fill
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFavorite) {
                                            androidx.compose.material.icons.Icons.Filled.Favorite
                                        } else {
                                            androidx.compose.material.icons.Icons.Filled.FavoriteBorder
                                        },
                                        contentDescription = "مفضلة",
                                        tint = if (isFavorite) Color.White else colors.mute,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Description
                    animeData.description?.let { description ->
                        item {
                            NaghmaCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "الوصف",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    
                                    Text(
                                        text = description.replace(Regex("<[^>]*>"), ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.ink,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                    
                    // Info Card
                    item {
                        NaghmaCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "معلومات الأنمي",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                
                                InfoRow(label = "الموسم", value = "${animeData.season ?: ""} ${animeData.seasonYear ?: ""}")
                                InfoRow(label = "عدد الحلقات", value = animeData.episodes?.toString() ?: "غير معروف")
                                InfoRow(label = "مدة الحلقة", value = animeData.duration?.let { "$it دقيقة" } ?: "غير معروف")
                                InfoRow(label = "تاريخ البدء", value = animeData.startDate ?: "غير معروف")
                                InfoRow(label = "تاريخ الانتهاء", value = animeData.endDate ?: "غير معروف")
                                InfoRow(label = "النوع", value = animeData.genres)
                                InfoRow(label = "الاستوديو", value = animeData.studios)
                                InfoRow(label = "المصدر", value = animeData.source)
                                
                                // Next episode info
                                animeData.nextAiringEpisode?.let { episode ->
                                    animeData.nextAiringAt?.let { time ->
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.fill
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Text(
                                                    text = "الحلقة القادمة",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.acc,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                
                                                Text(
                                                    text = "الحلقة $episode",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = colors.ink,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                                
                                                Text(
                                                    text = formatDateTime(time, "Asia/Tokyo"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.mute,
                                                    fontSize = 13.sp
                                                )
                                                
                                                Text(
                                                    text = formatRelativeTime(time),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.acc,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Episodes List
                    item {
                        Text(
                            text = "قائمة الحلقات",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    
                    if (episodes.isEmpty()) {
                        item {
                            NaghmaEmptyState(
                                modifier = Modifier.height(120.dp),
                                message = "لا توجد حلقات متاحة\nسيتم تحديث القائمة قريباً"
                            )
                        }
                    } else {
                        items(episodes) { episode ->
                            EpisodeItem(
                                episode = episode,
                                timezone = "Asia/Tokyo"
                            )
                        }
                    }
                    
                    // Bottom padding
                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = naghmaColors()
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.mute,
            fontSize = 14.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.ink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun EpisodeItem(
    episode: EpisodeEntity,
    timezone: String
) {
    val colors = naghmaColors()
    
    NaghmaCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Episode number
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.fill, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = episode.episodeNumber.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = episode.title ?: "حلقة ${episode.episodeNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 15.sp
                )
                
                episode.airDate?.let { airDate ->
                    Text(
                        text = formatDateTime(airDate, timezone),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 12.sp
                    )
                }
                
                // Status badge
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    when {
                        episode.isAired -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.on
                            ) {
                                Text(
                                    text = "تم العرض",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        episode.isConfirmed -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF007AFF)
                            ) {
                                Text(
                                    text = "مؤكد",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFF9500)
                            ) {
                                Text(
                                    text = "متوقع",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            
            if (episode.isAired) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                    contentDescription = "شاهد",
                    tint = colors.acc,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private fun getStatusLabel(status: String): String {
    return when (status) {
        "RELEASING" -> "يُبث الآن"
        "FINISHED" -> "مكتمل"
        "NOT_YET_RELEASED" -> "لم يُعرض بعد"
        else -> status
    }
}

private fun formatDateTime(timestamp: Long, timezone: String): String {
    val zonedDateTime = java.time.Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.of(timezone))
    
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy 'في' h:mm a", Locale("ar"))
    return zonedDateTime.format(formatter)
}

private fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = timestamp - now
    
    return when {
        diff < -24 * 60 * 60 * 1000 -> "تم بثه منذ ${Math.abs(diff / (24 * 60 * 60 * 1000))} يوم"
        diff < -60 * 60 * 1000 -> "تم بثه منذ ${Math.abs(diff / (60 * 60 * 1000))} ساعة"
        diff < 0 -> "تم بثه للتو"
        diff < 60 * 1000 -> "يُبث الآن"
        diff < 60 * 60 * 1000 -> "بعد ${diff / (60 * 1000)} دقيقة"
        diff < 24 * 60 * 60 * 1000 -> "بعد ${diff / (60 * 60 * 1000)} ساعة"
        else -> "بعد ${diff / (24 * 60 * 60 * 1000)} يوم"
    }
}

