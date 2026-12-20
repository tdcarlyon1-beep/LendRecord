package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Upsert
    suspend fun upsert(item: ItemEntity)

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: String): ItemEntity?

    @Query("SELECT * FROM items WHERE id = :id")
    fun observeById(id: String): Flow<ItemEntity?>

    @Query(
        "SELECT * FROM items WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' " +
        "OR brand LIKE '%' || :query || '%' OR model LIKE '%' || :query || '%' OR serialNumber LIKE '%' || :query || '%'"
    )
    fun search(query: String): Flow<List<ItemEntity>>

    // --- Part 19.6: encrypted manual backup/restore ---------------------------

    @Query("SELECT * FROM items")
    suspend fun getAllForBackup(): List<ItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(items: List<ItemEntity>)

    @Query("DELETE FROM items")
    suspend fun deleteAllForRestore()
}
