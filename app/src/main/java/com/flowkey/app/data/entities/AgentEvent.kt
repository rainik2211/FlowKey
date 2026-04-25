package com.flowkey.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EventType { TASK, REMINDER, SUMMARY, NUDGE, CHAT_USER, CHAT_AGENT, SUGGESTION }
enum class EventStatus { PENDING, DONE, DISMISSED }

@Entity(tableName = "agent_events")
data class AgentEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: EventType,
    val status: EventStatus = EventStatus.PENDING,
    val title: String,
    val body: String = "",
    val sourceApp: String = "",
    val sourceContactId: String = "",
    val dueAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val urgencyScore: Float = 0.5f,
    val relatedEventId: Long? = null,
    val suggestedReply: String? = null,
)
