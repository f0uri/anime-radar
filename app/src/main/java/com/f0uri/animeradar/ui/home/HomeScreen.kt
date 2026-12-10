package com.f0uri.animeradar.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.ui.common.GroupedAnimeRow
import com.f0uri.animeradar.ui.common.PosterCard
import com.f0uri.animeradar.ui.common.ScreenHeader
import com.f0uri.animeradar.ui.common.SectionTitle
import com.f0uri.animeradar.ui.common.formatLabel
import com.f0uri.animeradar.ui.common.statusLabel
import com.f0uri.animeradar.ui.common.timeUntilText
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    onAnimeClick: (Int) -> Unit
) {
    val trending by viewModel.trending.collectAsState()
    val upcoming by viewModel.upcoming.collectAsState()
    val topScored by viewModel.topScored.collectAsState()
    val oldAnime by viewModel.oldAnime.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val followedIds by viewModel.followedIds.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val filterResults by viewModel.filterResults.collectAsState()
    val isFiltering by viewModel.isFiltering.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    val colors = naghmaColors()
    val isSearchMode = searchQuery.isNotBlank()

    Column(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(top = 30.dp, bottom = 140.dp)
    ) {
        // Header: title 34sp + 44dp circular theme toggle (HTML .top / .tg)
        item {
            ScreenHeader(
                title = "الأنمي",
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onSettingsClick = onSettingsClick
            )
        }

        // Search pill: 48dp, fill bg, radius 999 (HTML .srch) + filter button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(999.dp),
                color = colors.fill
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "بحث",
                        tint = colors.mute,
                        modifier = Modifier.size(20.dp)
                    )
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "ابحث عن أنمي",
                                color = colors.mute,
                                fontSize = 17.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = colors.ink,
                            unfocusedTextColor = colors.ink,
                            cursorColor = colors.acc
                        ),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge
                    )
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .tapClickable { viewModel.clearSearch() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "مسح",
                                tint = colors.mute,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.fill, RoundedCornerShape(50.dp))
                    .tapClickable { showFilterSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "تصفية",
                    tint = if (filter != null) colors.acc else colors.ink,
                    modifier = Modifier.size(24.dp)
                )
            }
            }
        }

        if (isSearchMode) {
            // Search results (HTML #res): grouped list rows
            when {
                isSearching -> {
                    item { LoadingBlock() }
                }
                searchResults.isEmpty() -> {
                    item {
                        Text(
                            text = "لا توجد نتائج",
                            color = colors.mute,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 56.dp, horizontal = 20.dp)
                        )
                    }
                }
                else -> {
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                    item {
                        NaghmaCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column {
                                searchResults.forEachIndexed { index, anime ->
                                    GroupedAnimeRow(
                                        anime = anime,
                                        subtitle1 = rowSubtitle1(anime),
                                        subtitle2 = rowSubtitle2(anime),
                                        followed = followedIds.contains(anime.id),
                                        isFirst = index == 0,
                                        onToggleFollow = { viewModel.toggleFollow(anime) },
                                        onClick = { onAnimeClick(anime.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (filter != null) {
            // Filter results: grouped list rows (same layout as search)
            when {
                isFiltering -> {
                    item { LoadingBlock() }
                }
                filterResults.isEmpty() -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 56.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "لا توجد نتائج مطابقة للتصفية",
                                color = colors.mute,
                                fontSize = 17.sp,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = colors.fill,
                                modifier = Modifier.tapClickable { viewModel.clearFilter() }
                            ) {
                                Text(
                                    text = "مسح التصفية",
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.ink
                                )
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 16.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نتائج التصفية (${filterResults.size})",
                                color = colors.ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = colors.fill,
                                modifier = Modifier.tapClickable { viewModel.clearFilter() }
                            ) {
                                Text(
                                    text = "مسح التصفية",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.acc
                                )
                            }
                        }
                    }
                    item {
                        NaghmaCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column {
                                filterResults.forEachIndexed { index, anime ->
                                    GroupedAnimeRow(
                                        anime = anime,
                                        subtitle1 = rowSubtitle1(anime),
                                        subtitle2 = rowSubtitle2(anime),
                                        followed = followedIds.contains(anime.id),
                                        isFirst = index == 0,
                                        onToggleFollow = { viewModel.toggleFollow(anime) },
                                        onClick = { onAnimeClick(anime.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            when {
                isLoading -> {
                    item { LoadingBlock() }
                }
                error != null && trending.isEmpty() && upcoming.isEmpty() && topScored.isEmpty() && oldAnime.isEmpty() -> {
                    item {
                        ErrorBlock(
                            message = error ?: "تعذر الاتصال بالخادم",
                            onRetry = { viewModel.refresh() }
                        )
                    }
                }
                else -> {
                    // Section 1: يُعرض الآن (HTML sec + car)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle("يُعرض الآن")
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = trending,
                            onAnimeClick = onAnimeClick
                        )
                    }
                    // Section 2: قريبًا
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle("قريبًا")
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = upcoming,
                            onAnimeClick = onAnimeClick
                        )
                    }
                    // Section 3: الأعلى تقييمًا (HTML sec + list)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle("الأعلى تقييمًا")
                        }
                    }
                    item {
                        NaghmaCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column {
                                topScored.forEachIndexed { index, anime ->
                                    GroupedAnimeRow(
                                        anime = anime,
                                        subtitle1 = rowSubtitle1(anime),
                                        subtitle2 = rowSubtitle2(anime),
                                        followed = followedIds.contains(anime.id),
                                        isFirst = index == 0,
                                        onToggleFollow = { viewModel.toggleFollow(anime) },
                                        onClick = { onAnimeClick(anime.id) }
                                    )
                                }
                            }
                        }
                    }
                    // Section 4: الأنميات القديمة (finished, most popular)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle("الأنميات القديمة")
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = oldAnime,
                            onAnimeClick = onAnimeClick
                        )
                    }
                }
            }
        }
    }
    if (showFilterSheet) {
        FilterSheet(
            initialFilter = filter,
            onDismiss = { showFilterSheet = false },
            onApply = { viewModel.applyFilter(it) },
            onSurprise = { viewModel.surpriseMe(onAnimeClick) },
            onClear = { viewModel.clearFilter() }
        )
    }
    }
}

/** Horizontal poster carousel, 14dp gap, edge-to-edge bleed (HTML .car). */
@Composable
private fun PosterCarousel(
    animeList: List<AnimeEntity>,
    onAnimeClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        animeList.forEach { anime ->
            PosterCard(anime = anime, onClick = { onAnimeClick(anime.id) })
        }
    }
}

/** Row subtitle 1 (HTML row): "الحلقة N · بعد X" or the status label. */
private fun rowSubtitle1(anime: AnimeEntity): String {
    val ep = anime.nextAiringEpisode
    val at = anime.nextAiringAt
    return if (ep != null && at != null) {
        "الحلقة $ep ${timeUntilText(at)}"
    } else {
        statusLabel(anime.status)
    }
}

/** Row subtitle 2 (HTML row): format · year + score. */
private fun rowSubtitle2(anime: AnimeEntity): String {
    val label = formatLabel(anime)
    val score = anime.averageScore?.let { " · $it%" } ?: ""
    return label + score
}

@Composable
private fun LoadingBlock() {
    val colors = naghmaColors()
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

@Composable
private fun ErrorBlock(message: String, onRetry: () -> Unit) {
    val colors = naghmaColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 56.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "تعذر الاتصال بالخادم",
            color = colors.mute,
            fontSize = 17.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            color = colors.mute,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.fill,
            modifier = Modifier.tapClickable { onRetry() }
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
