package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccessoryDao {
    @Query("SELECT * FROM accessories WHERE loanRecordId = :loanRecordId")
    fun observeForLoan(loanRecordId: String): Flow<List<AccessoryEntity>>

    @Upsert
    suspend fun upsertAll(accessories: List<AccessoryEntity>)

    @Query("UPDATE accessories SET isReturned = :returned WHERE id = :id")
    suspend fun setReturned(id: String, returned: Boolean)

    // --- Part 19.6: encrypted manual backup/restore ---------------------------
    // No deleteAllForRestore() here — accessories cascade-delete along with
    // their parent loan_records row (see LoanRecordDao.deleteAllForRestore).

    @Query("SELECT * FROM accessories")
    suspend fun getAllForBackup(): List<AccessoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(accessories: List<AccessoryEntity>)
}
