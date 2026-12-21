package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity
import com.carlyonapps.lendrecord.core.database.entity.ActivityType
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * ActivityLogDao's observeRecentWithNames() is a hand-written LEFT JOIN that
 * resolves the item name via loan_records and the person name directly via
 * personId — nothing the Kotlin compiler checks, so it gets its own
 * in-memory-database test the same way LoanRecordDao did.
 */
@RunWith(RobolectricTestRunner::class)
class ActivityLogDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: ActivityLogDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.activityLogDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun seedPerson(id: String, name: String = "Person $id") =
        db.personDao().upsert(PersonEntity(id = id, name = name, createdAt = 0L))

    private suspend fun seedItem(id: String, name: String = "Item $id") =
        db.itemDao().upsert(ItemEntity(id = id, name = name, createdAt = 0L))

    private suspend fun seedRecord(id: String, itemId: String, personId: String) =
        db.loanRecordDao().upsert(
            LoanRecordEntity(
                id = id, itemId = itemId, personId = personId, direction = LoanDirection.LENT,
                startDate = 0L, expectedReturnDate = null, conditionAtHandover = ItemCondition.GOOD,
                state = LoanLifecycleState.ACTIVE, createdAt = 0L, updatedAt = 0L,
            )
        )

    private fun entry(
        id: String,
        loanRecordId: String? = null,
        personId: String? = null,
        type: ActivityType = ActivityType.OTHER,
        timestamp: Long = 0L,
    ) = ActivityLogEntryEntity(id = id, loanRecordId = loanRecordId, personId = personId, type = type, timestamp = timestamp)

    @Test
    fun `observeForLoan returns only that loan's entries, newest first`() = runBlocking {
        seedPerson("p1"); seedItem("i1"); seedRecord("r1", "i1", "p1")
        seedPerson("p2"); seedItem("i2"); seedRecord("r2", "i2", "p2")
        dao.insert(entry("e1", loanRecordId = "r1", timestamp = 100L))
        dao.insert(entry("e2", loanRecordId = "r1", timestamp = 300L))
        dao.insert(entry("e3", loanRecordId = "r2", timestamp = 200L))

        val results = dao.observeForLoan("r1").first()

        assertEquals(listOf("e2", "e1"), results.map { it.id })
    }

    @Test
    fun `observeRecent orders newest first and respects the limit`() = runBlocking {
        dao.insert(entry("e1", timestamp = 100L))
        dao.insert(entry("e2", timestamp = 300L))
        dao.insert(entry("e3", timestamp = 200L))

        val results = dao.observeRecent(limit = 2).first()

        assertEquals(listOf("e2", "e3"), results.map { it.id })
    }

    @Test
    fun `observeRecentWithNames resolves item name via the loan record and person name directly`() = runBlocking {
        seedPerson("p1", "Alice"); seedItem("i1", "Drill"); seedRecord("r1", "i1", "p1")
        dao.insert(entry("e1", loanRecordId = "r1", personId = "p1", type = ActivityType.ITEM_HANDED_OVER, timestamp = 100L))

        val row = dao.observeRecentWithNames(limit = 10).first().single()

        assertEquals("Drill", row.itemName)
        assertEquals("Alice", row.personName)
        assertEquals(ActivityType.ITEM_HANDED_OVER, row.type)
    }

    @Test
    fun `observeRecentWithNames leaves names null when the entry has no loan record or person`() = runBlocking {
        dao.insert(entry("e1", loanRecordId = null, personId = null, type = ActivityType.OTHER, timestamp = 100L))

        val row = dao.observeRecentWithNames(limit = 10).first().single()

        assertNull(row.itemName)
        assertNull(row.personName)
    }

    @Test
    fun `observeRecentWithNames orders newest first across unrelated entries`() = runBlocking {
        seedPerson("p1"); seedItem("i1"); seedRecord("r1", "i1", "p1")
        dao.insert(entry("old", loanRecordId = "r1", timestamp = 100L))
        dao.insert(entry("new", loanRecordId = "r1", timestamp = 500L))
        dao.insert(entry("middle", timestamp = 300L))

        val results = dao.observeRecentWithNames(limit = 10).first()

        assertEquals(listOf("new", "middle", "old"), results.map { it.id })
    }
}
