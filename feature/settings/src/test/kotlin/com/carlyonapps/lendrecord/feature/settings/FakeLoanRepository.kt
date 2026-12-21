package com.carlyonapps.lendrecord.feature.settings

import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Hand-written fake: SettingsViewModel only calls [exportLoanRecordsCsv].
 *  Everything else is TODO so this fails loudly if a future test relies on
 *  it unexpectedly. */
class FakeLoanRepository : LoanRepository {
    /** What exportLoanRecordsCsv returns or throws next call. */
    var exportResult: Result<String> = Result.success("item,person\n")

    override fun observeDashboardSummary(): Flow<DashboardSummary> = emptyFlow()
    override fun observeLent(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeBorrowed(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeDueSoon(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeOverdue(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeById(id: String): Flow<LoanRecord?> = emptyFlow()
    override fun searchRecords(query: String): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> = emptyFlow()

    override suspend fun createLoan(request: NewLoanRequest): String = TODO("not used by SettingsViewModelTest")
    override suspend fun markReturned(request: ReturnRequest): Unit = TODO("not used by SettingsViewModelTest")
    override suspend fun archive(loanRecordId: String): Unit = TODO("not used by SettingsViewModelTest")
    override suspend fun getStatistics(): StatisticsSummary = TODO("not used by SettingsViewModelTest")
    override suspend fun exportLoanRecordsCsv(): String = exportResult.getOrThrow()
}
