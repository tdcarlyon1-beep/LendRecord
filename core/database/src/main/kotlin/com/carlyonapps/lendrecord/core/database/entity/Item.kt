package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * The physical possession itself, separate from any one loan of it (Part 24),
 * so the same item can be lent out multiple times over its life without
 * losing its own identity, photos or history.
 */
@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("categoryId")],
)
data class ItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String? = null,
    val description: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val serialNumber: String? = null,
    val estimatedValue: Double? = null,
    val notes: String? = null,
    val createdAt: Long,
)
