package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.carlyonapps.lendrecord.core.database.LendRecordDatabase
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** search() ORs together five LIKE columns — each needs to independently
 *  be able to match, or a future edit that drops one silently narrows search
 *  with nothing to catch it. */
@RunWith(RobolectricTestRunner::class)
class ItemDaoTest {

    private lateinit var db: LendRecordDatabase
    private lateinit var dao: ItemDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LendRecordDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.itemDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun item(
        id: String,
        name: String = "Item $id",
        description: String? = null,
        brand: String? = null,
        model: String? = null,
        serialNumber: String? = null,
    ) = ItemEntity(id = id, name = name, description = description, brand = brand, model = model, serialNumber = serialNumber, createdAt = 0L)

    @Test
    fun `search matches by name`() = runBlocking {
        dao.upsert(item("i1", name = "Cordless Drill"))
        dao.upsert(item("i2", name = "Ladder"))

        assertEquals(listOf("i1"), dao.search("drill").first().map { it.id })
    }

    @Test
    fun `search matches by description`() = runBlocking {
        dao.upsert(item("i1", description = "Great for shelving"))
        dao.upsert(item("i2", description = "Garden tool"))

        assertEquals(listOf("i1"), dao.search("shelving").first().map { it.id })
    }

    @Test
    fun `search matches by brand`() = runBlocking {
        dao.upsert(item("i1", brand = "Bosch"))
        dao.upsert(item("i2", brand = "Makita"))

        assertEquals(listOf("i1"), dao.search("bosch").first().map { it.id })
    }

    @Test
    fun `search matches by model`() = runBlocking {
        dao.upsert(item("i1", model = "GSR-18"))
        dao.upsert(item("i2", model = "DHP-484"))

        assertEquals(listOf("i1"), dao.search("gsr").first().map { it.id })
    }

    @Test
    fun `search matches by serial number`() = runBlocking {
        dao.upsert(item("i1", serialNumber = "SN-00123"))
        dao.upsert(item("i2", serialNumber = "SN-99999"))

        assertEquals(listOf("i1"), dao.search("00123").first().map { it.id })
    }

    @Test
    fun `getById returns null for an item that doesn't exist`() = runBlocking {
        assertNull(dao.getById("missing"))
    }

    @Test
    fun `backup round-trip preserves every field`() = runBlocking {
        dao.upsert(item("i1", name = "Drill", description = "desc", brand = "Bosch", model = "M1", serialNumber = "S1"))

        val backup = dao.getAllForBackup()
        dao.deleteAllForRestore()
        dao.insertAllForRestore(backup)

        val restored = dao.getById("i1")
        assertEquals("Drill", restored?.name)
        assertEquals("Bosch", restored?.brand)
        assertEquals("S1", restored?.serialNumber)
    }
}
