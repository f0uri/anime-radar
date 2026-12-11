package com.f0uri.animeradar.ui.home

import android.content.Context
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.ui.components.IosChip
import com.f0uri.animeradar.ui.components.IosIconButton
import com.f0uri.animeradar.ui.common.GroupedAnimeRow
import com.f0uri.animeradar.ui.common.PosterCard
import com.f0uri.animeradar.ui.common.ScreenHeader
import com.f0uri.animeradar.ui.common.SectionTitle
import com.f0uri.animeradar.ui.common.formatLabel
import com.f0uri.animeradar.ui.common.statusLabel
import com.f0uri.animeradar.ui.common.timeUntilText
import com.f0uri.animeradar.ui.theme.IosColors
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable
import androidx.compose.ui.res.stringResource
import com.f0uri.animeradar.R

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    onAnimeClick: (Int) -> Unit,
    onBrowseClick: () -> Unit,
    updateVersion: String? = null,
    onUpdateClick: () -> Unit = {}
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
    val context = LocalContext.current
    val isSearchMode = searchQuery.isNotBlank()

    Column(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(top = 30.dp, bottom = 140.dp)
    ) {
        // Header: title 34sp + gear + theme toggle (reference .top / .tg)
        item {
            ScreenHeader(
                title = stringResource(R.string.tab_anime),
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onSettingsClick = onSettingsClick
            )
        }

        // Update banner: shown as soon as the silent check finds a newer
        // release, so nobody has to discover updates in Settings.
        if (updateVersion != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(IosColors.On)
                        .tapClickable { onUpdateClick() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.update_available_banner, updateVersion),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.install_tap_hint),
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp
                        )
                    }
                    IosChip(
                        text = stringResource(R.string.install),
                        selected = false,
                        onClick = onUpdateClick
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Search pill: 48dp, fill bg, circle (reference HistoryScreen .srch)
        // + filter button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.search),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.weight(1f),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 17.sp,
                        fontFamily = com.f0uri.animeradar.ui.theme.IosFonts
                    ),
                    singleLine = true,
                    decorationBox = { inner ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontSize = 17.sp,
                                fontFamily = com.f0uri.animeradar.ui.theme.IosFonts
                            )
                        }
                        inner()
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    IosIconButton(onClick = { viewModel.clearSearch() }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            IosIconButton(onClick = { showFilterSheet = true }) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = stringResource(R.string.filter),
                        tint = if (filter != null) colors.acc
                            else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            }
        }

        if (isSearchMode) {
            // Search results (HTML #res): grouped list rows, shown only
            // while a search is active
            when {
                isSearching -> {
                    item { LoadingBlock() }
                }
                searchResults.isEmpty() -> {
                    item {
                        Text(
                            text = stringResource(R.string.no_results),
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
                    items(searchResults, key = { it.id }) { anime ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                            GroupedAnimeRow(
                                anime = anime,
                                subtitle1 = rowSubtitle1(context, anime),
                                subtitle2 = rowSubtitle2(context, anime),
                                followed = followedIds.contains(anime.id),
                                onToggleFollow = { viewModel.toggleFollow(anime) },
                                onClick = { onAnimeClick(anime.id) }
                            )
                        }
                    }
                }
            }
        } else if (filter != null) {
            // Filter results: same standalone rows as search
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
                                text = stringResource(R.string.no_filter_results),
                                color = colors.mute,
                                fontSize = 17.sp,
                                textAlign = TextAlign.Center
                            )
                            IosChip(
                                text = stringResource(R.string.clear_filter),
                                selected = false,
                                onClick = { viewModel.clearFilter() }
                            )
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
                                text = stringResource(R.string.filter_results_title, filterResults.size),
                                color = colors.ink,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 21.sp
                            )
                            IosChip(
                                text = stringResource(R.string.clear_filter),
                                selected = false,
                                onClick = { viewModel.clearFilter() }
                            )
                        }
                    }
                    items(filterResults, key = { it.id }) { anime ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                            GroupedAnimeRow(
                                anime = anime,
                                subtitle1 = rowSubtitle1(context, anime),
                                subtitle2 = rowSubtitle2(context, anime),
                                followed = followedIds.contains(anime.id),
                                onToggleFollow = { viewModel.toggleFollow(anime) },
                                onClick = { onAnimeClick(anime.id) }
                            )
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
                            onRetry = { viewModel.refresh() }
                        )
                    }
                }
                else -> {
                    // Section 1: يُعرض الآن (HTML sec + car)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle(stringResource(R.string.section_now))
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = trending,
                            onAnimeClick = onAnimeClick,
                            onLoadMore = { viewModel.loadMoreTrending() }
                        )
                    }
                    // Section 2: قريبًا
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle(stringResource(R.string.section_soon))
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = upcoming,
                            onAnimeClick = onAnimeClick,
                            onLoadMore = { viewModel.loadMoreUpcoming() }
                        )
                    }
                    // Section 3: الأعلى تقييمًا (HTML sec + list)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle(stringResource(R.string.section_top))
                        }
                    }
                    items(topScored, key = { it.id }) { anime ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                            GroupedAnimeRow(
                                anime = anime,
                                subtitle1 = rowSubtitle1(context, anime),
                                subtitle2 = rowSubtitle2(context, anime),
                                followed = followedIds.contains(anime.id),
                                onToggleFollow = { viewModel.toggleFollow(anime) },
                                onClick = { onAnimeClick(anime.id) }
                            )
                        }
                    }
                    // Unlimited top-scored: reaching this sentinel loads
                    // the next page automatically.
                    if (topScored.isNotEmpty()) {
                        item {
                            LaunchedEffect(topScored.size) {
                                viewModel.loadMoreTopScored()
                            }
                        }
                    }
                    // Section 4: الأنميات القديمة (finished, most popular)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SectionTitle(stringResource(R.string.section_old))
                        }
                    }
                    item {
                        PosterCarousel(
                            animeList = oldAnime,
                            onAnimeClick = onAnimeClick,
                            onLoadMore = { viewModel.loadMoreOldAnime() }
                        )
                    }
                    // Browse all: entry to the huge library + seasons.
                    item {
                        BrowseAllRow(onClick = onBrowseClick)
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

/** Entry to the huge library: full-width card at the end of Home. */
@Composable
private fun BrowseAllRow(onClick: () -> Unit) {
    val colors = naghmaColors()
    NaghmaCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .tapClickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.browse_all_title),
                    color = colors.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
                Text(
                    text = stringResource(R.string.browse_all_subtitle),
                    color = colors.mute,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            IosChip(
                text = stringResource(R.string.view_all),
                selected = false,
                onClick = onClick
            )
        }
    }
}

