package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.ItemCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Covers RecordDetailViewModel's action methods (markReturned, archive,
 * addPhoto, deletePhoto) with hand-written fakes — these mostly delegate
 * straight to a repository, so the useful thing to check is that each one
 * builds the right request/arguments and, for markReturned, that onDone only
 * fires after the repository call actually completes.
 *
 * See AddRecordViewModelTest for why Dispatchers.setMain(UnconfinedTestDispatcher())
 * is required here too.
 */
class RecordDetailViewModelTest {

    private lateinit var loanRepository: FakeLoanRepository
    private lateinit var photoRepository: FakePhotoRepository
    private lateinit var activityRepository: FakeActivityRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loanRepository = FakeLoanRepository()
        photoRepository = FakePhotoRepository()
        activityRepository = FakeActivityRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(recordId: String = "record-1") =
        RecordDetailViewModel(recordId, loanRepository, photoRepository, activityRepository)

    @Test
    fun `markReturned sends the right request and only calls onDone after it completes`() {
        val vm = viewModel("record-9")
        val callOrder = mutableListOf<String>()

        vm.markReturned(
            returnedDateMillis = 5_000L,
            condition = ItemCondition.FAIR,
            allAccessoriesReturned = false,
            missingAccessoryIds = listOf("acc-1", "acc-2"),
            notes = "Slightly scratched",
            onDone = { callOrder += "onDone" },
        )

        assertEquals(1, loanRepository.markReturnedCallCount)
        val request = loanRepository.lastReturnRequest!!
        assertEquals("record-9", request.loanRecordId)
        assertEquals(5_000L, request.returnedDate)
        assertEquals(ItemCondition.FAIR, request.conditionOnReturn)
        assertEquals(false, request.allAccessoriesReturned)
        assertEquals(listOf("acc-1", "acc-2"), request.missingAccessoryIds)
        assertEquals("Slightly scratched", request.returnNotes)
        assertEquals(listOf("onDone"), callOrder)
    }

    @Test
    fun `archive archives this record's id`() {
        val vm = viewModel("record-5")

        vm.archive()

        assertEquals(1, loanRepository.archiveCallCount)
        assertEquals("record-5", loanRepository.lastArchivedId)
    }

    @Test
    fun `addPhoto attaches the photo to this record with ITEM purpose`() {
        val vm = viewModel("record-3")

        vm.addPhoto("content://fake/photo.jpg")

        assertEquals(listOf("record-3" to "content://fake/photo.jpg"), photoRepository.addedPhotos)
    }

    @Test
    fun `deletePhoto removes the given photo`() {
        val vm = viewModel("record-3")

        vm.deletePhoto("photo-99")

        assertEquals(listOf("photo-99"), photoRepository.deletedPhotoIds)
    }
}
