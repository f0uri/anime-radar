package com.f0uri.animeradar.notification
import com.f0uri.animeradar.data.db.NotificationType

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.f0uri.animeradar.MainActivity
import com.f0uri.animeradar.data.db.NotificationEntity

class NotificationManager(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        // Episode released channel
        val episodeChannel = NotificationChannel(
            CHANNEL_EPISODE_RELEASED,
            "حلقات جديدة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات عند صدور حلقات جديدة"
            enableVibration(true)
            setShowBadge(true)
        }
        
        // Episode expected channel
        val expectedChannel = NotificationChannel(
            CHANNEL_EPISODE_EXPECTED,
            "حلقات متوقعة",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "إشعارات عن الحلقات المتوقعة قريباً"
            enableVibration(false)
            setShowBadge(true)
        }
        
        // Update channel
        val updateChannel = NotificationChannel(
            CHANNEL_APP_UPDATE,
            "تحديثات التطبيق",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "إشعارات بتحديثات التطبيق"
            setShowBadge(true)
        }
        
        notificationManager.createNotificationChannels(listOf(episodeChannel, expectedChannel, updateChannel))
    }

    fun showEpisodeNotification(notification: NotificationEntity) {
        val channelId = when (notification.type) {
            NotificationType.EPISODE_RELEASED -> CHANNEL_EPISODE_RELEASED
            NotificationType.EPISODE_EXPECTED -> CHANNEL_EPISODE_EXPECTED
            NotificationType.EPISODE_CONFIRMED -> CHANNEL_EPISODE_RELEASED
        }
        
        val title = when (notification.type) {
            NotificationType.EPISODE_RELEASED -> "حلقة جديدة صدرت!"
            NotificationType.EPISODE_EXPECTED -> "حلقة متوقعة قريباً"
            NotificationType.EPISODE_CONFIRMED -> "حلقة مؤكدة"
        }
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("anime_id", notification.animeId)
            putExtra("notification_id", notification.id)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notification.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
            .setPriority(when (notification.type) {
                NotificationType.EPISODE_RELEASED -> NotificationCompat.PRIORITY_HIGH
                else -> NotificationCompat.PRIORITY_DEFAULT
            })
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setShowWhen(true)
            .setWhen(notification.timestamp)
        
        // Use unique notification ID based on animeId and episode to prevent duplicates
        val notificationId = (notification.animeId * 1000 + notification.episodeNumber)
        
        notificationManager.notify(notificationId, builder.build())
    }

    fun showUpdateNotification(version: String, notes: String?) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_settings", true)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            9999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val builder = NotificationCompat.Builder(context, CHANNEL_APP_UPDATE)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("يتوفر تحديث جديد: $version")
            .setContentText(notes ?: "اضغط للتثبيت")
            .setStyle(NotificationCompat.BigTextStyle().bigText(notes ?: "اضغط لتثبيت التحديث الجديد"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
        
        notificationManager.notify(NOTIFICATION_UPDATE_ID, builder.build())
    }

    fun cancelNotification(animeId: Int, episodeNumber: Int) {
        val notificationId = (animeId * 1000 + episodeNumber)
        notificationManager.cancel(notificationId)
    }

    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }

    companion object {
        private const val CHANNEL_EPISODE_RELEASED = "episode_released"
        private const val CHANNEL_EPISODE_EXPECTED = "episode_expected"
        private const val CHANNEL_APP_UPDATE = "app_update"
        private const val NOTIFICATION_UPDATE_ID = 9999
    }
}
