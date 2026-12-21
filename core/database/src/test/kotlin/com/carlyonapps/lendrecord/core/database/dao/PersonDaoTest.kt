package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PersonDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: PersonDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.personDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun person(id: String, name: String, isFavourite: Boolean = false, isArchived: Boolean = false) =
        PersonEntity(id = id, name = name, isFavourite = isFavourite, isArchived = isArchived, createdAt = 0L)

    @Test
    fun `observeActive excludes archived people`() = runBlocking {
        dao.upsert(person("p1", "Alice"))
        dao.upsert(person("p2", "Bob", isArchived = true))

        val results = dao.observeActive().first()

        assertEquals(listOf("p1"), results.map { it.id })
    }

    @Test
    fun `observeActive puts favourites first, then alphabetical ignoring case`() = runBlocking {
        dao.upsert(person("p1", "zara"))
        dao.upsert(person("p2", "Molly", isFavourite = true))
        dao.upsert(person("p3", "Amanda"))

        val results = dao.observeActive().first()

        assertEquals(listOf("p2", "p3", "p1"), results.map { it.id })
    }

    @Test
    fun `search matches case-insensitively and substring, excluding archived`() = runBlocking {
        dao.upsert(person("p1", "Alice Smith"))
        dao.upsert(person("p2", "Bob Jones"))
        dao.upsert(person("p3", "Alicia Archived", isArchived = true))

        val results = dao.search("ali").first()

        assertEquals(listOf("p1"), results.map { it.id })
    }

    @Test
    fun `archive sets isArchived without deleting the row`() = runBlocking {
        dao.upsert(person("p1", "Alice"))

        dao.archive("p1")

        val stillThere = dao.getById("p1")
        assertEquals(true, stillThere?.isArchived)
    }

    @Test
    fun `getById returns null for a person that doesn't exist`() = runBlocking {
        assertNull(dao.getById("missing"))
    }

    @Test
    fun `backup round-trip includes archived people that observeActive would hide`() = runBlocking {
        dao.upsert(person("p1", "Alice"))
        dao.upsert(person("p2", "Bob", isArchived = true))

        val backup = dao.getAllForBackup()
        assertEquals(2, backup.size)

        dao.deleteAllForRestore()
        dao.insertAllForRestore(backup)

        assertTrue(dao.getAllForBackup().any { it.id == "p2" && it.isArchived })
    }
}
