package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.CategoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CategoryDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: CategoryDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.categoryDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `observeAll orders by sortOrder ascending`() = runBlocking {
        dao.upsert(CategoryEntity(id = "c1", name = "Third", sortOrder = 3))
        dao.upsert(CategoryEntity(id = "c2", name = "First", sortOrder = 1))
        dao.upsert(CategoryEntity(id = "c3", name = "Second", sortOrder = 2))

        val results = dao.observeAll().first()

        assertEquals(listOf("First", "Second", "Third"), results.map { it.name })
    }

    @Test
    fun `insertAll ignores a row whose id already exists, rather than overwriting it`() = runBlocking {
        dao.insertAll(listOf(CategoryEntity(id = "c1", name = "Original")))

        // Re-seeding the defaults on a later app start must not clobber a category
        // the user has since renamed, which is exactly what IGNORE protects against.
        dao.insertAll(listOf(CategoryEntity(id = "c1", name = "Should Not Win")))

        val results = dao.observeAll().first()
        assertEquals("Original", results.single { it.id == "c1" }.name)
    }

    @Test
    fun `upsert does overwrite an existing row, unlike insertAll`() = runBlocking {
        dao.upsert(CategoryEntity(id = "c1", name = "Original"))

        dao.upsert(CategoryEntity(id = "c1", name = "Renamed"))

        val results = dao.observeAll().first()
        assertEquals("Renamed", results.single { it.id == "c1" }.name)
    }

    @Test
    fun `restore round-trip clears existing categories first`() = runBlocking {
        dao.upsert(CategoryEntity(id = "old", name = "Old"))
        val backupSet = listOf(CategoryEntity(id = "new", name = "New"))

        dao.deleteAllForRestore()
        dao.insertAllForRestore(backupSet)

        val results = dao.getAllForBackup()
        assertEquals(listOf("new"), results.map { it.id })
    }
}
