package com.flowkey.app.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.flowkey.app.R
import com.flowkey.app.data.AppDatabase
import com.flowkey.app.ui.chat.ChatActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class PriorityWidget : AppWidgetProvider() {

    @Inject lateinit var db: AppDatabase

    override fun onUpdate(ctx: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        CoroutineScope(Dispatchers.IO).launch {
            val top3 = db.agentEventDao().getTopByUrgency(3)
            withContext(Dispatchers.Main) {
                for (id in widgetIds) {
                    val views = RemoteViews(ctx.packageName, R.layout.widget_priority)

                    val chatPi = PendingIntent.getActivity(
                        ctx, 0,
                        Intent(ctx, ChatActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )

                    views.setTextViewText(R.id.priority_1, top3.getOrNull(0)?.title ?: "No tasks pending")
                    views.setTextViewText(R.id.priority_2, top3.getOrNull(1)?.title ?: "")
                    views.setTextViewText(R.id.priority_3, top3.getOrNull(2)?.title ?: "")
                    views.setOnClickPendingIntent(R.id.priority_1, chatPi)
                    views.setOnClickPendingIntent(R.id.priority_2, chatPi)
                    views.setOnClickPendingIntent(R.id.priority_3, chatPi)

                    manager.updateAppWidget(id, views)
                }
            }
        }
    }
}
