package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "people")
data class PersonEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val photoPath: String? = null,
    val notes: String? = null,
    val isFavourite: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long,
)
