package com.carlyonapps.lendrecord.feature.borrowed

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
 * Covers BorrowedViewModel's search filter and its fixed due-date-ascending,
 * nulls-last sort (simpler than LentViewModel: no filter/sort pickers here,
 * just a search box).
 */
class BorrowedViewModelTest {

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

    private fun record(id: String, itemName: String, personName: String, expectedReturnDate: Long?) = LoanRecord(
        id = id,
        item = Item(id = "item-$id", name = itemName, categoryName = null, description = null, brand = null, model = null, serialNumber = null, estimatedValue = null, notes = null),
        person = Person(id = "person-$id", name = personName, phone = null, email = null, address = null, photoPath = null, notes = null, isFavourite = false),
        direction = LoanDirection.BORROWED,
        startDate = 0L,
        expectedReturnDate = expectedReturnDate,
        conditionAtHandover = ItemCondition.GOOD,
        handoverNotes = null,
        accessories = emptyList<Accessory>(),
        status = DisplayLoanStatus.ACTIVE,
        returnedDate = null,
    )

    @Test
    fun `uiState lists everything ordered by due date, with no-due-date records last`() = runTest {
        loanRepository.setBorrowed(listOf(
            record("1", "Drill", "Alice", expectedReturnDate = 3000L),
            record("2", "Ladder", "Bob", expectedReturnDate = null),
            record("3", "Tent", "Carl", expectedReturnDate = 1000L),
        ))
        val vm = BorrowedViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        assertEquals(listOf("3", "1", "2"), results.last().map { it.id })
        job.cancel()
    }

    @Test
    fun `setQuery matches either the item name or the person name, case-insensitively`() = runTest {
        loanRepository.setBorrowed(listOf(
            record("1", "Power Drill", "Alice", 3000L),
            record("2", "Ladder", "Bob Driller", 2000L),
            record("3", "Tent", "Carl", 1000L),
        ))
        val vm = BorrowedViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setQuery("drill")

        assertEquals(setOf("1", "2"), results.last().map { it.id }.toSet())
        job.cancel()
    }

    @Test
    fun `setQuery back to blank restores the full sorted list`() = runTest {
        loanRepository.setBorrowed(listOf(
            record("1", "Drill", "Alice", 3000L),
            record("2", "Ladder", "Bob", 1000L),
        ))
        val vm = BorrowedViewModel(loanRepository)
        val results = mutableListOf<List<LoanRecord>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setQuery("drill")
        vm.setQuery("")

        assertEquals(listOf("2", "1"), results.last().map { it.id })
        job.cancel()
    }
}
