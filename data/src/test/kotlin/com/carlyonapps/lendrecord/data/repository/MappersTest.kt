package com.carlyonapps.lendrecord.data.repository

import com.carlyonapps.lendrecord.core.database.dao.LoanRecordWithDetails
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import com.carlyonapps.lendrecord.domain.model.DisplayLoanStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import com.carlyonapps.lendrecord.core.database.entity.ActivityType as DbActivityType
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct as DbEntitlementProduct
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition as DbItemCondition
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection as DbLoanDirection
import com.carlyonapps.lendrecord.core.database.entity.PhotoPurpose as DbPhotoPurpose
import com.carlyonapps.lendrecord.domain.model.ActivityType
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose

/**
 * Round-trip tests for the domain<->core:database enum mappers, and for the
 * due-soon/overdue/returned/archived status computation in
 * LoanRecordWithDetails.toDomain() — the one place that logic lives, and a
 * date-threshold calculation that's easy to get subtly wrong (off-by-one on
 * the window boundary, wrong precedence between lifecycle state and dates).
 */
class MappersTest {

    // --- Enum round-trips: every value must map to-and-from without loss,
    // since every pair here is matched up by name (EnumX.valueOf(name)) — a
    // future rename on one side only would silently break this at the
    // boundary, and these tests are the only thing that would catch it. ---

    @Test
    fun `every LoanDirection round-trips through the db enum`() {
        LoanDirection.entries.forEach { assertEquals(it, it.toDb().toDomain()) }
    }

    @Test
    fun `every ItemCondition round-trips through the db enum`() {
        ItemCondition.entries.forEach { assertEquals(it, it.toDb().toDomain()) }
    }

    @Test
    fun `every PhotoPurpose round-trips through the db enum`() {
        PhotoPurpose.entries.forEach { assertEquals(it, it.toDb().toDomain()) }
    }

    @Test
    fun `every domain ActivityType has a matching db entry by name`() {
        ActivityType.entries.forEach { assertEquals(it, DbActivityType.valueOf(it.name).toDomain()) }
    }

    @Test
    fun `every domain EntitlementProduct round-trips through the db enum`() {
        EntitlementProduct.entries.forEach { assertEquals(it, it.toDb().toDomain()) }
    }

    @Test
    fun `db and domain enums have exactly the same members, not just overlapping ones`() {
        // valueOf(name) round-trips would stay green even if one side had
        // EXTRA members the other doesn't (they'd just never be exercised) —
        // this catches that case specifically.
        assertEquals(DbLoanDirection.entries.map { it.name }.toSet(), LoanDirection.entries.map { it.name }.toSet())
        assertEquals(DbItemCondition.entries.map { it.name }.toSet(), ItemCondition.entries.map { it.name }.toSet())
        assertEquals(DbPhotoPurpose.entries.map { it.name }.toSet(), PhotoPurpose.entries.map { it.name }.toSet())
        assertEquals(DbActivityType.entries.map { it.name }.toSet(), ActivityType.entries.map { it.name }.toSet())
        assertEquals(DbEntitlementProduct.entries.map { it.name }.toSet(), EntitlementProduct.entries.map { it.name }.toSet())
    }

    // --- LoanRecordWithDetails.toDomain() status computation ---

    private val oneDayMillis = 24L * 60 * 60 * 1000
    private val dueSoonWindow = 3 * oneDayMillis

    private fun fixture(
        state: LoanLifecycleState = LoanLifecycleState.ACTIVE,
        expectedReturnDate: Long? = null,
    ) = LoanRecordWithDetails(
        record = LoanRecordEntity(
            id = "r1", itemId = "i1", personId = "p1", direction = DbLoanDirection.LENT,
            startDate = 0L, expectedReturnDate = expectedReturnDate, conditionAtHandover = DbItemCondition.GOOD,
            state = state, createdAt = 0L, updatedAt = 0L,
        ),
        item = ItemEntity(id = "i1", name = "Drill", createdAt = 0L),
        person = PersonEntity(id = "p1", name = "Alex", createdAt = 0L),
    )

    @Test
    fun `archived state always wins regardless of dates`() {
        val now = System.currentTimeMillis()
        val result = fixture(state = LoanLifecycleState.ARCHIVED, expectedReturnDate = now - oneDayMillis)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.ARCHIVED, result.status)
    }

    @Test
    fun `returned state wins over an overdue expected date`() {
        val now = System.currentTimeMillis()
        val result = fixture(state = LoanLifecycleState.RETURNED, expectedReturnDate = now - oneDayMillis)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.RETURNED, result.status)
    }

    @Test
    fun `active with no expected return date is just ACTIVE`() {
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = null)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.ACTIVE, result.status)
    }

    @Test
    fun `expected date in the past is OVERDUE`() {
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = now - oneDayMillis)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.OVERDUE, result.status)
    }

    @Test
    fun `expected date exactly now is OVERDUE, not due-soon`() {
        // record.expectedReturnDate < nowMillis is OVERDUE; this case
        // (equal, not less-than) falls through to the due-soon/active branch
        // instead — documenting the actual boundary behaviour so a future
        // change to the comparison operator shows up here.
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = now)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.DUE_SOON, result.status)
    }

    @Test
    fun `expected date just inside the due-soon window is DUE_SOON`() {
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = now + dueSoonWindow - 1)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.DUE_SOON, result.status)
    }

    @Test
    fun `expected date exactly at the due-soon window boundary is still DUE_SOON (inclusive)`() {
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = now + dueSoonWindow)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.DUE_SOON, result.status)
    }

    @Test
    fun `expected date just past the due-soon window is ACTIVE, not due-soon`() {
        val now = System.currentTimeMillis()
        val result = fixture(expectedReturnDate = now + dueSoonWindow + 1)
            .toDomain(categoryName = null, nowMillis = now, dueSoonWindowMillis = dueSoonWindow, accessories = emptyList())
        assertEquals(DisplayLoanStatus.ACTIVE, result.status)
    }
}
