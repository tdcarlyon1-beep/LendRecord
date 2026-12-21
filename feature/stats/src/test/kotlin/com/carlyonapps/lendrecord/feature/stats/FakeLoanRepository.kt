package com.carlyonapps.lendrecord.feature.stats

import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Hand-written fake: StatisticsViewModel only calls [getStatistics].
 *  Everything else is TODO so this fails loudly if a future test relies on
 *  it unexpectedly. */
class FakeLoanRepository : LoanRepository {
    var getStatisticsCallCount = 0
        private set

    /** What getStatistics returns next call. */
    var statistics = StatisticsSummary(
        totalRecordsAllTime = 0, totalLentAllTime = 0, totalBorrowedAllTime = 0,
        currentlyLentCount = 0, currentlyBorrowedCount = 0, currentlyOverdueCount = 0,
        returnedOnTimeCount = 0, returnedLateCount = 0, estimatedValueLentOut = 0.0,
        topPeople = emptyList(),
    )

    override fun observeDashboardSummary(): Flow<DashboardSummary> = emptyFlow()
    override fun observeLent(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeBorrowed(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeDueSoon(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeOverdue(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeById(id: String): Flow<LoanRecord?> = emptyFlow()
    override fun searchRecords(query: String): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> = emptyFlow()

    override suspend fun createLoan(request: NewLoanRequest): String = TODO("not used by StatisticsViewModelTest")
    override suspend fun markReturned(request: ReturnRequest): Unit = TODO("not used by StatisticsViewModelTest")
    override suspend fun archive(loanRecordId: String): Unit = TODO("not used by StatisticsViewModelTest")
    override suspend fun exportLoanRecordsCsv(): String = TODO("not used by StatisticsViewModelTest")

    override suspend fun getStatistics(): StatisticsSummary {
        getStatisticsCallCount++
        return statistics
    }
}
