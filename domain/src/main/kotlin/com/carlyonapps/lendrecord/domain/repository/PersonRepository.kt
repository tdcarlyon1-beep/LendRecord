package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.Person
import kotlinx.coroutines.flow.Flow

interface PersonRepository {
    fun observeActive(): Flow<List<Person>>
    fun search(query: String): Flow<List<Person>>
    fun observeById(id: String): Flow<Person?>
    suspend fun upsert(person: Person): String
    suspend fun archive(id: String)
}
