package com.f0uri.animeradar.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.ui.common.GroupedAnimeRow
import com.f0uri.animeradar.ui.common.ScreenHeader
import com.f0uri.animeradar.ui.common.displayTitle
import com.f0uri.animeradar.ui.common.formatTimeHHmm
import com.f0uri.animeradar.ui.common.timeUntilText
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable
import com.f0uri.animeradar.util.CalendarHelper
import java.time.ZoneId

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    onAnimeClick: (Int) -> Unit
) {
    val days by viewModel.days.collectAsState()
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsState()
    val episodesByDay by viewModel.episodesByDay.collectAsState()
    val hasMoreByDay by viewModel.hasMoreByDay.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val followedIds by viewModel.followedIds.collectAsState()
    val timezone by viewModel.timezone.collectAsState()

    val colors = naghmaColors()
    val zone = ZoneId.of(timezone)
    val episodes = episodesByDay[selectedDayIndex].orEmpty()
    val hasMore = hasMoreByDay[selectedDayIndex] == true
    val nowMs = System.currentTimeMillis()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp, bottom = 140.dp)
    ) {
        ScreenHeader(
            title = "الجدول",
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            onSettingsClick = onSettingsClick
        )

        // Day strip: 58dp chips, 18dp radius (HTML .days / .dy)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEachIndexed { index, date ->
                val isSelected = index == selectedDayIndex
                Column(
                    modifier = Modifier
                        .width(58.dp)
                        .background(
                            if (isSelected) colors.acc else colors.fill,
                            RoundedCornerShape(18.dp)
                        )
                        .tapClickable { viewModel.selectDay(index) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (index == 0) "اليوم" else viewModel.getDayShortName(date),
                        fontSize = 12.sp,
                        color = if (isSelected) Color.White else colors.mute
                    )
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else colors.ink
                    )
                }
            }
        }

        when {
            isLoading && episodes.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = colors.acc, modifier = Modifier.size(32.dp))
                    Text(
                        text = "جارٍ التحميل…",
                        color = colors.mute,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
            error != null && episodes.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "تعذر الاتصال بالخادم",
                        color = colors.mute,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = error ?: "",
                        color = colors.mute,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.fill,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .tapClickable { viewModel.refresh() }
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
            episodes.isEmpty() -> {
                Text(
                    text = "لا توجد حلقات في هذا اليوم",
                    color = colors.mute,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 56.dp, horizontal = 20.dp)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp)
                ) {
                    item {
                        NaghmaCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                episodes.forEachIndexed { index, item ->
                                    val airingAtMs = item.airingAtSec * 1000L
                                    val aired = airingAtMs < nowMs
                                    GroupedAnimeRow(
                                        anime = item.anime,
                                        subtitle1 = "الحلقة ${item.episode} · " +
                                            if (aired) "تم العرض" else timeUntilText(airingAtMs),
                                        subtitle2 = null,
                                        followed = followedIds.contains(item.anime.id),
                                        isFirst = index == 0,
                                        dimmed = aired,
                                        leading = {
                                            Text(
                                                text = formatTimeHHmm(airingAtMs, zone),
                                                color = colors.mute,
                                                fontSize = 14.sp,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.widthIn(min = 44.dp)
                                            )
                                        },
                                        extraAction = {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .tapClickable {
                                                        CalendarHelper.addEpisodeToCalendar(
                                                            context,
                                                            displayTitle(item.anime),
                                                            item.episode,
                                                            airingAtMs,
                                                            item.anime.duration
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CalendarToday,
                                                    contentDescription = "إضافة إلى التقويم",
                                                    tint = colors.acc,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        },
                                        onToggleFollow = { viewModel.toggleFollow(item.anime) },
                                        onClick = { onAnimeClick(item.anime.id) }
                                    )
                                }
                            }
                        }
                    }
                    if (hasMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.fill,
                                    modifier = Modifier.tapClickable {
                                        viewModel.loadDay(selectedDayIndex, loadMore = true)
                                    }
                                ) {
                                    Text(
                                        text = "عرض المزيد",
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.ink
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
