package com.flowkey.app.agent

import com.flowkey.app.data.dao.AgentEventDao
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val WORK_APPS = setOf(
    "com.slack", "com.google.android.gm", "com.microsoft.teams",
    "com.microsoft.outlook", "com.notion.id",
)

private val PERSONAL_APPS = setOf(
    "com.whatsapp", "org.telegram.messenger", "com.instagram.android",
)

@Serializable
data class DetectedIntent(
    val type: String,
    val title: String,
    val dueHint: String = "",
    val source_app: String = "",
    val confidence: Float = 0f,
    val suggestedReply: String = "",
)

@Serializable
data class IntentResponse(val intents: List<DetectedIntent> = emptyList())

@Singleton
class IntentDetector @Inject constructor(
    private val claude: ClaudeApiClient,
    private val eventDao: AgentEventDao,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var lastProcessedAt = 0L
    private val DEBOUNCE_MS = 10_000L

    suspend fun process(
        packageName: String,
        visibleText: String,
        clipboardText: String,
    ) {
        val now = System.currentTimeMillis()
        if (now - lastProcessedAt < DEBOUNCE_MS) return
        lastProcessedAt = now

        val contextSummary = buildString {
            append("App: $packageName\n")
            if (visibleText.isNotBlank()) append("Screen text: ${visibleText.take(800)}\n")
            if (clipboardText.isNotBlank()) append("Clipboard: ${clipboardText.take(200)}\n")
        }

        val isWorkApp = packageName in WORK_APPS

        val system = """
            You are a productivity assistant embedded in a mobile keyboard.
            Extract actionable intents from the provided screen context.
            Return ONLY valid JSON in this exact format:
            {"intents":[{"type":"task|reminder|event","title":"short title","dueHint":"tomorrow|next week|etc or empty","source_app":"$packageName","confidence":0.0,"suggestedReply":"only for work apps if a reply is needed, else empty"}]}
            Rules:
            - Only return intents with confidence > 0.7
            - Return {"intents":[]} if nothing actionable
            - Keep titles under 60 chars
            - suggestedReply only for work contexts (Slack, Gmail, Teams)
            - Never include passwords, financial data, or sensitive PII
        """.trimIndent()

        val rawResponse = claude.complete(system, contextSummary, useFastModel = true)
        if (rawResponse.isBlank()) return

        val parsed = try {
            json.decodeFromString<IntentResponse>(rawResponse)
        } catch (_: Exception) { return }

        for (intent in parsed.intents) {
            if (intent.confidence < 0.7f) continue
            val dueAt = parseDueHint(intent.dueHint)
            val eventType = when (intent.type) {
                "reminder" -> EventType.REMINDER
                "event" -> EventType.REMINDER
                else -> EventType.TASK
            }
            val urgency = if (dueAt != null && dueAt - now < 86_400_000L) 0.9f else 0.6f
            eventDao.insert(
                AgentEvent(
                    type = eventType,
                    title = intent.title,
                    sourceApp = packageName,
                    dueAt = dueAt,
                    urgencyScore = urgency,
                    suggestedReply = intent.suggestedReply.takeIf { it.isNotBlank() && isWorkApp },
                )
            )
        }
    }

    private fun parseDueHint(hint: String): Long? {
        val now = System.currentTimeMillis()
        return when {
            hint.contains("tomorrow", ignoreCase = true) -> now + 86_400_000L
            hint.contains("next week", ignoreCase = true) -> now + 7 * 86_400_000L
            hint.contains("tonight", ignoreCase = true) -> now + 6 * 3_600_000L
            hint.contains("hour", ignoreCase = true) -> now + 3_600_000L
            hint.isNotBlank() -> now + 86_400_000L
            else -> null
        }
    }
}
