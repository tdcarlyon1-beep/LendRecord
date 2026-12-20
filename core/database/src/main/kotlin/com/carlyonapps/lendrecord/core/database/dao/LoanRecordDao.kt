package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity
import kotlinx.coroutines.flow.Flow

/** Joined row used by list/dashboard screens so they don't do N+1 lookups. */
data class LoanRecordWithDetails(
    @Embedded val record: LoanRecordEntity,
    @Relation(parentColumn = "itemId", entityColumn = "id") val item: com.carlyonapps.lendrecord.core.database.entity.ItemEntity,
    @Relation(parentColumn = "personId", entityColumn = "id") val person: com.carlyonapps.lendrecord.core.database.entity.PersonEntity,
)

@Dao
interface LoanRecordDao {
    @Upsert
    suspend fun upsert(record: LoanRecordEntity)

    @Transaction
    @Query("SELECT * FROM loan_records WHERE direction = :direction AND state = :state ORDER BY expectedReturnDate IS NULL, expectedReturnDate ASC")
    fun observeByDirectionAndState(direction: LoanDirection, state: LoanLifecycleState): Flow<List<LoanRecordWithDetails>>

    @Transaction
    @Query("SELECT * FROM loan_records WHERE id = :id")
    fun observeById(id: String): Flow<LoanRecordWithDetails?>

    @Transaction
    @Query(
        "SELECT * FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL " +
        "AND expectedReturnDate BETWEEN :nowMillis AND :windowEndMillis ORDER BY expectedReturnDate ASC"
    )
    fun observeDueSoon(nowMillis: Long, windowEndMillis: Long): Flow<List<LoanRecordWithDetails>>

    @Transaction
    @Query("SELECT * FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate < :nowMillis ORDER BY expectedReturnDate ASC")
    fun observeOverdue(nowMillis: Long): Flow<List<LoanRecordWithDetails>>

    @Query("SELECT COUNT(*) FROM loan_records WHERE direction = :direction AND state = 'ACTIVE'")
    fun observeActiveCount(direction: LoanDirection): Flow<Int>

    @Query("SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate < :nowMillis")
    fun observeOverdueCount(nowMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate BETWEEN :nowMillis AND :windowEndMillis")
    fun observeDueSoonCount(nowMillis: Long, windowEndMillis: Long): Flow<Int>

    /** Free-plan limit check (Part 20.1): counts active records regardless of direction. */
    @Query("SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE'")
    suspend fun countActiveRecords(): Int
}
