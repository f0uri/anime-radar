package com.f0uri.animeradar.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.notification.notificationOffsetLabel
import com.f0uri.animeradar.ui.common.GroupedAnimeRow
import com.f0uri.animeradar.ui.common.ScreenHeader
import com.f0uri.animeradar.ui.common.SectionTitle
import com.f0uri.animeradar.ui.common.timeUntilText
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaSwitch
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.ui.theme.tapClickable

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsToggle: (Boolean) -> Unit,
    notificationOffsetMinutes: Int,
    onNotificationOffsetChange: (Int) -> Unit,
    onTestNotification: () -> Unit,
    onAnimeClick: (Int) -> Unit
) {
    val followedAnime by viewModel.followedAnime.collectAsState()

    val colors = naghmaColors()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 30.dp, bottom = 140.dp)
    ) {
        item {
            ScreenHeader(
                title = "متابعاتي",
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onSettingsClick = onSettingsClick
            )
        }

        // Notification settings group (HTML #v2 .grp)
        item {
            NaghmaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إشعارات الحلقات الجديدة",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink,
                                fontWeight = FontWeight.Medium,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "تنبيه فور عرض الحلقة",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mute,
                                fontSize = 14.sp
                            )
                        }
                        NaghmaSwitch(
                            checked = notificationsEnabled,
                            onCheckedChange = onNotificationsToggle
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .padding(start = 16.dp)
                            .background(colors.sep)
                    )
                    // Notification timing: tap cycles عند البث / قبل 10 دقائق / قبل 30 دقيقة
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tapClickable {
                                onNotificationOffsetChange(
                                    when (notificationOffsetMinutes) {
                                        0 -> 10
                                        10 -> 30
                                        else -> 0
                                    }
                                )
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "وقت التنبيه",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink,
                                fontWeight = FontWeight.Medium,
                                fontSize = 17.sp
                            )
                            Text(
                                text = notificationOffsetLabel(notificationOffsetMinutes),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mute,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .padding(start = 16.dp)
                            .background(colors.sep)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tapClickable { onTestNotification() }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إرسال إشعار تجريبي",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink,
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionTitle("أنميات أتابعها")
            }
        }

        if (followedAnime.isEmpty()) {
            item {
                Text(
                    text = "لا توجد متابعات بعد.\nاضغط على الجرس بجانب أي أنمي لتصلك إشعارات حلقاته.",
                    color = colors.mute,
                    fontSize = 17.sp,
                    lineHeight = 30.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 56.dp, horizontal = 20.dp)
                )
            }
        } else {
            item {
                NaghmaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        followedAnime.forEachIndexed { index, anime ->
                            val ep = anime.nextAiringEpisode
                            val at = anime.nextAiringAt
                            GroupedAnimeRow(
                                anime = anime,
                                subtitle1 = if (ep != null && at != null) {
                                    "الحلقة $ep ${timeUntilText(at)}"
                                } else {
                                    "لا توجد حلقة قادمة"
                                },
                                subtitle2 = null,
                                followed = true,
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
}
