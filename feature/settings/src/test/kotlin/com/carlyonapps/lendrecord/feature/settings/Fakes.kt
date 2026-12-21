package com.carlyonapps.lendrecord.feature.settings

import com.carlyonapps.lendrecord.domain.model.BillingConnectionState
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ProductOffer
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.domain.repository.AppLockPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.BackupRepository
import com.carlyonapps.lendrecord.domain.repository.BillingRepository
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.RestoreResult
import com.carlyonapps.lendrecord.domain.repository.ThemePreferencesRepository
import android.app.Activity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Hand-written fakes for SettingsViewModelTest — one small fake per
 *  dependency, covering only what the ViewModel actually touches. */

class FakeReminderPreferencesRepository : ReminderPreferencesRepository {
    override val enabled: Flow<Boolean> = flowOf(true)
    override val leadDays: Flow<Int> = flowOf(1)
    override suspend fun setEnabled(value: Boolean) {}
    override suspend fun setLeadDays(days: Int) {}
}

class FakeThemePreferencesRepository : ThemePreferencesRepository {
    override val themeVariant: Flow<ThemeVariant> = flowOf(ThemeVariant.NAVY)
    override val darkModePreference: Flow<DarkModePreference> = flowOf(DarkModePreference.SYSTEM)
    override suspend fun setThemeVariant(variant: ThemeVariant) {}
    override suspend fun setDarkModePreference(preference: DarkModePreference) {}
}

class FakeAppLockPreferencesRepository : AppLockPreferencesRepository {
    override val enabled: Flow<Boolean> = flowOf(false)
    override suspend fun setEnabled(value: Boolean) {}
}

class FakeBackupRepository : BackupRepository {
    /** What createBackup returns or throws next call. */
    var createBackupResult: Result<ByteArray> = Result.success(byteArrayOf(1, 2, 3))
    /** What restoreBackup returns or throws next call. */
    var restoreBackupResult: Result<RestoreResult> = Result.success(RestoreResult.Success)

    override suspend fun createBackup(password: String): ByteArray = createBackupResult.getOrThrow()
    override suspend fun restoreBackup(password: String, backupData: ByteArray): RestoreResult = restoreBackupResult.getOrThrow()
}

class FakeBillingRepository : BillingRepository {
    override val connectionState = MutableStateFlow(BillingConnectionState.CONNECTED)
    override val entitlements = MutableStateFlow<Set<EntitlementProduct>>(emptySet())
    override val availableProducts = MutableStateFlow<List<ProductOffer>>(emptyList())

    var restorePurchasesResult: Result<Unit> = Result.success(Unit)

    override fun purchase(activity: Activity, product: EntitlementProduct) {}

    override suspend fun restorePurchases() {
        restorePurchasesResult.getOrThrow()
    }
}
