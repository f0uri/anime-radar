package com.f0uri.animeradar.ui.schedule

import com.f0uri.animeradar.ui.theme.tapClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.data.db.EpisodeEntity
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaEmptyState
import com.f0uri.animeradar.ui.theme.NaghmaLoading
import com.f0uri.animeradar.ui.theme.naghmaColors
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalContext

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    onAnimeClick: (Int) -> Unit
) {
    val currentWeekDates by viewModel.currentWeekDates.collectAsState()
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsState()
    val episodesByDay by viewModel.episodesByDay.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val timezone by viewModel.timezone.collectAsState()
    
    val colors = naghmaColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 100.dp)
    ) {
        // Title - 34sp
        Text(
            text = "الجدول الأسبوعي",
            style = MaterialTheme.typography.displayLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            modifier = Modifier.padding(top = 34.dp, bottom = 16.dp)
        )

        // Week navigation
        NaghmaCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousWeek() }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft,
                        contentDescription = "الأسبوع السابق",
                        tint = colors.acc,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = viewModel.getWeekLabel(),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (timezone == "Asia/Tokyo") "بتوقيت اليابان" else "بتوقيت المغرب",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mute,
                        fontSize = 12.sp
                    )
                }
                
                IconButton(onClick = { viewModel.nextWeek() }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                        contentDescription = "الأسبوع القادم",
                        tint = colors.acc,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Today button
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.fill,
                    modifier = Modifier.tapClickable { viewModel.goToToday() }
                ) {
                    Text(
                        text = "الذهاب إلى اليوم",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.acc,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Day selector - horizontal scrollable days
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            currentWeekDates.forEachIndexed { index, date ->
                val isSelected = index == selectedDayIndex
                val isToday = date == LocalDate.now(ZoneId.of(timezone))
                
                Surface(
                    modifier = Modifier
                        .tapClickable { viewModel.selectDay(index) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) colors.acc else colors.card,
                    shadowElevation = if (isSelected) 4.dp else 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = viewModel.getDayShortName(date),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else colors.ink,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                        
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) Color.White else colors.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        
                        Text(
                            text = date.format(DateTimeFormatter.ofPattern("MMM", Locale("ar"))),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else colors.mute,
                            fontSize = 11.sp
                        )
                        
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(colors.on, RoundedCornerShape(3.dp))
                                    .padding(top = 4.dp)
                            )
                        }
                        
                        // Episode count badge
                        val episodesCount = episodesByDay[date]?.size ?: 0
                        if (episodesCount > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .background(
                                        if (isSelected) Color.White else colors.acc,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = episodesCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) colors.acc else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Episodes for selected day
        val selectedDate = currentWeekDates.getOrNull(selectedDayIndex)
        val selectedDayEpisodes = selectedDate?.let { episodesByDay[it] } ?: emptyList()

        if (isLoading) {
            NaghmaLoading(message = "جاري تحميل الجدول...")
        } else if (selectedDayEpisodes.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.weight(1f),
                message = "لا توجد حلقات هذا اليوم\nجرّب يوماً آخر أو أسبوعاً آخر"
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(selectedDayEpisodes) { episode ->
                    ScheduleEpisodeItem(
                        episode = episode,
                        timezone = timezone,
                        onClick = { onAnimeClick(episode.animeId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleEpisodeItem(
    episode: EpisodeEntity,
    timezone: String,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    // Note: In a real app, we'd fetch the AnimeEntity for the cover image and title
    // For now, we'll use placeholder values based on animeId
    
    NaghmaCard(
        modifier = Modifier
            .fillMaxWidth()
            .tapClickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Episode number badge
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(colors.acc, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "حلقة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = episode.episodeNumber.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "أنمي #${episode.animeId}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                episode.title?.let { title ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Air time
                episode.airDate?.let { airDate ->
                    val zonedDateTime = java.time.Instant.ofEpochMilli(airDate)
                        .atZone(ZoneId.of(timezone))
                    
                    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale("ar"))
                    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ar"))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = colors.mute,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${zonedDateTime.format(timeFormatter)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mute,
                            fontSize = 12.sp
                        )
                    }
                    
                    Text(
                        text = zonedDateTime.format(dateFormatter),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mute,
                        fontSize = 11.sp
                    )
                }
                
                // Status badge (confirmed vs expected)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (episode.isAired) {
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
                    } else if (episode.isConfirmed) {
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
                    } else {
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
    }
}

