package com.flowkey.app.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.flowkey.app.R
import com.flowkey.app.data.dao.AgentEventDao
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventStatus
import com.flowkey.app.ui.chat.ChatActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

const val CHANNEL_ID = "flowkey_agent"
const val EXTRA_EVENT_ID = "event_id"
const val ACTION_DONE = "com.flowkey.ACTION_DONE"

@Singleton
class ProactiveNotifier @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val eventDao: AgentEventDao,
) {
    private val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    init {
        createChannel()
    }

    fun schedule(event: AgentEvent, savedId: Long) {
        val dueAt = event.dueAt ?: return
        val intent = buildNotificationIntent(savedId)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, intent)
    }

    fun fireNow(event: AgentEvent, notificationId: Int) {
        val chatIntent = Intent(ctx, ChatActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_EVENT_ID, event.id)
        }
        val contentPi = PendingIntent.getActivity(ctx, notificationId, chatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val doneIntent = Intent(ctx, NotificationActionReceiver::class.java).apply {
            action = ACTION_DONE
            putExtra(EXTRA_EVENT_ID, event.id)
        }
        val donePi = PendingIntent.getBroadcast(ctx, notificationId + 10000, doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(event.title)
            .setContentText(event.body.ifBlank { "Tap to view context" })
            .setContentIntent(contentPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Done", donePi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSilent(true)
            .build()

        nm.notify(notificationId, notification)
    }

    private fun buildNotificationIntent(eventId: Long): PendingIntent {
        val intent = Intent(ctx, NotificationAlarmReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, eventId)
        }
        return PendingIntent.getBroadcast(ctx, eventId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, "FlowKey Agent",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Proactive reminders and task alerts from FlowKey"
            enableVibration(false)
            setSound(null, null)
        }
        nm.createNotificationChannel(channel)
    }
}
