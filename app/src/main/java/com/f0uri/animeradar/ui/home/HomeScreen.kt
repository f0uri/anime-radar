package com.f0uri.animeradar.ui.home

import com.f0uri.animeradar.ui.theme.tapClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.NotificationEntity
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaEmptyState
import com.f0uri.animeradar.ui.theme.NaghmaLoading
import com.f0uri.animeradar.ui.theme.naghmaColors
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAnimeClick: (Int) -> Unit,
    onSeeAllNotifications: () -> Unit,
    onSeeAllFavorites: () -> Unit
) {
    val greeting by viewModel.greeting.collectAsState()
    val followedCount by viewModel.followedCount.collectAsState()
    val todaysEpisodes by viewModel.todaysEpisodes.collectAsState()
    val upcomingEpisodes by viewModel.upcomingEpisodes.collectAsState()
    val latestNotifications by viewModel.latestNotifications.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    val colors = naghmaColors()

    if (isLoading) {
        NaghmaLoading(message = "جاري تحميل البيانات...")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 100.dp)
    ) {
        // Greeting Header - 34sp title as in Naghma design
        Column(
            modifier = Modifier.padding(top = 34.dp, bottom = 16.dp)
        ) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.displayLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )
            Text(
                text = "أنميات تتابعها: $followedCount",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.mute,
                fontSize = 14.sp
            )
        }

        // Today's New Episodes Section
        SectionHeader(
            title = "حلقات اليوم الجديدة",
            count = todaysEpisodes.size,
            onClick = { /* Navigate to schedule */ }
        )

        if (todaysEpisodes.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.height(80.dp),
                message = "لا توجد حلقات جديدة اليوم"
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                items(todaysEpisodes) { anime ->
                    AnimeEpisodeCard(
                        anime = anime,
                        onClick = { onAnimeClick(anime.id) }
                    )
                }
            }
        }

        // Upcoming Episodes Section
        SectionHeader(
            title = "الحلقات القادمة",
            count = upcomingEpisodes.size,
            onClick = { /* Could navigate to schedule */ }
        )

        if (upcomingEpisodes.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.height(80.dp),
                message = "لا توجد حلقات قادمة"
            )
        } else {
            NaghmaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column {
                    upcomingEpisodes.take(5).forEachIndexed { index, anime ->
                        UpcomingEpisodeRow(
                            anime = anime,
                            isFirst = index == 0,
                            onClick = { onAnimeClick(anime.id) }
                        )
                    }
                }
            }
        }

        // Latest Notifications Section
        SectionHeader(
            title = "أحدث الإشعارات",
            count = latestNotifications.size,
            onClick = onSeeAllNotifications,
            actionText = "عرض الكل"
        )

        if (latestNotifications.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.height(80.dp),
                message = "لا توجد إشعارات"
            )
        } else {
            NaghmaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column {
                    latestNotifications.forEachIndexed { index, notification ->
                        NotificationRow(
                            notification = notification,
                            isFirst = index == 0
                        )
                    }
                }
            }
        }

        // Favorites Section
        SectionHeader(
            title = "المفضلة",
            count = favorites.size,
            onClick = onSeeAllFavorites,
            actionText = "عرض الكل"
        )

        if (favorites.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.height(80.dp),
                message = "لا توجد أنميات مفضلة بعد"
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                items(favorites) { anime ->
                    FavoriteAnimeCard(
                        anime = anime,
                        onClick = { onAnimeClick(anime.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int? = null,
    onClick: (() -> Unit)? = null,
    actionText: String? = null
) {
    val colors = naghmaColors()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            count?.let {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.acc
                ) {
                    Text(
                        text = it.toString(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        actionText?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = colors.acc,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.tapClickable { onClick?.invoke() }
            )
        }
    }
}

@Composable
private fun AnimeEpisodeCard(
    anime: AnimeEntity,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Surface(
        modifier = Modifier
            .width(120.dp)
            .tapClickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        shadowElevation = 2.dp
    ) {
        Column {
            // Cover image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(anime.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = anime.titleRomaji,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 120.dp, height = 160.dp)
                    .background(colors.fill, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = anime.titleRomaji,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 14.sp
                )
                
                anime.nextAiringEpisode?.let { episode ->
                    Text(
                        text = "الحلقة $episode",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.acc,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                
                anime.nextAiringAt?.let { time ->
                    Text(
                        text = formatTimeUntilAiring(time),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mute,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingEpisodeRow(
    anime: AnimeEntity,
    isFirst: Boolean,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Column {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(horizontal = 16.dp)
                    .background(colors.sep)
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tapClickable { onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cover thumbnail
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(anime.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = anime.titleRomaji,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .background(colors.fill, RoundedCornerShape(14.dp))
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = anime.titleRomaji,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                anime.nextAiringEpisode?.let { episode ->
                    Text(
                        text = "الحلقة $episode",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 14.sp
                    )
                }
            }
            
            anime.nextAiringAt?.let { time ->
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatDate(time),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ink,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        text = formatTimeUntilAiring(time),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mute,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteAnimeCard(
    anime: AnimeEntity,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Surface(
        modifier = Modifier
            .width(100.dp)
            .tapClickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        shadowElevation = 2.dp
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(anime.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = anime.titleRomaji,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 100.dp, height = 130.dp)
                    .background(colors.fill, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = anime.titleRomaji,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = colors.acc,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "مفضلة",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mute,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(
    notification: NotificationEntity,
    isFirst: Boolean
) {
    val colors = naghmaColors()
    
    Column {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(horizontal = 16.dp)
                    .background(colors.sep)
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Notification icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.fill, RoundedCornerShape(50.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(imageVector = androidx.compose.material.icons.Icons.Filled.Notifications, contentDescription = null, tint = colors.acc, modifier = Modifier.size(20.dp))
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mute,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = formatRelativeTime(notification.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mute,
                    fontSize = 11.sp
                )
            }
            
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(colors.acc, RoundedCornerShape(5.dp))
                )
            }
        }
    }
}

// Helper functions
private fun formatTimeUntilAiring(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = timestamp - now
    
    return when {
        diff < 0 -> "تم بثه"
        diff < 60 * 1000 -> "الآن"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} دقيقة"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} ساعة"
        else -> "${diff / (24 * 60 * 60 * 1000)} يوم"
    }
}

private fun formatDate(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("dd/MM", java.util.Locale("ar"))
    return format.format(date)
}

private fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "الآن"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} دقيقة مضت"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} ساعة مضت"
        diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)} يوم مضى"
        else -> {
            val date = java.util.Date(timestamp)
            val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale("ar"))
            format.format(date)
        }
    }
}

