package com.carlyonapps.lendrecord.data.di

import android.content.Context
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.DEFAULT_CATEGORIES
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct
import com.carlyonapps.lendrecord.data.repository.LoanRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.PersonRepositoryImpl
import com.carlyonapps.lendrecord.data.repository.PhotoRepositoryImpl
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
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

    val loanRepository: LoanRepository = LoanRepositoryImpl(
        loanRecordDao = database.loanRecordDao(),
        itemDao = database.itemDao(),
        personDao = database.personDao(),
        categoryDao = database.categoryDao(),
        accessoryDao = database.accessoryDao(),
        activityLogDao = database.activityLogDao(),
        isPlusOwned = { database.purchaseEntitlementDao().isOwned(EntitlementProduct.PLUS) ?: false },
    )

    init {
        externalScope.launch(Dispatchers.IO) {
            database.categoryDao().insertAll(DEFAULT_CATEGORIES)
        }
    }
}
