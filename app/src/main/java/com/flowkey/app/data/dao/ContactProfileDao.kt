package com.flowkey.app.data.dao

import androidx.room.*
import com.flowkey.app.data.entities.ContactProfile

@Dao
interface ContactProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ContactProfile)

    @Query("SELECT * FROM contact_profiles WHERE contactId = :contactId")
    suspend fun getById(contactId: String): ContactProfile?

    @Query("SELECT * FROM contact_profiles WHERE sourceApp = :app")
    suspend fun getByApp(app: String): List<ContactProfile>
}
