package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import kotlinx.coroutines.flow.Flow

/**
 * Read-only access to the audit trail (Part 16/24). Nothing writes through
 * this interface — each event is logged directly via ActivityLogDao right
 * next to the change it records (see LoanRepositoryImpl.createLoan/
 * markReturned/archive), so the log can never drift from what actually
 * happened to a record.
 */
interface ActivityRepository {
    /** Full history for one record, newest first. */
    fun observeForLoan(loanRecordId: String): Flow<List<ActivityEntry>>

    /** Most recent activity across every record, newest first — for a
     *  cross-record feed such as a "Recent Activity" card on Home. */
    fun observeRecent(limit: Int = 20): Flow<List<ActivityEntry>>
}
