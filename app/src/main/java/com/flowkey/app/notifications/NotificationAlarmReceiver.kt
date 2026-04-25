package com.flowkey.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.flowkey.app.data.dao.AgentEventDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class NotificationAlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var eventDao: AgentEventDao
    @Inject lateinit var notifier: ProactiveNotifier

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        if (eventId < 0) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val event = eventDao.getById(eventId) ?: return@launch
                notifier.fireNow(event, eventId.toInt())
            } finally {
                pending.finish()
            }
        }
    }
}
