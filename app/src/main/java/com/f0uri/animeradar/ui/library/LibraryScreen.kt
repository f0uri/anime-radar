package com.f0uri.animeradar.ui.library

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.f0uri.animeradar.data.db.WatchStatus
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaChip
import com.f0uri.animeradar.ui.theme.NaghmaEmptyState
import com.f0uri.animeradar.ui.theme.NaghmaLoading
import com.f0uri.animeradar.ui.theme.naghmaColors
import androidx.compose.ui.platform.LocalContext

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onAnimeClick: (Int) -> Unit
) {
    val animeList by viewModel.animeList.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    val colors = naghmaColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 100.dp)
    ) {
        // Title - 34sp as in Naghma design
        Text(
            text = "أنمياتي",
            style = MaterialTheme.typography.displayLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            modifier = Modifier.padding(top = 34.dp, bottom = 16.dp)
        )

        // Search bar - similar to Naghma .srch
        Surface(
            modifier = Modifier
                .fillMaxWidth()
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
                    imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                    contentDescription = "بحث",
                    tint = colors.mute,
                    modifier = Modifier.size(20.dp)
                )
                
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "ابحث في أنمياتك",
                            color = colors.mute,
                            fontSize = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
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
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                )
            }
        }

        // Filter chips - similar to Naghma .chip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            items(LibraryViewModel.FilterOption.entries) { option ->
                NaghmaChip(
                    text = option.label,
                    selected = selectedFilter == option,
                    onClick = { viewModel.setFilter(option) }
                )
            }
        }

        // Content
        if (isLoading) {
            NaghmaLoading(message = "جاري تحميل المكتبة...")
        } else if (animeList.isEmpty()) {
            NaghmaEmptyState(
                modifier = Modifier.weight(1f),
                message = if (searchQuery.isEmpty()) {
                    "لا توجد أنميات بعد\nأضف أنميات إلى قائمتك من صفحة البحث"
                } else {
                    "لا توجد نتائج مطابقة\nجرّب كلمات بحث أخرى"
                }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(animeList) { anime ->
                    AnimeLibraryItem(
                        anime = anime,
                        onClick = { onAnimeClick(anime.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimeLibraryItem(
    anime: AnimeEntity,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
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
            // Cover image - 56x56 (80px in Naghma is rounded 14px)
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
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = anime.titleRomaji,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 17.sp
                )
                
                anime.titleEnglish?.let { english ->
                    Text(
                        text = english,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Season badge
                    anime.season?.let { season ->
                        anime.seasonYear?.let { year ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.fill
                            ) {
                                Text(
                                    text = "$season $year",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mute,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    
                    // Status badge
                    anime.status?.let { status ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = getStatusColor(status, colors)
                        ) {
                            Text(
                                text = getStatusLabel(status),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                // Episode info
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    anime.nextAiringEpisode?.let { nextEp ->
                        Text(
                            text = "الحلقة القادمة: $nextEp",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.acc,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                    
                    anime.episodes?.let { total ->
                        Text(
                            text = "إجمالي $total حلقة",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mute,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            
            // Play button like in Naghma library
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.acc, RoundedCornerShape(50.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                    contentDescription = "عرض",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun getStatusColor(status: String, colors: com.f0uri.animeradar.ui.theme.NaghmaColors): Color {
    return when (status) {
        "RELEASING" -> colors.on // Green for airing
        "FINISHED" -> Color(0xFF007AFF) // Blue for finished
        "NOT_YET_RELEASED" -> Color(0xFFFF9500) // Orange for upcoming
        else -> colors.mute
    }
}

private fun getStatusLabel(status: String): String {
    return when (status) {
        "RELEASING" -> "يُبث الآن"
        "FINISHED" -> "مكتمل"
        "NOT_YET_RELEASED" -> "قادم"
        else -> status
    }
}

