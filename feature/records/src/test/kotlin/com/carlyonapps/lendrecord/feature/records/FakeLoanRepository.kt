package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Hand-written fake for ViewModel tests. Only [createLoan] has a real
 * implementation, since that's the only LoanRepository member AddRecordViewModel
 * calls — every other member is a TODO stub so this fake fails loudly if a
 * future test or ViewModel change starts relying on it unexpectedly.
 */
class FakeLoanRepository : LoanRepository {
    /** What createLoan returns or throws next call. Default: succeeds with "record-1". */
    var createLoanResult: Result<String> = Result.success("record-1")
    var lastRequest: NewLoanRequest? = null
        private set
    var createLoanCallCount = 0
        private set

    override fun observeDashboardSummary(): Flow<DashboardSummary> = emptyFlow()
    override fun observeLent(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeBorrowed(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeDueSoon(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeOverdue(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeById(id: String): Flow<LoanRecord?> = emptyFlow()
    override fun searchRecords(query: String): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> = emptyFlow()

    override suspend fun createLoan(request: NewLoanRequest): String {
        createLoanCallCount++
        lastRequest = request
        return createLoanResult.getOrThrow()
    }

    override suspend fun markReturned(request: ReturnRequest): Unit = TODO("not used by AddRecordViewModelTest")
    override suspend fun archive(loanRecordId: String): Unit = TODO("not used by AddRecordViewModelTest")
    override suspend fun getStatistics(): StatisticsSummary = TODO("not used by AddRecordViewModelTest")
    override suspend fun exportLoanRecordsCsv(): String = TODO("not used by AddRecordViewModelTest")
}
