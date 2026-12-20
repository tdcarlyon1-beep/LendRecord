package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class LoanDirection { LENT, BORROWED }

enum class ItemCondition { NEW, EXCELLENT, GOOD, FAIR, WORN, DAMAGED }

/** Part 24 record lifecycle. DUE_SOON/OVERDUE are derived from dates, not stored. */
enum class LoanLifecycleState { ACTIVE, RETURNED, ARCHIVED }

@Entity(
    tableName = "loan_records",
    foreignKeys = [
        ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PersonEntity::class, parentColumns = ["id"], childColumns = ["personId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("itemId"), Index("personId"), Index("state"), Index("expectedReturnDate")],
)
data class LoanRecordEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val personId: String,
    val direction: LoanDirection,
    val startDate: Long,
    val expectedReturnDate: Long? = null, // optional — Part 6.3
    val expectedReturnTime: String? = null,
    val conditionAtHandover: ItemCondition,
    val handoverNotes: String? = null,
    val state: LoanLifecycleState = LoanLifecycleState.ACTIVE,
    val returnedDate: Long? = null,
    val conditionOnReturn: ItemCondition? = null,
    val allAccessoriesReturned: Boolean? = null,
    val returnNotes: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
