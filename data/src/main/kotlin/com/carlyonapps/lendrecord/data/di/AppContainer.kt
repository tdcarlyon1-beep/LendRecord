package com.carlyonapps.lendrecord.data.di

import android.content.Context
import com.carlyonapps.lendrecord.core.billing.LendRecordBillingClient
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.DEFAULT_CATEGORIES
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct
import com.carlyonapps.lendrecord.data.datastore.DataStoreAppLockPreferencesRepository
import com.carlyonapps.lendrecord.data.datastore.DataStoreReminderPreferencesRepository
import com.carlyonapps.lendrecord.data.datastore.DataStoreThemePreferencesRepository
import com.carlyonapps.lendrecord.data.reminders.WorkManagerReminderScheduler
import com.carlyonapps.lendrecord.data.repository.ActivityRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.BackupRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.BillingRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.LoanRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.PersonRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.PhotoRepositoryImpl
import com.carlyonapps.lendrecord.domain.repository.ActivityRepository
import com.carlyonapps.lendrecord.domain.repository.AppLockPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.BackupRepository
import com.carlyonapps.lendrecord.domain.repository.BillingRepository
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.ThemePreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * A small, explicit, hand-written composition root instead of a DI framework.
 * For a project this size that's a deliberate simplification (not a spec
 * requirement either way) — swap for Hilt later if the app grows past this.
 */
class AppContainer(context: Context, externalScope: CoroutineScope) {
    private val database = LendRecordDatabase.getInstance(context)

    private val appContext = context.applicationContext

    val personRepository: PersonRepository = PersonRepositoryImpl(database.personDao())

    val photoRepository: PhotoRepository = PhotoRepositoryImpl(appContext, database.photoDao())

    val activityRepository: ActivityRepository = ActivityRepositoryImpl(database.activityLogDao())

    val reminderPreferencesRepository: ReminderPreferencesRepository = DataStoreReminderPreferencesRepository(appContext)

    val themePreferencesRepository: ThemePreferencesRepository = DataStoreThemePreferencesRepository(appContext)

    val appLockPreferencesRepository: AppLockPreferencesRepository = DataStoreAppLockPreferencesRepository(appContext)

    private val reminderScheduler = WorkManagerReminderScheduler(
        appContext = appContext,
        reminderDao = database.reminderDao(),
        reminderPreferences = reminderPreferencesRepository,
    )

    val loanRepository: LoanRepository = LoanRepositoryImpl(
        loanRecordDao = database.loanRecordDao(),
        itemDao = database.itemDao(),
        personDao = database.personDao(),
        categoryDao = database.categoryDao(),
        accessoryDao = database.accessoryDao(),
        activityLogDao = database.activityLogDao(),
        reminderScheduler = reminderScheduler,
        isPlusOwned = { database.purchaseEntitlementDao().isOwned(EntitlementProduct.PLUS) ?: false },
    )

    val backupRepository: BackupRepository = BackupRepositoryImpl(
        appContext = appContext,
        database = database,
        reminderScheduler = reminderScheduler,
    )

    val billingRepository: BillingRepository = BillingRepositoryImpl(
        billingClient = LendRecordBillingClient(appContext),
        entitlementDao = database.purchaseEntitlementDao(),
        externalScope = externalScope,
    )

    init {
        externalScope.launch(Dispatchers.IO) {
            database.categoryDao().insertAll(DEFAULT_CATEGORIES)
        }
    }
}
