package com.flowkey.app.agent

import com.flowkey.app.data.dao.ContactProfileDao
import com.flowkey.app.data.entities.ContactProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StyleLearner @Inject constructor(
    private val profileDao: ContactProfileDao,
) {
    suspend fun observe(contactId: String, displayName: String, app: String, message: String) {
        if (message.isBlank()) return
        val existing = profileDao.getById(contactId) ?: ContactProfile(contactId, displayName, app)

        val emojiCount = message.count { it.code > 0xFFFF || it in "😀😂🙏❤️👍🎉" }
        val formalityScore = estimateFormality(message)
        val n = existing.observedMessages + 1

        val updated = existing.copy(
            displayName = displayName.ifBlank { existing.displayName },
            sourceApp = app,
            avgMessageLength = (existing.avgMessageLength * existing.observedMessages + message.length) / n,
            emojiFrequency = (existing.emojiFrequency * existing.observedMessages + emojiCount) / n,
            formalityScore = (existing.formalityScore * existing.observedMessages + formalityScore) / n,
            observedMessages = n,
            updatedAt = System.currentTimeMillis(),
        )
        profileDao.upsert(updated)
    }

    suspend fun getStyleContext(contactId: String): String {
        val p = profileDao.getById(contactId) ?: return ""
        if (p.observedMessages < 3) return ""
        return buildString {
            append("Communication style for ${p.displayName}: ")
            append("avg ${p.avgMessageLength.toInt()} chars, ")
            append("formality ${(p.formalityScore * 100).toInt()}%, ")
            if (p.emojiFrequency > 0.3f) append("uses emojis frequently, ")
            else append("minimal emoji use, ")
            if (p.styleNotes.isNotBlank()) append(p.styleNotes)
        }
    }

    private fun estimateFormality(text: String): Float {
        val lower = text.lowercase()
        val informalSignals = listOf("lol", "haha", "hey", "ya", "gonna", "wanna", "btw", "omg")
        val formalSignals = listOf("please", "regards", "thank you", "kindly", "accordingly", "therefore")
        val informalCount = informalSignals.count { lower.contains(it) }
        val formalCount = formalSignals.count { lower.contains(it) }
        return when {
            formalCount > informalCount -> 0.8f
            informalCount > formalCount -> 0.2f
            else -> 0.5f
        }
    }
}
