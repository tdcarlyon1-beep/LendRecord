package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.LoanDirection

/** Part 12 — due-date reminders. Scheduling a loan's reminder is a side
 *  effect of [LoanRepository] creating/returning/archiving it, so this is a
 *  separate seam the data layer wires in rather than something feature code
 *  calls directly. A no-op implementation is a perfectly valid choice here
 *  (e.g. if reminders are disabled), so this never throws. */
interface ReminderScheduler {
    suspend fun scheduleForLoan(loanRecordId: String, itemName: String, direction: LoanDirection, expectedReturnDate: Long?)
    suspend fun cancelForLoan(loanRecordId: String)
}
