package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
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
 * Runs the hand-written SQL in LoanRecordDao against a real (in-memory)
 * Room/SQLite database on the JVM via Robolectric — no device or emulator
 * needed. This is the first DAO test in the project; unlike the pure-Kotlin
 * ViewModel tests elsewhere (which can't go wrong in the SQL itself since
 * there isn't any), these queries' WHERE clauses, joins and ORDER BY tricks
 * are exactly the kind of thing the Kotlin compiler can't catch.
 */
@RunWith(RobolectricTestRunner::class)
class LoanRecordDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: LoanRecordDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.loanRecordDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun person(id: String, name: String = "Person $id") = PersonEntity(id = id, name = name, createdAt = 0L)
    private fun item(id: String, name: String = "Item $id", estimatedValue: Double? = null) =
        ItemEntity(id = id, name = name, estimatedValue = estimatedValue, createdAt = 0L)

    private fun record(
        id: String,
        itemId: String,
        personId: String,
        direction: LoanDirection = LoanDirection.LENT,
        state: LoanLifecycleState = LoanLifecycleState.ACTIVE,
        expectedReturnDate: Long? = null,
        returnedDate: Long? = null,
        createdAt: Long = 0L,
    ) = LoanRecordEntity(
        id = id, itemId = itemId, personId = personId, direction = direction,
        startDate = 0L, expectedReturnDate = expectedReturnDate,
        conditionAtHandover = ItemCondition.GOOD, state = state, returnedDate = returnedDate,
        createdAt = createdAt, updatedAt = createdAt,
    )

    /** Inserts the person/item a record needs before the record itself, to
     *  satisfy loan_records' foreign keys. */
    private suspend fun seed(personId: String, itemId: String, estimatedValue: Double? = null) {
        db.personDao().upsert(person(personId))
        db.itemDao().upsert(item(itemId, estimatedValue = estimatedValue))
    }

    @Test
    fun `observeByDirectionAndState returns only matching records, joined with item and person`() = runBlocking {
        seed("p1", "i1")
        seed("p2", "i2")
        dao.upsert(record("r1", "i1", "p1", direction = LoanDirection.LENT, state = LoanLifecycleState.ACTIVE))
        dao.upsert(record("r2", "i2", "p2", direction = LoanDirection.BORROWED, state = LoanLifecycleState.ACTIVE))

        val results = dao.observeByDirectionAndState(LoanDirection.LENT, LoanLifecycleState.ACTIVE).first()

        assertEquals(1, results.size)
        assertEquals("r1", results[0].record.id)
        assertEquals("Item i1", results[0].item.name)
        assertEquals("Person p1", results[0].person.name)
    }

    @Test
    fun `observeByDirectionAndState orders by expected return date ascending with nulls last`() = runBlocking {
        seed("p1", "i1"); seed("p2", "i2"); seed("p3", "i3")
        dao.upsert(record("r1", "i1", "p1", expectedReturnDate = 3000L))
        dao.upsert(record("r2", "i2", "p2", expectedReturnDate = null))
        dao.upsert(record("r3", "i3", "p3", expectedReturnDate = 1000L))

        val results = dao.observeByDirectionAndState(LoanDirection.LENT, LoanLifecycleState.ACTIVE).first()

        assertEquals(listOf("r3", "r1", "r2"), results.map { it.record.id })
    }

    @Test
    fun `observeById returns null for a record that doesn't exist`() = runBlocking {
        assertNull(dao.observeById("missing").first())
    }

    @Test
    fun `observeByPersonId returns every state for that person, newest first`() = runBlocking {
        seed("p1", "i1"); seed("p1", "i2"); seed("p1", "i3")
        dao.upsert(record("r1", "i1", "p1", state = LoanLifecycleState.ARCHIVED, createdAt = 100L))
        dao.upsert(record("r2", "i2", "p1", state = LoanLifecycleState.ACTIVE, createdAt = 300L))
        dao.upsert(record("r3", "i3", "p1", state = LoanLifecycleState.RETURNED, createdAt = 200L))

        val results = dao.observeByPersonId("p1").first()

        assertEquals(listOf("r2", "r3", "r1"), results.map { it.record.id })
    }

    @Test
    fun `observeDueSoon only includes active records due within the window`() = runBlocking {
        seed("p1", "i1"); seed("p2", "i2"); seed("p3", "i3"); seed("p4", "i4")
        val now = 10_000L
        val windowEnd = 20_000L
        dao.upsert(record("due-soon", "i1", "p1", expectedReturnDate = 15_000L))
        dao.upsert(record("already-overdue", "i2", "p2", expectedReturnDate = 5_000L))
        dao.upsert(record("too-far-out", "i3", "p3", expectedReturnDate = 25_000L))
        dao.upsert(record("no-date", "i4", "p4", expectedReturnDate = null))

        val results = dao.observeDueSoon(now, windowEnd).first()

        assertEquals(listOf("due-soon"), results.map { it.record.id })
    }

    @Test
    fun `observeOverdue only includes active records past their expected return date`() = runBlocking {
        seed("p1", "i1"); seed("p2", "i2")
        val now = 10_000L
        dao.upsert(record("overdue", "i1", "p1", expectedReturnDate = 5_000L))
        dao.upsert(record("not-due-yet", "i2", "p2", expectedReturnDate = 15_000L))

        val results = dao.observeOverdue(now).first()

        assertEquals(listOf("overdue"), results.map { it.record.id })
    }

    @Test
    fun `observeOverdue excludes returned and archived records even if past their date`() = runBlocking {
        seed("p1", "i1"); seed("p2", "i2")
        val now = 10_000L
        dao.upsert(record("returned-late", "i1", "p1", state = LoanLifecycleState.RETURNED, expectedReturnDate = 5_000L))
        dao.upsert(record("archived-late", "i2", "p2", state = LoanLifecycleState.ARCHIVED, expectedReturnDate = 5_000L))

        val results = dao.observeOverdue(now).first()

        assertEquals(emptyList<String>(), results.map { it.record.id })
    }

    @Test
    fun `countReturnedOnTime treats returning exactly on the due date as on time, not late`() = runBlocking {
        seed("p1", "i1")
        dao.upsert(record("r1", "i1", "p1", state = LoanLifecycleState.RETURNED, expectedReturnDate = 1000L, returnedDate = 1000L))

        assertEquals(1, dao.countReturnedOnTime())
        assertEquals(0, dao.countReturnedLate())
    }

    @Test
    fun `countReturnedOnTime counts a record with no expected date as on time`() = runBlocking {
        seed("p1", "i1")
        dao.upsert(record("r1", "i1", "p1", state = LoanLifecycleState.RETURNED, expectedReturnDate = null, returnedDate = 5000L))

        assertEquals(1, dao.countReturnedOnTime())
        assertEquals(0, dao.countReturnedLate())
    }

    @Test
    fun `countReturnedLate counts a record returned after its due date`() = runBlocking {
        seed("p1", "i1")
        dao.upsert(record("r1", "i1", "p1", state = LoanLifecycleState.RETURNED, expectedReturnDate = 1000L, returnedDate = 2000L))

        assertEquals(0, dao.countReturnedOnTime())
        assertEquals(1, dao.countReturnedLate())
    }

    @Test
    fun `sumEstimatedValueOfActiveLentItems only counts active LENT records`() = runBlocking {
        seed("p1", "i1", estimatedValue = 100.0)
        seed("p2", "i2", estimatedValue = 50.0)
        seed("p3", "i3", estimatedValue = 999.0)
        dao.upsert(record("r1", "i1", "p1", direction = LoanDirection.LENT, state = LoanLifecycleState.ACTIVE))
        dao.upsert(record("r2", "i2", "p2", direction = LoanDirection.BORROWED, state = LoanLifecycleState.ACTIVE))
        dao.upsert(record("r3", "i3", "p3", direction = LoanDirection.LENT, state = LoanLifecycleState.RETURNED))

        assertEquals(100.0, dao.sumEstimatedValueOfActiveLentItems()!!, 0.0001)
    }

    @Test
    fun `topPeopleByLoanCount orders by count descending and respects the limit`() = runBlocking {
        seed("p1", "i1"); seed("p1", "i2"); seed("p1", "i3")
        seed("p2", "i4"); seed("p2", "i5")
        seed("p3", "i6")
        dao.upsert(record("r1", "i1", "p1")); dao.upsert(record("r2", "i2", "p1")); dao.upsert(record("r3", "i3", "p1"))
        dao.upsert(record("r4", "i4", "p2")); dao.upsert(record("r5", "i5", "p2"))
        dao.upsert(record("r6", "i6", "p3"))

        val top2 = dao.topPeopleByLoanCount(2)

        assertEquals(2, top2.size)
        assertEquals("Person p1" to 3, top2[0].personName to top2[0].loanCount)
        assertEquals("Person p2" to 2, top2[1].personName to top2[1].loanCount)
    }

    @Test
    fun `restore round-trip clears existing records and inserts the backup set`() = runBlocking {
        seed("p1", "i1")
        dao.upsert(record("old", "i1", "p1"))
        val backupSet = listOf(record("restored-1", "i1", "p1"), record("restored-2", "i1", "p1"))

        dao.deleteAllForRestore()
        dao.insertAllForRestore(backupSet)

        val all = dao.getAllForBackup()
        assertEquals(setOf("restored-1", "restored-2"), all.map { it.id }.toSet())
    }
}
