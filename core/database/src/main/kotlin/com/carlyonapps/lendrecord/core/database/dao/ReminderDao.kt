package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.ReminderEntity

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE loanRecordId = :loanRecordId AND isCancelled = 0")
    suspend fun activeForLoan(loanRecordId: String): List<ReminderEntity>

    @Upsert
    suspend fun upsert(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isCancelled = 1 WHERE loanRecordId = :loanRecordId")
    suspend fun cancelAllForLoan(loanRecordId: String)
}
