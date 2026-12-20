package com.carlyonapps.lendrecord.feature.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.BillingConnectionState
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ProductOffer
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.domain.repository.AppLockPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.BackupRepository
import com.carlyonapps.lendrecord.domain.repository.BillingRepository
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.PlusRequiredException
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.RestoreResult
import com.carlyonapps.lendrecord.domain.repository.ThemePreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Part 19.6 backup/restore states. */
sealed class BackupExportState {
    data object Idle : BackupExportState()
    data object InProgress : BackupExportState()
    data class Ready(val data: ByteArray) : BackupExportState()
    data class Failed(val message: String) : BackupExportState()
}

sealed class BackupRestoreState {
    data object Idle : BackupRestoreState()
    data object InProgress : BackupRestoreState()
    data object Success : BackupRestoreState()
    data object WrongPasswordOrCorrupted : BackupRestoreState()
    data class UnsupportedVersion(val foundVersion: Int) : BackupRestoreState()
    data class Failed(val message: String) : BackupRestoreState()
}

/** CSV export states — a plain-text spreadsheet export, separate from the
 *  encrypted backup above. */
sealed class CsvExportState {
    data object Idle : CsvExportState()
    data object InProgress : CsvExportState()
    data class Ready(val csv: String) : CsvExportState()
    data object RequiresPlus : CsvExportState()
    data class Failed(val message: String) : CsvExportState()
}

class SettingsViewModel(
    private val reminderPreferences: ReminderPreferencesRepository,
    private val themePreferences: ThemePreferencesRepository,
    private val appLockPreferences: AppLockPreferencesRepository,
    private val backupRepository: BackupRepository,
    private val loanRepository: LoanRepository,
    private val billingRepository: BillingRepository,
) : ViewModel() {

    val remindersEnabled: StateFlow<Boolean> =
        reminderPreferences.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val reminderLeadDays: StateFlow<Int> =
        reminderPreferences.leadDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val themeVariant: StateFlow<ThemeVariant> =
        themePreferences.themeVariant.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeVariant.NAVY)

    val darkModePreference: StateFlow<DarkModePreference> =
        themePreferences.darkModePreference.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DarkModePreference.SYSTEM)

    val appLockEnabled: StateFlow<Boolean> =
        appLockPreferences.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _exportState = MutableStateFlow<BackupExportState>(BackupExportState.Idle)
    val exportState: StateFlow<BackupExportState> = _exportState.asStateFlow()

    private val _restoreState = MutableStateFlow<BackupRestoreState>(BackupRestoreState.Idle)
    val restoreState: StateFlow<BackupRestoreState> = _restoreState.asStateFlow()

    private val _csvExportState = MutableStateFlow<CsvExportState>(CsvExportState.Idle)
    val csvExportState: StateFlow<CsvExportState> = _csvExportState.asStateFlow()

    // Part 20.4: Google Play Billing. billingRepository's StateFlows are
    // already application-scoped (see AppContainer), so these just expose
    // them directly rather than re-wrapping with stateIn.
    val billingConnectionState: StateFlow<BillingConnectionState> = billingRepository.connectionState
    val ownedEntitlements: StateFlow<Set<EntitlementProduct>> = billingRepository.entitlements
    val availableProducts: StateFlow<List<ProductOffer>> = billingRepository.availableProducts

    private val _restorePurchasesInProgress = MutableStateFlow(false)
    val restorePurchasesInProgress: StateFlow<Boolean> = _restorePurchasesInProgress.asStateFlow()

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { reminderPreferences.setEnabled(enabled) }
    }

    fun setReminderLeadDays(days: Int) {
        viewModelScope.launch { reminderPreferences.setLeadDays(days) }
    }

    fun setThemeVariant(variant: ThemeVariant) {
        viewModelScope.launch { themePreferences.setThemeVariant(variant) }
    }

    fun setDarkModePreference(preference: DarkModePreference) {
        viewModelScope.launch { themePreferences.setDarkModePreference(preference) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch { appLockPreferences.setEnabled(enabled) }
    }

    fun startBackupExport(password: String) {
        _exportState.value = BackupExportState.InProgress
        viewModelScope.launch {
            _exportState.value = try {
                BackupExportState.Ready(backupRepository.createBackup(password))
            } catch (e: Exception) {
                BackupExportState.Failed(e.message ?: "Couldn't create the backup.")
            }
        }
    }

    fun resetExportState() {
        _exportState.value = BackupExportState.Idle
    }

    fun startBackupRestore(password: String, backupData: ByteArray) {
        _restoreState.value = BackupRestoreState.InProgress
        viewModelScope.launch {
            _restoreState.value = try {
                when (val result = backupRepository.restoreBackup(password, backupData)) {
                    is RestoreResult.Success -> BackupRestoreState.Success
                    is RestoreResult.WrongPasswordOrCorrupted -> BackupRestoreState.WrongPasswordOrCorrupted
                    is RestoreResult.UnsupportedVersion -> BackupRestoreState.UnsupportedVersion(result.foundVersion)
                }
            } catch (e: Exception) {
                BackupRestoreState.Failed(e.message ?: "Couldn't restore that backup.")
            }
        }
    }

    fun resetRestoreState() {
        _restoreState.value = BackupRestoreState.Idle
    }

    fun startCsvExport() {
        _csvExportState.value = CsvExportState.InProgress
        viewModelScope.launch {
            _csvExportState.value = try {
                CsvExportState.Ready(loanRepository.exportLoanRecordsCsv())
            } catch (e: PlusRequiredException) {
                CsvExportState.RequiresPlus
            } catch (e: Exception) {
                CsvExportState.Failed(e.message ?: "Couldn't export your records.")
            }
        }
    }

    fun resetCsvExportState() {
        _csvExportState.value = CsvExportState.Idle
    }

    fun purchase(activity: Activity, product: EntitlementProduct) {
        billingRepository.purchase(activity, product)
    }

    fun restorePurchases() {
        _restorePurchasesInProgress.value = true
        viewModelScope.launch {
            try {
                billingRepository.restorePurchases()
            } finally {
                _restorePurchasesInProgress.value = false
            }
        }
    }

    class Factory(
        private val reminderPreferences: ReminderPreferencesRepository,
        private val themePreferences: ThemePreferencesRepository,
        private val appLockPreferences: AppLockPreferencesRepository,
        private val backupRepository: BackupRepository,
        private val loanRepository: LoanRepository,
        private val billingRepository: BillingRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(reminderPreferences, themePreferences, appLockPreferences, backupRepository, loanRepository, billingRepository) as T
        }
    }
}
