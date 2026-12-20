package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Hand-written fake shared by this module's ViewModel tests. Each member used
 * by a ViewModel under test has a real (if simple) implementation; members no
 * current test touches are a TODO stub, so this fake fails loudly rather than
 * silently if a future test starts relying on one unexpectedly.
 */
class FakeLoanRepository : LoanRepository {
    /** What createLoan returns or throws next call. Default: succeeds with "record-1". */
    var createLoanResult: Result<String> = Result.success("record-1")
    var lastRequest: NewLoanRequest? = null
        private set
    var createLoanCallCount = 0
        private set

    /** Backing flow for [observeById], settable per-test with [setRecord]. */
    private val recordFlow = MutableStateFlow<LoanRecord?>(null)
    fun setRecord(record: LoanRecord?) { recordFlow.value = record }

    var lastReturnRequest: ReturnRequest? = null
        private set
    var markReturnedCallCount = 0
        private set

    var lastArchivedId: String? = null
        private set
    var archiveCallCount = 0
        private set

    override fun observeDashboardSummary(): Flow<DashboardSummary> = emptyFlow()
    override fun observeLent(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeBorrowed(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeDueSoon(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeOverdue(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeById(id: String): Flow<LoanRecord?> = recordFlow
    override fun searchRecords(query: String): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> = emptyFlow()

    override suspend fun createLoan(request: NewLoanRequest): String {
        createLoanCallCount++
        lastRequest = request
        return createLoanResult.getOrThrow()
    }

    override suspend fun markReturned(request: ReturnRequest) {
        markReturnedCallCount++
        lastReturnRequest = request
    }

    override suspend fun archive(loanRecordId: String) {
        archiveCallCount++
        lastArchivedId = loanRecordId
    }

    override suspend fun getStatistics(): StatisticsSummary = TODO("not used by these tests")
    override suspend fun exportLoanRecordsCsv(): String = TODO("not used by these tests")
}
