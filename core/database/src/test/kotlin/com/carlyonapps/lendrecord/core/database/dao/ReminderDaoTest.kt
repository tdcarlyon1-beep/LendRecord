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
import com.carlyonapps.lendrecord.core.database.entity.ReminderEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReminderDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: ReminderDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.reminderDao()
        runBlocking {
            db.personDao().upsert(PersonEntity(id = "p1", name = "Person", createdAt = 0L))
            db.itemDao().upsert(ItemEntity(id = "i1", name = "Item", createdAt = 0L))
            listOf("r1", "r2").forEach { id ->
                db.loanRecordDao().upsert(
                    LoanRecordEntity(
                        id = id, itemId = "i1", personId = "p1", direction = LoanDirection.LENT,
                        startDate = 0L, expectedReturnDate = null, conditionAtHandover = ItemCondition.GOOD,
                        state = LoanLifecycleState.ACTIVE, createdAt = 0L, updatedAt = 0L,
                    )
                )
            }
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `activeForLoan excludes cancelled reminders`() = runBlocking {
        dao.upsert(ReminderEntity(id = "rem1", loanRecordId = "r1", triggerAtMillis = 1000L, isCancelled = false))
        dao.upsert(ReminderEntity(id = "rem2", loanRecordId = "r1", triggerAtMillis = 2000L, isCancelled = true))

        val active = dao.activeForLoan("r1")

        assertEquals(listOf("rem1"), active.map { it.id })
    }

    @Test
    fun `activeForLoan only returns reminders for that loan`() = runBlocking {
        dao.upsert(ReminderEntity(id = "rem1", loanRecordId = "r1", triggerAtMillis = 1000L))
        dao.upsert(ReminderEntity(id = "rem2", loanRecordId = "r2", triggerAtMillis = 2000L))

        assertEquals(listOf("rem1"), dao.activeForLoan("r1").map { it.id })
        assertEquals(listOf("rem2"), dao.activeForLoan("r2").map { it.id })
    }

    @Test
    fun `cancelAllForLoan cancels every reminder for that loan but not other loans'`() = runBlocking {
        dao.upsert(ReminderEntity(id = "rem1", loanRecordId = "r1", triggerAtMillis = 1000L))
        dao.upsert(ReminderEntity(id = "rem2", loanRecordId = "r1", triggerAtMillis = 2000L))
        dao.upsert(ReminderEntity(id = "rem3", loanRecordId = "r2", triggerAtMillis = 3000L))

        dao.cancelAllForLoan("r1")

        assertEquals(emptyList<String>(), dao.activeForLoan("r1").map { it.id })
        assertEquals(listOf("rem3"), dao.activeForLoan("r2").map { it.id })
    }

    @Test
    fun `restored reminders come back as whatever cancelled state the backup held`() = runBlocking {
        dao.upsert(ReminderEntity(id = "rem1", loanRecordId = "r1", triggerAtMillis = 1000L, isCancelled = false))

        val backup = dao.getAllForBackup()
        dao.insertAllForRestore(backup.map { it.copy(isCancelled = true) })

        assertEquals(emptyList<String>(), dao.activeForLoan("r1").map { it.id })
    }
}
