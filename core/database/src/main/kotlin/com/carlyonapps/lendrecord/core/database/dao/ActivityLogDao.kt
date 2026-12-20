package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity
import com.carlyonapps.lendrecord.core.database.entity.ActivityType
import kotlinx.coroutines.flow.Flow

/** A row of [observeRecentWithNames] — the log entry plus the item/person
 *  names resolved via join, for a cross-record feed where (unlike a single
 *  record's own detail screen) the entry needs to say *which* record it's
 *  about. Room maps these by column name, not @Embedded, since the names
 *  come from joined tables rather than activity_log itself. */
data class ActivityLogWithNamesRow(
    val id: String,
    val loanRecordId: String?,
    val personId: String?,
    val type: ActivityType,
    val previousValue: String?,
    val newValue: String?,
    val timestamp: Long,
    val itemName: String?,
    val personName: String?,
)

@Dao
interface ActivityLogDao {
    @Insert
    suspend fun insert(entry: ActivityLogEntryEntity)

    @Query("SELECT * FROM activity_log WHERE loanRecordId = :loanRecordId ORDER BY timestamp DESC")
    fun observeForLoan(loanRecordId: String): Flow<List<ActivityLogEntryEntity>>

    @Query("SELECT * FROM activity_log ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 20): Flow<List<ActivityLogEntryEntity>>

    /** Same data, joined with the item/person names for a cross-record feed
     *  (e.g. a "Recent Activity" card on Home) — avoids an N+1 lookup per
     *  row, following the same SQL-side-aggregation pattern used for the
     *  Statistics screen and CSV export. personId is already on the log
     *  entry itself; the item name has to come via loan_records.itemId
     *  since activity_log only records which loan, not which item directly. */
    @Query(
        """
        SELECT activity_log.id, activity_log.loanRecordId, activity_log.personId, activity_log.type,
               activity_log.previousValue, activity_log.newValue, activity_log.timestamp,
               items.name AS itemName, people.name AS personName
        FROM activity_log
        LEFT JOIN loan_records ON loan_records.id = activity_log.loanRecordId
        LEFT JOIN items ON items.id = loan_records.itemId
        LEFT JOIN people ON people.id = activity_log.personId
        ORDER BY activity_log.timestamp DESC
        LIMIT :limit
        """
    )
    fun observeRecentWithNames(limit: Int = 20): Flow<List<ActivityLogWithNamesRow>>
}
