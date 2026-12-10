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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.ui.components.IosChip
import com.f0uri.animeradar.ui.components.IosCtaButton
import com.f0uri.animeradar.ui.components.IosIconButton
import com.f0uri.animeradar.ui.components.glassyPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.f0uri.animeradar.ui.theme.IosFonts
import com.f0uri.animeradar.ui.theme.naghmaColors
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
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(width = 38.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
            )
        }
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = IosFonts,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IosIconButton(onClick = onDismiss) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            FilterLabel("النوع")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FILTER_GENRES.forEach { (label, value) ->
                    IosChip(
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
                IosChip(
                    text = "الكل",
                    selected = selectedSeason == null,
                    onClick = { selectedSeason = null }
                )
                FILTER_SEASONS.forEach { (label, value) ->
                    IosChip(
                        text = label,
                        selected = selectedSeason == value,
                        onClick = { selectedSeason = value }
                    )
                }
            }

            FilterLabel("السنة")
            PillField(
                value = yearText,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) yearText = input
                },
                placeholder = "مثال: ${LocalDate.now().year}",
                keyboardType = KeyboardType.Number
            )

            FilterLabel("الاستوديو")
            PillField(
                value = studioText,
                onValueChange = { studioText = it },
                placeholder = "مثال: MAPPA",
                keyboardType = KeyboardType.Text
            )
            Text(
                text = "عند كتابة استوديو، تُعرض أنمياته فقط",
                color = colors.mute,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )

            // Apply: the reference red pill CTA (58dp)
            IosCtaButton(
                text = "عرض النتائج",
                enabled = true,
                onClick = {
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
                modifier = Modifier.padding(top = 18.dp)
            )

            // "ماذا أشاهد؟" — secondary pill in the CTA's disabled look
            val surpriseInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(58.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        CircleShape
                    )
                    .glassyPress(CircleShape, surpriseInteraction) {
                        onSurprise()
                        onDismiss()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ماذا أشاهد؟",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    fontFamily = IosFonts
                )
            }

            val clearInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .glassyPress(RoundedCornerShape(8.dp), clearInteraction) {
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
                    fontFamily = IosFonts,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

/** The reference's 48dp pill input: fill background, 17sp text. */
@Composable
private fun PillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 17.sp,
                fontFamily = IosFonts
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 17.sp,
                        fontFamily = IosFonts
                    )
                }
                inner()
            }
        )
    }
}

@Composable
private fun FilterLabel(text: String) {
    Text(
        text = text,
        fontSize = 17.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = IosFonts,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp)
    )
}
