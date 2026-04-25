package com.flowkey.app.agent

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private val LOW_PRIORITY_APPS = setOf(
    "com.instagram.android",
    "com.zhiliaoapp.musically",   // TikTok
    "com.google.android.youtube",
    "com.facebook.katana",
    "com.twitter.android",
    "com.snapchat.android",
)

private val NUDGE_THRESHOLD_MS = TimeUnit.MINUTES.toMillis(20)

@Singleton
class DistractionMonitor @Inject constructor(
    @ApplicationContext private val ctx: Context,
) {
    private val _nudge = MutableStateFlow<AgentEvent?>(null)
    val nudge: StateFlow<AgentEvent?> = _nudge

    private val usageStatsManager by lazy {
        ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    fun checkAndNudge(): AgentEvent? {
        if (!hasUsagePermission()) return null

        val now = System.currentTimeMillis()
        val since = now - TimeUnit.HOURS.toMillis(1)

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, since, now
        ) ?: return null

        for (stat in stats) {
            val pkg = stat.packageName
            if (pkg !in LOW_PRIORITY_APPS) continue
            val totalMs = stat.totalTimeInForeground
            if (totalMs >= NUDGE_THRESHOLD_MS) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(totalMs)
                val nudge = AgentEvent(
                    type = EventType.NUDGE,
                    title = "You've been on ${appName(pkg)} for ${minutes}m",
                    body = "You have pending tasks. Tap to review.",
                    sourceApp = pkg,
                    urgencyScore = 0.4f,
                )
                _nudge.value = nudge
                return nudge
            }
        }
        return null
    }

    private fun appName(pkg: String) = when (pkg) {
        "com.instagram.android" -> "Instagram"
        "com.zhiliaoapp.musically" -> "TikTok"
        "com.google.android.youtube" -> "YouTube"
        "com.facebook.katana" -> "Facebook"
        "com.twitter.android" -> "Twitter/X"
        "com.snapchat.android" -> "Snapchat"
        else -> pkg.substringAfterLast('.')
    }

    private fun hasUsagePermission(): Boolean {
        val appOps = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
