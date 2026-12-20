package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Insert
    suspend fun insert(entry: ActivityLogEntryEntity)

    @Query("SELECT * FROM activity_log WHERE loanRecordId = :loanRecordId ORDER BY timestamp DESC")
    fun observeForLoan(loanRecordId: String): Flow<List<ActivityLogEntryEntity>>

    @Query("SELECT * FROM activity_log ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 20): Flow<List<ActivityLogEntryEntity>>
}
