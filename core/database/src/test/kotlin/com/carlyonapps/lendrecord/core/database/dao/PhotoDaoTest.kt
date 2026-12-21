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
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import com.carlyonapps.lendrecord.core.database.entity.PhotoPurpose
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
class PhotoDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: PhotoDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.photoDao()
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

    private fun photo(id: String, loanRecordId: String? = "r1", personId: String? = null, createdAt: Long = 0L) =
        PhotoEntity(id = id, loanRecordId = loanRecordId, personId = personId, purpose = PhotoPurpose.ITEM, filePath = "/path/$id", createdAt = createdAt)

    @Test
    fun `observeForLoan orders oldest first`() = runBlocking {
        dao.insert(photo("p1", createdAt = 300L))
        dao.insert(photo("p2", createdAt = 100L))
        dao.insert(photo("p3", createdAt = 200L))

        val results = dao.observeForLoan("r1").first()

        assertEquals(listOf("p2", "p3", "p1"), results.map { it.id })
    }

    @Test
    fun `getById returns null for a photo that doesn't exist`() = runBlocking {
        assertNull(dao.getById("missing"))
    }

    @Test
    fun `deleteForLoan removes only that loan's photos and returns the count deleted`() = runBlocking {
        dao.insert(photo("p1", loanRecordId = "r1"))
        dao.insert(photo("p2", loanRecordId = "r1"))
        dao.insert(photo("p3", loanRecordId = null, personId = "p1"))

        val deleted = dao.deleteForLoan("r1")

        assertEquals(2, deleted)
        assertNull(dao.getById("p1"))
        assertNull(dao.getById("p2"))
        assertEquals("/path/p3", dao.getById("p3")?.filePath)
    }

    @Test
    fun `deleteById removes exactly one photo and returns 1, or 0 if missing`() = runBlocking {
        dao.insert(photo("p1"))

        assertEquals(1, dao.deleteById("p1"))
        assertEquals(0, dao.deleteById("p1"))
    }

    @Test
    fun `filePathsForLoan returns just the file paths for that loan`() = runBlocking {
        dao.insert(photo("p1", loanRecordId = "r1"))
        dao.insert(photo("p2", loanRecordId = "r1"))

        val paths = dao.filePathsForLoan("r1")

        assertEquals(setOf("/path/p1", "/path/p2"), paths.toSet())
    }

    @Test
    fun `backup round-trip preserves file paths`() = runBlocking {
        dao.insert(photo("p1"))

        val backup = dao.getAllForBackup()
        dao.deleteForLoan("r1")
        dao.insertAllForRestore(backup)

        assertEquals("/path/p1", dao.getById("p1")?.filePath)
    }
}
