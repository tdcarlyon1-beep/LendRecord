package com.carlyonapps.lendrecord.feature.lent

import com.carlyonapps.lendrecord.domain.model.Accessory
import com.carlyonapps.lendrecord.domain.model.DisplayLoanStatus
import com.carlyonapps.lendrecord.domain.model.Item
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.Person
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Covers LentViewModel's filter/search/sort combinator logic — the kind of
 * thing that's easy to get subtly wrong (wrong field, wrong direction,
 * nulls not handled). uiState combines the repository flow with three
 * internal StateFlows (filter/sort/query), so (as in PeopleViewModelTest) a
 * background `launch { vm.uiState.collect { ... } }` is kept running for the
 * whole test so each setter's effect can actually be observed.
 */
class LentViewModelTest {

    private lateinit var loanRepository: FakeLoanRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loanRepository = FakeLoanRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun record(
        id: String,
        itemName: String,
        personName: String,
        startDate: Long,
        expectedReturnDate: Long?,
        status: DisplayLoanStatus = DisplayLoanStatus.ACTIVE,
    ) = LoanRecord(
        id = id,
        item = Item(id = "item-$id", name = itemName, categoryName = null, description = null, brand = null, model = null, serialNumber = null, estimatedValue = null, notes = null),
        person = Person(id = "person-$id", name = personName, phone = null, email = null, address = null, photoPath = null, notes = null, isFavourite = false),
        direction = LoanDirection.LENT,
        startDate = startDate,
        expectedReturnDate = expectedReturnDate,
        conditionAtHandover = ItemCondition.GOOD,
        handoverNotes = null,
        accessories = emptyList<Accessory>(),
        status = status,
        returnedDate = null,
    )

    @Test
    fun `default filter and sort show everything ordered by due date, nulls last`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "Alice", startDate = 100L, expectedReturnDate = 3000L),
            record("2", "Ladder", "Bob", startDate = 200L, expectedReturnDate = null),
            record("3", "Tent", "Carl", startDate = 300L, expectedReturnDate = 1000L),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        assertEquals(listOf("3", "1", "2"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setFilter DUE_SOON shows only due-soon records`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "Alice", 100L, 3000L, status = DisplayLoanStatus.DUE_SOON),
            record("2", "Ladder", "Bob", 200L, 2000L, status = DisplayLoanStatus.ACTIVE),
            record("3", "Tent", "Carl", 300L, 1000L, status = DisplayLoanStatus.OVERDUE),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setFilter(RecordFilter.DUE_SOON)

        assertEquals(listOf("1"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setFilter OVERDUE shows only overdue records`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "Alice", 100L, 3000L, status = DisplayLoanStatus.DUE_SOON),
            record("2", "Ladder", "Bob", 200L, 2000L, status = DisplayLoanStatus.OVERDUE),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setFilter(RecordFilter.OVERDUE)

        assertEquals(listOf("2"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setFilter NO_RETURN_DATE shows only records with no expected return date`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "Alice", 100L, 3000L),
            record("2", "Ladder", "Bob", 200L, null),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setFilter(RecordFilter.NO_RETURN_DATE)

        assertEquals(listOf("2"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setQuery matches either the item name or the person name, case-insensitively`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Power Drill", "Alice", 100L, 3000L),
            record("2", "Ladder", "Bob Driller", 200L, 2000L),
            record("3", "Tent", "Carl", 300L, 1000L),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setQuery("drill")

        assertEquals(setOf("1", "2"), results.last().map { it.id }.toSet())
        job.cancel()
    }

    @Test
    fun `setSort NEWEST orders by start date descending`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "Alice", startDate = 100L, expectedReturnDate = null),
            record("2", "Ladder", "Bob", startDate = 300L, expectedReturnDate = null),
            record("3", "Tent", "Carl", startDate = 200L, expectedReturnDate = null),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setSort(RecordSort.NEWEST)

        assertEquals(listOf("2", "3", "1"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setSort ITEM_NAME orders case-insensitively by item name`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "tent", "Alice", 100L, null),
            record("2", "Drill", "Bob", 200L, null),
            record("3", "Ladder", "Carl", 300L, null),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setSort(RecordSort.ITEM_NAME)

        assertEquals(listOf("2", "3", "1"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setSort PERSON orders case-insensitively by person name`() = runTest {
        loanRepository.setLent(listOf(
            record("1", "Drill", "carl", 100L, null),
            record("2", "Ladder", "Alice", 200L, null),
            record("3", "Tent", "Bob", 300L, null),
        ))
        val vm = LentViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setSort(RecordSort.PERSON)

        assertEquals(listOf("2", "3", "1"), results.last().map { it.id })
        job.cancel()
    }
}
