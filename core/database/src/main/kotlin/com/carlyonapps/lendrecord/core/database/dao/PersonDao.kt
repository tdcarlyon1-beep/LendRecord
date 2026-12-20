package com.carlyonapps.lendrecord.core.database.dao

import androidx.room.*
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM people WHERE isArchived = 0 ORDER BY isFavourite DESC, name COLLATE NOCASE ASC")
    fun observeActive(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people WHERE name LIKE '%' || :query || '%' AND isArchived = 0")
    fun search(query: String): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people WHERE id = :id")
    fun observeById(id: String): Flow<PersonEntity?>

    @Query("SELECT * FROM people WHERE id = :id")
    suspend fun getById(id: String): PersonEntity?

    @Upsert
    suspend fun upsert(person: PersonEntity)

    // People are archived, never hard-deleted by default — Part 10 referential
    // integrity requirement (their loan history must survive).
    @Query("UPDATE people SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: String)

    // --- Part 19.6: encrypted manual backup/restore ---------------------------
    // Unfiltered, unlike observeActive() — a backup must also capture archived
    // people, or restoring would silently lose them.

    @Query("SELECT * FROM people")
    suspend fun getAllForBackup(): List<PersonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(people: List<PersonEntity>)

    @Query("DELETE FROM people")
    suspend fun deleteAllForRestore()
}
