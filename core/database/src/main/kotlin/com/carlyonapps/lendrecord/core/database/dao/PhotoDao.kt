package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE loanRecordId = :loanRecordId ORDER BY createdAt ASC")
    fun observeForLoan(loanRecordId: String): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE id = :id")
    suspend fun getById(id: String): PhotoEntity?

    @Insert
    suspend fun insert(photo: PhotoEntity)

    @Query("DELETE FROM photos WHERE loanRecordId = :loanRecordId")
    suspend fun deleteForLoan(loanRecordId: String): Int

    @Query("DELETE FROM photos WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT filePath FROM photos WHERE loanRecordId = :loanRecordId")
    suspend fun filePathsForLoan(loanRecordId: String): List<String>

    // --- Part 19.6: encrypted manual backup/restore ---------------------------
    // No deleteAllForRestore() here — photos cascade-delete along with their
    // parent loan_records row (see LoanRecordDao.deleteAllForRestore).

    @Query("SELECT * FROM photos")
    suspend fun getAllForBackup(): List<PhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(photos: List<PhotoEntity>)
}
