package com.f0uri.animeradar.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable
import java.time.LocalDate

/** Arabic label -> AniList genre value. */
val FILTER_GENRES = listOf(
    "أكشن" to "Action",
    "مغامرات" to "Adventure",
    "كوميديا" to "Comedy",
    "دراما" to "Drama",
    "خيال" to "Fantasy",
    "رعب" to "Horror",
    "غموض" to "Mystery",
    "رومانسي" to "Romance",
    "خيال علمي" to "Sci-Fi",
    "شريحة من الحياة" to "Slice of Life",
    "رياضة" to "Sports",
    "إثارة" to "Thriller",
    "خارق للطبيعة" to "Supernatural",
    "نفسي" to "Psychological",
    "تاريخي" to "Historical",
    "موسيقى" to "Music",
    "ميكا" to "Mecha",
    "مدرسي" to "School"
)

val FILTER_SEASONS = listOf(
    "شتاء" to "WINTER",
    "ربيع" to "SPRING",
    "صيف" to "SUMMER",
    "خريف" to "FALL"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    initialFilter: AnimeFilter?,
    onDismiss: () -> Unit,
    onApply: (AnimeFilter) -> Unit,
    onSurprise: () -> Unit,
    onClear: () -> Unit
) {
    val colors = naghmaColors()
    var selectedGenres by remember { mutableStateOf(initialFilter?.genres ?: emptySet()) }
    var selectedSeason by remember { mutableStateOf(initialFilter?.season) }
    var yearText by remember { mutableStateOf(initialFilter?.seasonYear?.toString() ?: "") }
    var studioText by remember { mutableStateOf(initialFilter?.studio ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تصفية متقدمة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(colors.fill, RoundedCornerShape(50.dp))
                        .tapClickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق",
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            FilterLabel("النوع")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FILTER_GENRES.forEach { (label, value) ->
                    FilterChip(
                        text = label,
                        selected = selectedGenres.contains(value),
                        onClick = {
                            selectedGenres = if (selectedGenres.contains(value)) {
                                selectedGenres - value
                            } else {
                                selectedGenres + value
                            }
                        }
                    )
                }
            }

            FilterLabel("الموسم")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    text = "الكل",
                    selected = selectedSeason == null,
                    onClick = { selectedSeason = null }
                )
                FILTER_SEASONS.forEach { (label, value) ->
                    FilterChip(
                        text = label,
                        selected = selectedSeason == value,
                        onClick = { selectedSeason = value }
                    )
                }
            }

            FilterLabel("السنة")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.fill
            ) {
                TextField(
                    value = yearText,
                    onValueChange = { input ->
                        if (input.length <= 4 && input.all { it.isDigit() }) yearText = input
                    },
                    placeholder = {
                        Text(text = "مثال: ${LocalDate.now().year}", color = colors.mute, fontSize = 17.sp)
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FilterLabel("الاستوديو")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.fill
            ) {
                TextField(
                    value = studioText,
                    onValueChange = { studioText = it },
                    placeholder = {
                        Text(text = "مثال: MAPPA", color = colors.mute, fontSize = 17.sp)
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
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = "عند كتابة استوديو، تُعرض أنمياته فقط",
                color = colors.mute,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )

            // Apply: full-width 56dp purple pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .height(56.dp)
                    .tapClickable {
                        onApply(
                            AnimeFilter(
                                genres = selectedGenres,
                                season = selectedSeason,
                                seasonYear = yearText.toIntOrNull(),
                                studio = studioText.trim()
                            )
                        )
                        onDismiss()
                    },
                shape = RoundedCornerShape(999.dp),
                color = colors.acc,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "عرض النتائج",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            // "ماذا أشاهد؟": random pick from the popular pages
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(56.dp)
                    .tapClickable {
                        onSurprise()
                        onDismiss()
                    },
                shape = RoundedCornerShape(999.dp),
                color = colors.fill
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ماذا أشاهد؟",
                        color = colors.acc,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .tapClickable {
                        onClear()
                        onDismiss()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "مسح التصفية",
                    color = colors.mute,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterLabel(text: String) {
    val colors = naghmaColors()
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = colors.ink,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp)
    )
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = naghmaColors()
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.acc else colors.fill,
        modifier = Modifier.tapClickable { onClick() }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else colors.ink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}
