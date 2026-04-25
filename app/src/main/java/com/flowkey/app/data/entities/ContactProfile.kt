package com.flowkey.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contact_profiles")
data class ContactProfile(
    @PrimaryKey val contactId: String,
    val displayName: String = "",
    val sourceApp: String = "",
    val avgMessageLength: Float = 0f,
    val emojiFrequency: Float = 0f,
    val formalityScore: Float = 0.5f,
    val avgResponseTimeMs: Long = 0L,
    val observedMessages: Int = 0,
    val styleNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)
