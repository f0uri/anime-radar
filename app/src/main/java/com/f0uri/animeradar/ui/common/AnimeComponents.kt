package com.f0uri.animeradar.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable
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

// ===== Shared pieces (Claude HTML classes) =====

/** Screen header (HTML .top): 34sp title + 44dp circular buttons (theme toggle + settings gear). */
@Composable
fun ScreenHeader(
    title: String,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val colors = naghmaColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.fill, RoundedCornerShape(50.dp))
                    .tapClickable { onSettingsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Settings,
                    contentDescription = "الإعدادات",
                    tint = colors.ink,
                    modifier = Modifier.size(24.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.fill, RoundedCornerShape(50.dp))
                    .tapClickable { onThemeToggle() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDarkTheme) androidx.compose.material.icons.Icons.Filled.LightMode else androidx.compose.material.icons.Icons.Filled.DarkMode,
                    contentDescription = "تغيير المظهر",
                    tint = colors.ink,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/** Section title: 21sp bold, margin 26px 4px 12px (HTML .sec h2). */
@Composable
fun SectionTitle(text: String) {
    val colors = naghmaColors()
    Text(
        text = text,
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        color = colors.ink,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 26.dp, bottom = 12.dp)
    )
}

/** 40dp circle bell button, accent color, filled when followed (HTML .ib). */
@Composable
fun FollowBellButton(
    followed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = naghmaColors()
    Box(
        modifier = modifier
            .size(40.dp)
            .tapClickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (followed) Icons.Filled.Notifications else Icons.Outlined.Notifications,
            contentDescription = "متابعة",
            tint = colors.acc,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Poster cover image: 52x74, 12dp radius (HTML .th). */
@Composable
fun PosterThumb(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val colors = naghmaColors()
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(52.dp, 74.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.fill)
    )
}

/**
 * Poster card: 136dp wide, 2:3, 20dp radius, glass badge at the bottom,
 * title below (14sp medium, max 2 lines) — HTML .cd / .cv / .bg.
 */
@Composable
fun PosterCard(
    anime: AnimeEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = naghmaColors()
    Column(
        modifier = modifier
            .width(136.dp)
            .tapClickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .width(136.dp)
                .aspectRatio(2f / 3f)
                .shadow(12.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(colors.fill)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(anime.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = displayTitle(anime),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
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
            style = MaterialTheme.typography.titleSmall,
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
 * One grouped-list row: 52x74 thumb, title (max 2 lines), up to two 14sp mute
 * subtitle lines, 40dp bell button — HTML .rw with .th / .l / .ib.
 * [leading] is rendered before the thumb (used by the schedule time column).
 */
@Composable
fun GroupedAnimeRow(
    anime: AnimeEntity,
    subtitle1: String?,
    subtitle2: String?,
    followed: Boolean,
    isFirst: Boolean,
    dimmed: Boolean = false,
    leading: @Composable (() -> Unit)? = null,
    extraAction: @Composable (() -> Unit)? = null,
    onToggleFollow: () -> Unit,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.55f else 1f)
    ) {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(start = 16.dp)
                    .background(colors.sep)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tapClickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            leading?.invoke()
            PosterThumb(
                imageUrl = anime.coverImageUrl,
                contentDescription = displayTitle(anime)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = displayTitle(anime),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp
                )
                subtitle1?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                subtitle2?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mute,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            extraAction?.invoke()
            FollowBellButton(followed = followed, onToggle = onToggleFollow)
        }
    }
}
