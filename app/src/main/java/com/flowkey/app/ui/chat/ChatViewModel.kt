package com.flowkey.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flowkey.app.agent.ClaudeApiClient
import com.flowkey.app.agent.ClaudeMessage
import com.flowkey.app.data.dao.AgentEventDao
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventStatus
import com.flowkey.app.data.entities.EventType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

sealed class TimelineItem {
    data class EventCard(val event: AgentEvent) : TimelineItem()
    data class DayDigest(val dateLabel: String, val summary: String, val events: List<AgentEvent>) : TimelineItem()
}

data class ChatUiState(
    val timeline: List<TimelineItem> = emptyList(),
    val chatHistory: List<ClaudeMessage> = emptyList(),
    val isLoading: Boolean = false,
    val focusedEventId: Long? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val eventDao: AgentEventDao,
    private val claude: ClaudeApiClient,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            eventDao.observeAll().collectLatest { events ->
                val timeline = buildTimeline(events)
                _uiState.update { it.copy(timeline = timeline) }
            }
        }
    }

    fun sendMessage(userText: String) {
        viewModelScope.launch {
            val history = _uiState.value.chatHistory
            val focusedId = _uiState.value.focusedEventId
            val focusedEvent = focusedId?.let { eventDao.getById(it) }

            val systemPrompt = buildSystemPrompt(focusedEvent)

            _uiState.update {
                it.copy(
                    chatHistory = it.chatHistory + ClaudeMessage("user", userText),
                    isLoading = true,
                )
            }

            val response = claude.chat(systemPrompt, history, userText)

            val agentMsg = AgentEvent(
                type = EventType.CHAT_AGENT,
                title = response.take(80),
                body = response,
                relatedEventId = focusedId,
            )
            val savedId = eventDao.insert(agentMsg)

            _uiState.update {
                it.copy(
                    chatHistory = it.chatHistory + ClaudeMessage("assistant", response),
                    isLoading = false,
                )
            }
        }
    }

    fun focusEvent(eventId: Long) {
        _uiState.update { it.copy(focusedEventId = eventId) }
    }

    fun markDone(eventId: Long) {
        viewModelScope.launch {
            eventDao.updateStatus(eventId, EventStatus.DONE)
        }
    }

    private suspend fun buildTimeline(events: List<AgentEvent>): List<TimelineItem> {
        val grouped = events.groupBy { dayKey(it.createdAt) }
        val items = mutableListOf<TimelineItem>()

        for ((dayKey, dayEvents) in grouped.entries.sortedByDescending { it.key }) {
            val nonChat = dayEvents.filter { it.type !in listOf(EventType.CHAT_USER, EventType.CHAT_AGENT) }
            val summary = if (nonChat.size >= 3) {
                generateDigestSummary(nonChat)
            } else ""

            items.add(TimelineItem.DayDigest(dayKey, summary, dayEvents))
        }

        return items
    }

    private fun dayKey(ms: Long): String {
        val day = TimeUnit.MILLISECONDS.toDays(ms)
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        return when (day) {
            today -> "Today"
            today - 1 -> "Yesterday"
            else -> {
                val cal = java.util.Calendar.getInstance().apply { timeInMillis = ms }
                "${cal.getDisplayName(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.SHORT, java.util.Locale.getDefault())}, " +
                    "${cal.get(java.util.Calendar.DAY_OF_MONTH)} ${cal.getDisplayName(java.util.Calendar.MONTH, java.util.Calendar.SHORT, java.util.Locale.getDefault())}"
            }
        }
    }

    private suspend fun generateDigestSummary(events: List<AgentEvent>): String {
        val eventList = events.joinToString("\n") { "- [${it.type}] ${it.title}" }
        return claude.complete(
            system = "You are a productivity assistant. Summarize the user's day in 1-2 sentences based on these captured events. Be encouraging and focused on what matters.",
            userMessage = "Events:\n$eventList",
            useFastModel = false,
            maxTokens = 150,
        )
    }

    private fun buildSystemPrompt(focusedEvent: AgentEvent?): String {
        val base = """
            You are FlowKey, an AI productivity assistant embedded in the user's keyboard.
            You help the user manage tasks, stay focused, and be productive.
            The user is a Product Manager working on API, data, and platform products.
            Be concise, direct, and action-oriented. Don't be verbose.
            Never take actions — only suggest and inform.
        """.trimIndent()

        return if (focusedEvent != null) {
            base + "\n\nContext for this conversation: The user is asking about this task: '${focusedEvent.title}' from app '${focusedEvent.sourceApp}'. Body: ${focusedEvent.body}"
        } else base
    }
}
