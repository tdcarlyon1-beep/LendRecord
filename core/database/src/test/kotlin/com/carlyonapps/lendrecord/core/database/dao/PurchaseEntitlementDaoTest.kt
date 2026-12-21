package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct
import com.carlyonapps.lendrecord.core.database.entity.PurchaseEntitlementEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PurchaseEntitlementDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: PurchaseEntitlementDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.purchaseEntitlementDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `isOwned returns null for a product never recorded`() = runBlocking {
        assertNull(dao.isOwned(EntitlementProduct.PLUS))
    }

    @Test
    fun `isOwned reflects what was upserted`() = runBlocking {
        dao.upsert(PurchaseEntitlementEntity(product = EntitlementProduct.REMOVE_ADS, isOwned = true, lastVerifiedAt = 1000L))

        assertEquals(true, dao.isOwned(EntitlementProduct.REMOVE_ADS))
        assertNull(dao.isOwned(EntitlementProduct.PLUS))
    }

    @Test
    fun `upsert on the same product replaces the previous row rather than duplicating it`() = runBlocking {
        dao.upsert(PurchaseEntitlementEntity(product = EntitlementProduct.PLUS, isOwned = false, lastVerifiedAt = 1000L))
        dao.upsert(PurchaseEntitlementEntity(product = EntitlementProduct.PLUS, isOwned = true, lastVerifiedAt = 2000L))

        val all = dao.observeAll().first()

        assertEquals(1, all.size)
        assertEquals(true, all.single().isOwned)
        assertEquals(2000L, all.single().lastVerifiedAt)
    }
}
