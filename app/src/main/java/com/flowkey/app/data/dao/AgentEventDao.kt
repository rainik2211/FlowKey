package com.flowkey.app.data.dao

import androidx.room.*
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AgentEvent): Long

    @Update
    suspend fun update(event: AgentEvent)

    @Query("SELECT * FROM agent_events ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AgentEvent>>

    @Query("SELECT * FROM agent_events WHERE id = :id")
    suspend fun getById(id: Long): AgentEvent?

    @Query("SELECT * FROM agent_events WHERE status = 'PENDING' AND dueAt IS NOT NULL AND dueAt <= :now ORDER BY urgencyScore DESC")
    suspend fun getDueEvents(now: Long = System.currentTimeMillis()): List<AgentEvent>

    @Query("SELECT * FROM agent_events ORDER BY urgencyScore DESC LIMIT :limit")
    suspend fun getTopByUrgency(limit: Int = 3): List<AgentEvent>

    @Query("UPDATE agent_events SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: EventStatus)

    @Query("SELECT * FROM agent_events WHERE createdAt >= :dayStart AND createdAt < :dayEnd ORDER BY createdAt ASC")
    suspend fun getEventsForDay(dayStart: Long, dayEnd: Long): List<AgentEvent>
}
