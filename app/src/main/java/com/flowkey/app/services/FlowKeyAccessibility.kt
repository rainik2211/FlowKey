package com.flowkey.app.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.flowkey.app.context.ContextAggregator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private val BLOCKED_PACKAGES = setOf(
    "com.android.settings",
    "com.android.keychain",
    "com.google.android.gms",
)

@AndroidEntryPoint
class FlowKeyAccessibility : AccessibilityService() {

    @Inject lateinit var aggregator: ContextAggregator

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (pkg in BLOCKED_PACKAGES) return

        val root = rootInActiveWindow ?: return
        if (root.isPasswordField()) return

        val text = root.extractVisibleText()
        val title = event.className?.toString() ?: ""
        val appLabel = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(pkg, 0)
            ).toString()
        } catch (_: Exception) { pkg }

        aggregator.onScreenUpdate(pkg, appLabel, title, text)
        root.recycle()
    }

    override fun onInterrupt() {}

    private fun AccessibilityNodeInfo.isPasswordField(): Boolean {
        if (isPassword) return true
        for (i in 0 until childCount) {
            val child = getChild(i) ?: continue
            if (child.isPassword) { child.recycle(); return true }
            child.recycle()
        }
        return false
    }

    private fun AccessibilityNodeInfo.extractVisibleText(): String {
        val sb = StringBuilder()
        extractText(this, sb, depth = 0)
        return sb.toString().trim()
    }

    private fun extractText(node: AccessibilityNodeInfo, sb: StringBuilder, depth: Int) {
        if (depth > 8) return
        if (node.isPassword) return
        node.text?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            extractText(child, sb, depth + 1)
            child.recycle()
        }
    }
}
