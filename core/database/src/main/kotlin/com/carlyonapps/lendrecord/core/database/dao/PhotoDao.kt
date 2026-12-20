package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE loanRecordId = :loanRecordId")
    fun observeForLoan(loanRecordId: String): Flow<List<PhotoEntity>>

    @Insert
    suspend fun insert(photo: PhotoEntity)

    @Query("DELETE FROM photos WHERE loanRecordId = :loanRecordId")
    suspend fun deleteForLoan(loanRecordId: String): Int

    @Query("SELECT filePath FROM photos WHERE loanRecordId = :loanRecordId")
    suspend fun filePathsForLoan(loanRecordId: String): List<String>
}
