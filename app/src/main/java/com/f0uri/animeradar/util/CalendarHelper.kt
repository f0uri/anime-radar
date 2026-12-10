package com.f0uri.animeradar.util

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import java.util.TimeZone

/**
 * Adds an episode airing to the phone calendar via the system new-event
 * screen (ACTION_INSERT — no calendar permission needed).
 */
object CalendarHelper {

    fun addEpisodeToCalendar(
        context: Context,
        title: String,
        episode: Int,
        airingAtMs: Long,
        durationMinutes: Int?
    ) {
        val endMs = airingAtMs + (durationMinutes ?: 30) * 60_000L
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "$title — الحلقة $episode")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, airingAtMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
            putExtra(CalendarContract.Events.DESCRIPTION, "الحلقة $episode من $title")
            putExtra(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
