package com.flowkey.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flowkey.app.data.dao.AgentEventDao
import com.flowkey.app.data.dao.AppSessionDao
import com.flowkey.app.data.dao.ContactProfileDao
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.AppSession
import com.flowkey.app.data.entities.ContactProfile
import com.flowkey.app.data.entities.ContextSnapshot

@Database(
    entities = [AgentEvent::class, ContactProfile::class, ContextSnapshot::class, AppSession::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun agentEventDao(): AgentEventDao
    abstract fun contactProfileDao(): ContactProfileDao
    abstract fun appSessionDao(): AppSessionDao
}
