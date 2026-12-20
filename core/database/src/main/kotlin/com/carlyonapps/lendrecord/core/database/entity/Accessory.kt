package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Each accessory tracks its own returned state independently (Part 6.4). */
@Entity(
    tableName = "accessories",
    foreignKeys = [ForeignKey(entity = LoanRecordEntity::class, parentColumns = ["id"], childColumns = ["loanRecordId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("loanRecordId")],
)
data class AccessoryEntity(
    @PrimaryKey val id: String,
    val loanRecordId: String,
    val name: String,
    val isReturned: Boolean = false,
)
