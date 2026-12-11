package com.f0uri.animeradar.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f0uri.animeradar.data.db.AnimeEntity
import com.f0uri.animeradar.ui.components.CoverArt
import com.f0uri.animeradar.ui.components.IosIconButton
import com.f0uri.animeradar.ui.components.IosSectionHeader
import com.f0uri.animeradar.ui.components.glassyPress
import com.f0uri.animeradar.ui.theme.hueGradient
import com.f0uri.animeradar.ui.theme.naghmaColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// ===== Labels (Claude HTML: ST / FM / ttl) =====

/** Display title: English first, Romaji fallback (HTML ttl). */
fun displayTitle(anime: AnimeEntity): String =
    anime.titleEnglish?.takeIf { it.isNotBlank() } ?: anime.titleRomaji

fun statusLabel(status: String?): String = when (status) {
    "RELEASING" -> "يُعرض الآن"
    "FINISHED" -> "مكتمل"
    "NOT_YET_RELEASED" -> "قريبًا"
    "CANCELLED" -> "ملغى"
    "HIATUS" -> "متوقف مؤقتًا"
    else -> ""
}

fun formatLabel(anime: AnimeEntity): String {
    val format = when (anime.format) {
        "TV" -> "مسلسل"
        "TV_SHORT" -> "قصير"
        "MOVIE" -> "فيلم"
        "OVA" -> "OVA"
        "ONA" -> "ONA"
        "SPECIAL" -> "خاص"
        "MUSIC" -> "موسيقى"
        else -> ""
    }
    return format + (anime.seasonYear?.let { " · $it" } ?: "")
}

// ===== Time (Claude HTML: left / hm / fd) =====

/** "بعد 2 يوم 3 س" / "بعد 5 س 10 د" / "بعد 30 د" / "الآن" (HTML left). */
fun timeUntilText(airingAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val s = (airingAtMs - nowMs) / 1000
    if (s <= 0) return "الآن"
    val d = s / 86400
    val h = (s % 86400) / 3600
    val m = (s % 3600) / 60
    return "بعد " + when {
        d > 0 -> "$d يوم" + if (h > 0) " $h س" else ""
        h > 0 -> "$h س" + if (m > 0) " $m د" else ""
        else -> "${maxOf(1, m)} د"
    }
}

/** "21:30" (HTML hm, en-GB 24h). */
fun formatTimeHHmm(airingAtMs: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale("en-GB"))
    return Instant.ofEpochMilli(airingAtMs).atZone(zone).format(formatter)
}

private val arabicLatnLocale: Locale =
    Locale.Builder().setLanguage("ar").setExtension('u', "nu-latn").build()

/** "الثلاثاء، 15 ديسمبر، 21:30" (HTML fd, ar-u-nu-latn). */
fun formatFullDate(airingAtMs: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE، d MMMM، HH:mm", arabicLatnLocale)
    return Instant.ofEpochMilli(airingAtMs).atZone(zone).format(formatter)
}

/** Poster badge: "الحلقة N · بعد X" or the status label (HTML card). */
fun nextEpisodeBadge(anime: AnimeEntity): String {
    val ep = anime.nextAiringEpisode
    val at = anime.nextAiringAt
    return if (ep != null && at != null) {
        "الحلقة $ep · ${timeUntilText(at)}"
    } else {
        statusLabel(anime.status).ifEmpty { formatLabel(anime) }
    }
}

// ===== Shared pieces (Naghma design reference) =====

/**
 * Screen header (reference MainScreen .top): 34sp SemiBold title + the
 * 44dp circular settings gear next to the 44dp theme toggle.
 */
@Composable
fun ScreenHeader(
    title: String,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Settings gear (44dp circle, fill background)
            IosIconButton(onClick = onSettingsClick) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "الإعدادات",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            // Theme toggle (44dp circle, fill background)
            IosIconButton(onClick = onThemeToggle) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.WbSunny
                            else Icons.Filled.DarkMode,
                        contentDescription = "تغيير المظهر",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/** Section title — the reference IosSectionHeader (13sp muted). */
@Composable
fun SectionTitle(text: String) {
    IosSectionHeader(text = text)
}

/** 40dp circle bell button, accent color, filled when followed (HTML .ib). */
@Composable
fun FollowBellButton(
    followed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = naghmaColors()
    Box(modifier = modifier.size(40.dp), contentAlignment = Alignment.Center) {
        IosIconButton(onClick = onToggle) {
            Icon(
                imageVector = if (followed) Icons.Filled.NotificationsActive
                    else Icons.Filled.Notifications,
                contentDescription = "متابعة",
                tint = colors.acc,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Poster card: 136dp wide, 2:3, 14dp corners (CoverArt's corner), hue
 * gradient while the image loads, glass badge at the bottom, title below
 * (14sp medium, max 2 lines).
 */
@Composable
fun PosterCard(
    anime: AnimeEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = naghmaColors()
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Column(
        modifier = modifier
            .width(136.dp)
            .glassyPress(RoundedCornerShape(14.dp), interaction) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .width(136.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(hueGradient(displayTitle(anime)))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(anime.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = displayTitle(anime),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
            )
            // Glass badge (HTML .bg): rgba(0,0,0,.45), white 11sp, centered
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                    .background(Color(0x73000000), RoundedCornerShape(12.dp))
                    .padding(vertical = 5.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nextEpisodeBadge(anime),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        Text(
            text = displayTitle(anime),
            color = colors.ink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/**
 * One grouped-list row, styled like the reference HistoryScreen row:
 * standalone 18dp card, 56dp CoverArt, 17sp Medium title, 14sp muted
 * subtitles, actions grouped in equal 40dp targets — plus the app's
 * follow bell, calendar action and optional schedule-time column.
 */
@Composable
fun GroupedAnimeRow(
    anime: AnimeEntity,
    subtitle1: String?,
    subtitle2: String?,
    followed: Boolean,
    dimmed: Boolean = false,
    leading: @Composable (() -> Unit)? = null,
    extraAction: @Composable (() -> Unit)? = null,
    onToggleFollow: () -> Unit,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .glassyPress(RoundedCornerShape(18.dp), interaction) { onClick() }
            .alpha(if (dimmed) 0.55f else 1f)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        leading?.invoke()
        CoverArt(
            title = displayTitle(anime),
            thumbnailUrl = anime.coverImageUrl ?: "",
            size = 56.dp
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = displayTitle(anime),
                color = colors.ink,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            subtitle1?.let {
                Text(
                    text = it,
                    color = colors.mute,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            subtitle2?.let {
                Text(
                    text = it,
                    color = colors.mute,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        // The actions sit in one aligned group: equal 40dp targets,
        // equal gaps, vertically centred.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            extraAction?.invoke()
            FollowBellButton(followed = followed, onToggle = onToggleFollow)
        }
    }
}