/** Horizontal poster carousel, 14dp gap, edge-to-edge bleed (HTML .car).
 *  LazyRow so only visible posters compose (smooth scroll + fast start).
 *  Unlimited: nearing the end loads the next page automatically. */
@Composable
private fun PosterCarousel(
    animeList: List<AnimeEntity>,
    onAnimeClick: (Int) -> Unit,
    onLoadMore: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState, animeList.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisible ->
                if (lastVisible != null && animeList.isNotEmpty() &&
                    lastVisible >= animeList.size - 5
                ) {
                    onLoadMore()
                }
            }
    }
    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(animeList, key = { it.id }) { anime ->
            PosterCard(anime = anime, onClick = { onAnimeClick(anime.id) })
        }
    }
}

/** Row subtitle 1: "الحلقة N · بعد X" / "Episode N · in X", or the status label. */
private fun rowSubtitle1(context: Context, anime: AnimeEntity): String {
    val ep = anime.nextAiringEpisode
    val at = anime.nextAiringAt
    return if (ep != null && at != null) {
        context.getString(R.string.episode_and_time, ep, timeUntilText(context, at))
    } else {
        statusLabel(context, anime.status)
    }
}

/** Row subtitle 2 (HTML row): format · year + score. */
private fun rowSubtitle2(context: Context, anime: AnimeEntity): String {
    val label = formatLabel(context, anime)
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
        Text(text = stringResource(R.string.loading_dots), color = colors.mute, fontSize = 17.sp)
    }
}

@Composable
private fun ErrorBlock(onRetry: () -> Unit) {
    val colors = naghmaColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 56.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.connection_error),
            color = colors.mute,
            fontSize = 17.sp,
            textAlign = TextAlign.Center
        )
        IosChip(
            text = stringResource(R.string.retry),
            selected = false,
            onClick = onRetry
        )
    }
}
