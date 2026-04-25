package com.flowkey.app.services

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.flowkey.app.context.ContextAggregator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private val BLOCKED_PACKAGES = setOf(
    "com.android.systemui",
    "com.google.android.gms",
    "android",
)

@AndroidEntryPoint
class FlowKeyNotificationListener : NotificationListenerService() {

    @Inject lateinit var aggregator: ContextAggregator

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        if (pkg in BLOCKED_PACKAGES) return

        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: return
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString() ?: text

        if (bigText.isBlank() && title.isBlank()) return

        // Feed notification content into context aggregator as supplemental signal
        val combined = "[$pkg notification] $title: $bigText"
        aggregator.onScreenUpdate(pkg, title, "notification", combined)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}
}
