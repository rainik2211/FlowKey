package com.flowkey.app.data.dao

import androidx.room.*
import com.flowkey.app.data.entities.AppSession

@Dao
interface AppSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: AppSession): Long

    @Update
    suspend fun update(session: AppSession)

    @Query("SELECT * FROM app_sessions WHERE packageName = :pkg AND endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActiveSession(pkg: String): AppSession?

    @Query("SELECT SUM(durationMs) FROM app_sessions WHERE packageName = :pkg AND startedAt >= :since")
    suspend fun getTotalDurationSince(pkg: String, since: Long): Long?
}
