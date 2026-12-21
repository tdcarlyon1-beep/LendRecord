package com.carlyonapps.lendrecord.feature.stats

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class StatisticsViewModelTest {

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

    @Test
    fun `loads statistics automatically on construction`() {
        loanRepository.statistics = loanRepository.statistics.copy(totalRecordsAllTime = 7)

        val vm = StatisticsViewModel(loanRepository)

        assertEquals(1, loanRepository.getStatisticsCallCount)
        assertFalse(vm.isLoading.value)
        assertEquals(7, vm.summary.value?.totalRecordsAllTime)
    }

    @Test
    fun `refresh re-fetches and updates the summary`() {
        val vm = StatisticsViewModel(loanRepository)
        loanRepository.statistics = loanRepository.statistics.copy(totalRecordsAllTime = 42)

        vm.refresh()

        assertEquals(2, loanRepository.getStatisticsCallCount)
        assertFalse(vm.isLoading.value)
        assertEquals(42, vm.summary.value?.totalRecordsAllTime)
    }
}
