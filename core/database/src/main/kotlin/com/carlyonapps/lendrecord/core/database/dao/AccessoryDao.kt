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
}
