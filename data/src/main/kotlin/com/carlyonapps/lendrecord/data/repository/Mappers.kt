package com.carlyonapps.lendrecord.data.repository

import com.carlyonapps.lendrecord.core.database.dao.LoanRecordWithDetails
import com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import com.carlyonapps.lendrecord.core.database.entity.PhotoEntity
import com.carlyonapps.lendrecord.domain.model.*
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection as DbDirection
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition as DbCondition
import com.carlyonapps.lendrecord.core.database.entity.PhotoPurpose as DbPhotoPurpose
import com.carlyonapps.lendrecord.core.database.entity.ActivityType as DbActivityType
import com.carlyonapps.lendrecord.core.database.entity.EntitlementProduct as DbEntitlementProduct

fun DbDirection.toDomain() = if (this == DbDirection.LENT) LoanDirection.LENT else LoanDirection.BORROWED
fun LoanDirection.toDb() = if (this == LoanDirection.LENT) DbDirection.LENT else DbDirection.BORROWED
fun DbCondition.toDomain() = ItemCondition.valueOf(name)
fun ItemCondition.toDb() = DbCondition.valueOf(name)
fun DbPhotoPurpose.toDomain() = PhotoPurpose.valueOf(name)
fun PhotoPurpose.toDb() = DbPhotoPurpose.valueOf(name)
fun DbActivityType.toDomain() = ActivityType.valueOf(name)
fun DbEntitlementProduct.toDomain() = EntitlementProduct.valueOf(name)
fun EntitlementProduct.toDb() = DbEntitlementProduct.valueOf(name)

fun PersonEntity.toDomain() = Person(id, name, phone, email, address, photoPath, notes, isFavourite)
fun ItemEntity.toDomain(categoryName: String?) = Item(id, name, categoryName, description, brand, model, serialNumber, estimatedValue, notes)
fun AccessoryEntity.toDomain() = Accessory(id, name, isReturned)
fun PhotoEntity.toDomain() = Photo(id, filePath, purpose.toDomain(), createdAt)

/** Due-soon / overdue are derived here from the current clock — never stored (Part 24). */
fun LoanRecordWithDetails.toDomain(categoryName: String?, nowMillis: Long, dueSoonWindowMillis: Long, accessories: List<Accessory>): LoanRecord {
    // Captured to a local val so Kotlin can smart-cast it to non-null Long across the
    // later branches below — it won't smart-cast a chained property access like
    // record.expectedReturnDate across separate `when` branches, even after a null check.
    val expectedReturnDate = record.expectedReturnDate
    val status = when {
        record.state == LoanLifecycleState.ARCHIVED -> DisplayLoanStatus.ARCHIVED
        record.state == LoanLifecycleState.RETURNED -> DisplayLoanStatus.RETURNED
        expectedReturnDate == null -> DisplayLoanStatus.ACTIVE
        expectedReturnDate < nowMillis -> DisplayLoanStatus.OVERDUE
        expectedReturnDate <= nowMillis + dueSoonWindowMillis -> DisplayLoanStatus.DUE_SOON
        else -> DisplayLoanStatus.ACTIVE
    }
    return LoanRecord(
        id = record.id,
        item = item.toDomain(categoryName),
        person = person.toDomain(),
        direction = record.direction.toDomain(),
        startDate = record.startDate,
        expectedReturnDate = record.expectedReturnDate,
        conditionAtHandover = record.conditionAtHandover.toDomain(),
        handoverNotes = record.handoverNotes,
        accessories = accessories,
        status = status,
        returnedDate = record.returnedDate,
    )
}
