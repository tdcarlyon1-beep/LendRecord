package com.carlyonapps.lendrecord.feature.settings

import com.carlyonapps.lendrecord.domain.repository.PlusRequiredException
import com.carlyonapps.lendrecord.domain.repository.RestoreResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Covers SettingsViewModel's backup/restore/CSV-export state machines and
 * the restore-purchases in-progress flag — these have real branching logic
 * (several outcome states mapped from repository results/exceptions) worth
 * getting right, unlike the plain preference setters elsewhere in this
 * ViewModel, which are one-line pass-throughs and not separately tested.
 */
class SettingsViewModelTest {

    private lateinit var backupRepository: FakeBackupRepository
    private lateinit var loanRepository: FakeLoanRepository
    private lateinit var billingRepository: FakeBillingRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        backupRepository = FakeBackupRepository()
        loanRepository = FakeLoanRepository()
        billingRepository = FakeBillingRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = SettingsViewModel(
        FakeReminderPreferencesRepository(),
        FakeThemePreferencesRepository(),
        FakeAppLockPreferencesRepository(),
        backupRepository,
        loanRepository,
        billingRepository,
    )

    @Test
    fun `startBackupExport succeeds with the backup bytes`() {
        backupRepository.createBackupResult = Result.success(byteArrayOf(9, 9, 9))
        val vm = viewModel()

        vm.startBackupExport("hunter2")

        val state = vm.exportState.value as BackupExportState.Ready
        assertEquals(listOf<Byte>(9, 9, 9), state.data.toList())
    }

    @Test
    fun `startBackupExport surfaces a failure message`() {
        backupRepository.createBackupResult = Result.failure(RuntimeException("disk is full"))
        val vm = viewModel()

        vm.startBackupExport("hunter2")

        val state = vm.exportState.value as BackupExportState.Failed
        assertEquals("disk is full", state.message)
    }

    @Test
    fun `resetExportState returns to Idle`() {
        val vm = viewModel()
        vm.startBackupExport("hunter2")

        vm.resetExportState()

        assertEquals(BackupExportState.Idle, vm.exportState.value)
    }

    @Test
    fun `startBackupRestore success`() {
        backupRepository.restoreBackupResult = Result.success(RestoreResult.Success)
        val vm = viewModel()

        vm.startBackupRestore("hunter2", byteArrayOf())

        assertEquals(BackupRestoreState.Success, vm.restoreState.value)
    }

    @Test
    fun `startBackupRestore wrong password or corrupted`() {
        backupRepository.restoreBackupResult = Result.success(RestoreResult.WrongPasswordOrCorrupted)
        val vm = viewModel()

        vm.startBackupRestore("wrong", byteArrayOf())

        assertEquals(BackupRestoreState.WrongPasswordOrCorrupted, vm.restoreState.value)
    }

    @Test
    fun `startBackupRestore unsupported version carries the found version`() {
        backupRepository.restoreBackupResult = Result.success(RestoreResult.UnsupportedVersion(99))
        val vm = viewModel()

        vm.startBackupRestore("hunter2", byteArrayOf())

        val state = vm.restoreState.value as BackupRestoreState.UnsupportedVersion
        assertEquals(99, state.foundVersion)
    }

    @Test
    fun `startBackupRestore surfaces a failure message`() {
        backupRepository.restoreBackupResult = Result.failure(RuntimeException("truncated file"))
        val vm = viewModel()

        vm.startBackupRestore("hunter2", byteArrayOf())

        val state = vm.restoreState.value as BackupRestoreState.Failed
        assertEquals("truncated file", state.message)
    }

    @Test
    fun `startCsvExport succeeds with the csv text`() {
        loanRepository.exportResult = Result.success("item,person\nDrill,Alice\n")
        val vm = viewModel()

        vm.startCsvExport()

        val state = vm.csvExportState.value as CsvExportState.Ready
        assertEquals("item,person\nDrill,Alice\n", state.csv)
    }

    @Test
    fun `startCsvExport maps PlusRequiredException to RequiresPlus`() {
        loanRepository.exportResult = Result.failure(PlusRequiredException("CSV export"))
        val vm = viewModel()

        vm.startCsvExport()

        assertEquals(CsvExportState.RequiresPlus, vm.csvExportState.value)
    }

    @Test
    fun `startCsvExport surfaces a generic failure message`() {
        loanRepository.exportResult = Result.failure(RuntimeException("disk is full"))
        val vm = viewModel()

        vm.startCsvExport()

        val state = vm.csvExportState.value as CsvExportState.Failed
        assertEquals("disk is full", state.message)
    }

    @Test
    fun `restorePurchases clears the in-progress flag once the call completes`() {
        val vm = viewModel()

        vm.restorePurchases()

        // With the fake completing synchronously there's no window to
        // observe the flag mid-flight, but this still confirms the
        // `finally` block runs and leaves it cleared rather than stuck at
        // true — the bug this code guards against.
        assertTrue(!vm.restorePurchasesInProgress.value)
    }
}
