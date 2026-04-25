package com.flowkey.app.context

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class CalendarEvent(
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val location: String = "",
)

@Singleton
class CalendarReader @Inject constructor(
    @ApplicationContext private val ctx: Context,
) {
    fun getUpcomingEvents(withinHours: Int = 24): List<CalendarEvent> {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR)
            != PackageManager.PERMISSION_GRANTED) return emptyList()

        val now = System.currentTimeMillis()
        val end = now + TimeUnit.HOURS.toMillis(withinHours.toLong())
        val events = mutableListOf<CalendarEvent>()

        val uri = CalendarContract.Events.CONTENT_URI
        val projection = arrayOf(
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.EVENT_LOCATION,
        )
        val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ?"
        val selectionArgs = arrayOf(now.toString(), end.toString())

        ctx.contentResolver.query(uri, projection, selection, selectionArgs, CalendarContract.Events.DTSTART)
            ?.use { cursor ->
                while (cursor.moveToNext()) {
                    events.add(
                        CalendarEvent(
                            title = cursor.getString(0) ?: "",
                            startMs = cursor.getLong(1),
                            endMs = cursor.getLong(2),
                            location = cursor.getString(3) ?: "",
                        )
                    )
                }
            }

        return events
    }
}
