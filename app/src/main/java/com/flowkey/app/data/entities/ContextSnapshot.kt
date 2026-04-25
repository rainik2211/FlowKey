package com.flowkey.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "context_snapshots")
data class ContextSnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appLabel: String = "",
    val windowTitle: String = "",
    val visibleText: String = "",
    val clipboardText: String = "",
    val capturedAt: Long = System.currentTimeMillis(),
    val processedForIntents: Boolean = false,
)
