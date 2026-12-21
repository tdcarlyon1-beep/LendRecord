package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccessoryDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: AccessoryDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.accessoryDao()

        // One loan record every accessory in this file hangs off.
        runBlocking {
            db.personDao().upsert(PersonEntity(id = "p1", name = "Person", createdAt = 0L))
            db.itemDao().upsert(ItemEntity(id = "i1", name = "Item", createdAt = 0L))
            db.loanRecordDao().upsert(
                LoanRecordEntity(
                    id = "r1", itemId = "i1", personId = "p1", direction = LoanDirection.LENT,
                    startDate = 0L, expectedReturnDate = null, conditionAtHandover = ItemCondition.GOOD,
                    state = LoanLifecycleState.ACTIVE, createdAt = 0L, updatedAt = 0L,
                )
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `observeForLoan returns only accessories for that loan`() = runBlocking {
        dao.upsertAll(listOf(
            AccessoryEntity(id = "a1", loanRecordId = "r1", name = "Charger"),
            AccessoryEntity(id = "a2", loanRecordId = "r1", name = "Case"),
        ))

        val results = dao.observeForLoan("r1").first()

        assertEquals(setOf("Charger", "Case"), results.map { it.name }.toSet())
    }

    @Test
    fun `setReturned updates only the targeted accessory`() = runBlocking {
        dao.upsertAll(listOf(
            AccessoryEntity(id = "a1", loanRecordId = "r1", name = "Charger"),
            AccessoryEntity(id = "a2", loanRecordId = "r1", name = "Case"),
        ))

        dao.setReturned("a1", true)

        val results = dao.observeForLoan("r1").first().associateBy { it.id }
        assertEquals(true, results["a1"]?.isReturned)
        assertEquals(false, results["a2"]?.isReturned)
    }

    @Test
    fun `backup round-trip preserves returned state`() = runBlocking {
        dao.upsertAll(listOf(AccessoryEntity(id = "a1", loanRecordId = "r1", name = "Charger", isReturned = true)))

        val backup = dao.getAllForBackup()
        dao.insertAllForRestore(backup)

        val restored = dao.observeForLoan("r1").first().single()
        assertEquals(true, restored.isReturned)
    }
}
