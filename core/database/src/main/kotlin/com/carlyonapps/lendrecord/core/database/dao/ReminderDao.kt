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

    // --- Part 19.6: encrypted manual backup/restore ---------------------------
    // No deleteAllForRestore() here — reminders cascade-delete along with
    // their parent loan_records row (see LoanRecordDao.deleteAllForRestore).
    // Restored reminders are inserted as already-cancelled: the original
    // WorkManager job referenced by workRequestId no longer exists after a
    // restore, so re-scheduling (not just row-restoring) happens separately,
    // the same way createLoan() already schedules one for an active loan.

    @Query("SELECT * FROM reminders")
    suspend fun getAllForBackup(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(reminders: List<ReminderEntity>)
}
