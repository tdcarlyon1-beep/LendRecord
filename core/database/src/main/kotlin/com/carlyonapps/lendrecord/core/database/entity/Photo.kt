package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PhotoPurpose { ITEM, HANDOVER_CONDITION, RETURN_CONDITION, PERSON }

/** Photo file paths only — the bytes live in app-private storage (Part 15). */
@Entity(
    tableName = "photos",
    foreignKeys = [ForeignKey(entity = LoanRecordEntity::class, parentColumns = ["id"], childColumns = ["loanRecordId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("loanRecordId")],
)
data class PhotoEntity(
    @PrimaryKey val id: String,
    val loanRecordId: String? = null,
    val personId: String? = null,
    val purpose: PhotoPurpose,
    val filePath: String,
    val createdAt: Long,
)
