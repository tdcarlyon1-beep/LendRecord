package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isUserDefined: Boolean = true,
    val sortOrder: Int = 0,
)

/** The built-in starter categories from Part 6.1 — seeded once on first run. */
val DEFAULT_CATEGORIES = listOf(
    "Tools & DIY", "Garden & Outdoor", "Electronics", "Household", "Books & Media",
    "Sports & Fitness", "Camping & Travel", "Automotive", "Toys & Games", "Other",
).mapIndexed { index, name ->
    CategoryEntity(id = "default_$index", name = name, isUserDefined = false, sortOrder = index)
}
