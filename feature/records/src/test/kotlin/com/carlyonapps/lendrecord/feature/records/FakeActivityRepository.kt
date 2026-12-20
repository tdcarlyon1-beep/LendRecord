package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Hand-written fake: a read-only interface, so both members just replay a
 *  fixed list — there's nothing to write through this repository (see its
 *  own doc comment: every event is logged directly by LoanRepositoryImpl). */
class FakeActivityRepository(private val entries: List<ActivityEntry> = emptyList()) : ActivityRepository {
    override fun observeForLoan(loanRecordId: String): Flow<List<ActivityEntry>> = flowOf(entries)
    override fun observeRecent(limit: Int): Flow<List<ActivityEntry>> = flowOf(entries)
}
