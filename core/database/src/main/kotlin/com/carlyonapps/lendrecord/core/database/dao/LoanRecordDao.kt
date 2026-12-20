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

    /** Every record involving this person, every state (active, returned,
     *  archived) — for the Person Detail screen's history. Unlike
     *  observeByDirectionAndState this is deliberately not filtered to
     *  ACTIVE, since a person's history is the point of that screen. */
    @Transaction
    @Query("SELECT * FROM loan_records WHERE personId = :personId ORDER BY createdAt DESC")
    fun observeByPersonId(personId: String): Flow<List<LoanRecordWithDetails>>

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

    // --- Part 17: Statistics/insights screen ---------------------------------

    @Query("SELECT COUNT(*) FROM loan_records")
    suspend fun countAllTime(): Int

    @Query("SELECT COUNT(*) FROM loan_records WHERE direction = :direction")
    suspend fun countAllTimeByDirection(direction: LoanDirection): Int

    /** A record with no expected date was never "due", so it can't count as late. */
    @Query("SELECT COUNT(*) FROM loan_records WHERE state = 'RETURNED' AND (expectedReturnDate IS NULL OR returnedDate <= expectedReturnDate)")
    suspend fun countReturnedOnTime(): Int

    @Query("SELECT COUNT(*) FROM loan_records WHERE state = 'RETURNED' AND expectedReturnDate IS NOT NULL AND returnedDate > expectedReturnDate")
    suspend fun countReturnedLate(): Int

    @Query("SELECT SUM(i.estimatedValue) FROM loan_records lr JOIN items i ON lr.itemId = i.id WHERE lr.direction = 'LENT' AND lr.state = 'ACTIVE'")
    suspend fun sumEstimatedValueOfActiveLentItems(): Double?

    @Query(
        "SELECT p.name AS personName, COUNT(*) AS loanCount FROM loan_records lr " +
        "JOIN people p ON lr.personId = p.id GROUP BY lr.personId ORDER BY loanCount DESC LIMIT :limit"
    )
    suspend fun topPeopleByLoanCount(limit: Int): List<PersonLoanCountRow>

    // --- CSV export -------------------------------------------------------

    @Transaction
    @Query("SELECT * FROM loan_records ORDER BY createdAt DESC")
    suspend fun getAllWithDetailsForExport(): List<LoanRecordWithDetails>

    /** One row per loan that has accessories, names joined so the export
     *  doesn't need an N+1 query per record. */
    @Query("SELECT loanRecordId, GROUP_CONCAT(name, '; ') AS names FROM accessories GROUP BY loanRecordId")
    suspend fun accessoryNamesByLoanForExport(): List<AccessoryNamesRow>

    // --- Part 19.6: encrypted manual backup/restore ---------------------------

    @Query("SELECT * FROM loan_records")
    suspend fun getAllForBackup(): List<LoanRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(records: List<LoanRecordEntity>)

    /** Cascades to accessories/photos/reminders via their own FK onDelete. */
    @Query("DELETE FROM loan_records")
    suspend fun deleteAllForRestore()
}

data class PersonLoanCountRow(val personName: String, val loanCount: Int)

data class AccessoryNamesRow(val loanRecordId: String, val names: String)
