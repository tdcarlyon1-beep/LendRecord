package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.repository.FreeLimitReachedException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Covers AddRecordViewModel.submit()'s validation and error-handling logic
 * with hand-written fakes (FakeLoanRepository/FakePhotoRepository/
 * FakePersonRepository) instead of Room — no Android framework or
 * instrumented test needed. Exercises: the client-side date check, request
 * building (trimming, blank-to-null), the free-tier-limit friendly message,
 * a generic failure's message passthrough, and the documented "one bad photo
 * shouldn't lose the saved record" resilience.
 *
 * Dispatchers.setMain(UnconfinedTestDispatcher()) is required because
 * AddRecordViewModel accesses viewModelScope (which needs Dispatchers.Main)
 * as soon as it's constructed, to back the `people` StateFlow. Unconfined
 * runs submit()'s launched coroutine to completion synchronously (since none
 * of the fakes actually suspend), so assertions can run immediately after
 * calling submit() with no advanceUntilIdle() needed.
 */
class AddRecordViewModelTest {

    private lateinit var loanRepository: FakeLoanRepository
    private lateinit var photoRepository: FakePhotoRepository
    private lateinit var personRepository: FakePersonRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loanRepository = FakeLoanRepository()
        photoRepository = FakePhotoRepository()
        personRepository = FakePersonRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = AddRecordViewModel(loanRepository, photoRepository, personRepository)

    @Test
    fun `submit does nothing when no direction is chosen`() {
        val vm = viewModel()

        vm.submit()

        assertEquals(0, loanRepository.createLoanCallCount)
        assertNull(vm.form.value.errorMessage)
        assertFalse(vm.form.value.isSaving)
    }

    @Test
    fun `submit rejects an expected return date before the start date`() {
        val vm = viewModel()
        vm.update {
            it.copy(
                direction = LoanDirection.LENT,
                itemName = "Drill",
                startDateMillis = 2_000L,
                expectedReturnDateMillis = 1_000L,
            )
        }

        vm.submit()

        assertEquals(0, loanRepository.createLoanCallCount)
        assertEquals("Expected return date can't be before the start date.", vm.form.value.errorMessage)
    }

    @Test
    fun `submit saves the record and builds the request from the trimmed form`() {
        loanRepository.createLoanResult = Result.success("record-42")
        val vm = viewModel()
        vm.update {
            it.copy(
                direction = LoanDirection.LENT,
                itemName = "  Drill  ",
                estimatedValue = "49.99",
                newPersonName = "  Alex  ",
                newPersonPhone = "",
                conditionAtHandover = ItemCondition.EXCELLENT,
            )
        }

        vm.submit()

        assertEquals("record-42", vm.form.value.savedRecordId)
        assertFalse(vm.form.value.isSaving)
        assertNull(vm.form.value.errorMessage)

        val request = loanRepository.lastRequest!!
        assertEquals("Drill", request.itemName)
        assertEquals(49.99, request.estimatedValue)
        assertEquals("Alex", request.newPersonName)
        assertNull(request.newPersonPhone)
        assertEquals(ItemCondition.EXCELLENT, request.conditionAtHandover)
    }

    @Test
    fun `submit shows a friendly message when the free-tier limit is hit`() {
        loanRepository.createLoanResult = Result.failure(FreeLimitReachedException(10))
        val vm = viewModel()
        vm.update { it.copy(direction = LoanDirection.BORROWED, itemName = "Ladder") }

        vm.submit()

        assertNull(vm.form.value.savedRecordId)
        assertFalse(vm.form.value.isSaving)
        assertEquals(
            "You've reached the Free plan's limit of 10 active records. Upgrade to LendRecord Plus for unlimited records.",
            vm.form.value.errorMessage,
        )
    }

    @Test
    fun `submit surfaces the exception message for other failures`() {
        loanRepository.createLoanResult = Result.failure(RuntimeException("disk is full"))
        val vm = viewModel()
        vm.update { it.copy(direction = LoanDirection.LENT, itemName = "Tent") }

        vm.submit()

        assertEquals("disk is full", vm.form.value.errorMessage)
    }

    @Test
    fun `one failed photo upload does not lose the saved record`() {
        loanRepository.createLoanResult = Result.success("record-7")
        photoRepository.failUris = setOf("bad-uri")
        val vm = viewModel()
        vm.update {
            it.copy(
                direction = LoanDirection.LENT,
                itemName = "Camera",
                pendingPhotoUris = listOf("good-uri-1", "bad-uri", "good-uri-2"),
            )
        }

        vm.submit()

        assertEquals("record-7", vm.form.value.savedRecordId)
        assertNull(vm.form.value.errorMessage)
        assertEquals(
            listOf("record-7" to "good-uri-1", "record-7" to "good-uri-2"),
            photoRepository.addedPhotos,
        )
    }
}
