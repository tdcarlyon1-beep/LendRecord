package com.carlyonapps.lendrecord.domain.usecase

import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.FreeLimitReachedException
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Only the two methods these use cases actually call are implemented —
 *  everything else TODOs, same fake-per-interface pattern used throughout
 *  the ViewModel tests. */
private class FakeLoanRepository : LoanRepository {
    var createLoanResult: Result<String> = Result.success("new-id")
    var lastCreateRequest: NewLoanRequest? = null
    var markReturnedCallCount = 0
    var lastReturnRequest: ReturnRequest? = null
    var markReturnedThrows: Exception? = null

    override suspend fun createLoan(request: NewLoanRequest): String {
        lastCreateRequest = request
        return createLoanResult.getOrThrow()
    }

    override suspend fun markReturned(request: ReturnRequest) {
        lastReturnRequest = request
        markReturnedCallCount++
        markReturnedThrows?.let { throw it }
    }

    override fun observeDashboardSummary(): Flow<DashboardSummary> = emptyFlow()
    override fun observeLent(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeBorrowed(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeDueSoon(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeOverdue(): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeById(id: String): Flow<LoanRecord?> = emptyFlow()
    override fun searchRecords(query: String): Flow<List<LoanRecord>> = emptyFlow()
    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> = emptyFlow()
    override suspend fun archive(loanRecordId: String) = TODO("not used by LoanUseCasesTest")
    override suspend fun getStatistics(): StatisticsSummary = TODO("not used by LoanUseCasesTest")
    override suspend fun exportLoanRecordsCsv(): String = TODO("not used by LoanUseCasesTest")
}

private fun newLoanRequest(
    itemName: String = "Drill",
    existingPersonId: String? = "p1",
    newPersonName: String? = null,
) = NewLoanRequest(
    direction = LoanDirection.LENT, itemName = itemName, categoryName = null, itemDescription = null,
    brand = null, model = null, serialNumber = null, estimatedValue = null, itemNotes = null,
    existingPersonId = existingPersonId, newPersonName = newPersonName, newPersonPhone = null, newPersonEmail = null,
    startDate = 0L, expectedReturnDate = null, conditionAtHandover = ItemCondition.GOOD, handoverNotes = null,
    accessoryNames = emptyList(),
)

private fun returnRequest(loanRecordId: String = "r1") = ReturnRequest(
    loanRecordId = loanRecordId, returnedDate = 0L, conditionOnReturn = ItemCondition.GOOD,
    allAccessoriesReturned = true, missingAccessoryIds = emptyList(), returnNotes = null,
)

class LoanUseCasesTest {

    @Test
    fun `createLoan rejects a blank item name without calling the repository`() = runTest {
        val repository = FakeLoanRepository()
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest(itemName = "   "))

        assertTrue(result.isFailure)
        assertEquals(null, repository.lastCreateRequest)
    }

    @Test
    fun `createLoan rejects a request with neither an existing nor a new person`() = runTest {
        val repository = FakeLoanRepository()
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest(existingPersonId = null, newPersonName = null))

        assertTrue(result.isFailure)
        assertEquals(null, repository.lastCreateRequest)
    }

    @Test
    fun `createLoan rejects a request whose new person name is blank`() = runTest {
        val repository = FakeLoanRepository()
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest(existingPersonId = null, newPersonName = "   "))

        assertTrue(result.isFailure)
    }

    @Test
    fun `createLoan accepts a new person name with no existing person id`() = runTest {
        val repository = FakeLoanRepository()
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest(existingPersonId = null, newPersonName = "Alice"))

        assertTrue(result.isSuccess)
        assertEquals("Alice", repository.lastCreateRequest?.newPersonName)
    }

    @Test
    fun `createLoan returns the repository's new id on success`() = runTest {
        val repository = FakeLoanRepository().apply { createLoanResult = Result.success("abc-123") }
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest())

        assertEquals("abc-123", result.getOrNull())
    }

    @Test
    fun `createLoan surfaces the free-plan limit as a Result failure, not a thrown exception`() = runTest {
        val repository = FakeLoanRepository().apply { createLoanResult = Result.failure(FreeLimitReachedException(10)) }
        val useCase = CreateLoanRecordUseCase(repository)

        val result = useCase(newLoanRequest())

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is FreeLimitReachedException)
    }

    @Test
    fun `markReturned delegates the exact request to the repository`() = runTest {
        val repository = FakeLoanRepository()
        val useCase = MarkReturnedUseCase(repository)

        val result = useCase(returnRequest(loanRecordId = "r42"))

        assertTrue(result.isSuccess)
        assertEquals(1, repository.markReturnedCallCount)
        assertEquals("r42", repository.lastReturnRequest?.loanRecordId)
    }

    @Test
    fun `markReturned wraps a repository failure as a Result failure`() = runTest {
        val repository = FakeLoanRepository().apply { markReturnedThrows = IllegalStateException("db error") }
        val useCase = MarkReturnedUseCase(repository)

        val result = useCase(returnRequest())

        assertTrue(result.isFailure)
    }
}
