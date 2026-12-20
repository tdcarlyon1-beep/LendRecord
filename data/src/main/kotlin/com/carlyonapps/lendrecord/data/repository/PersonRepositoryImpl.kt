package com.carlyonapps.lendrecord.data.repository

import com.carlyonapps.lendrecord.core.database.dao.PersonDao
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity
import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PersonRepositoryImpl(private val personDao: PersonDao) : PersonRepository {

    override fun observeActive(): Flow<List<Person>> = personDao.observeActive().map { list -> list.map { it.toDomain() } }
    override fun search(query: String): Flow<List<Person>> = personDao.search(query).map { list -> list.map { it.toDomain() } }
    override fun observeById(id: String): Flow<Person?> = personDao.observeById(id).map { it?.toDomain() }

    override suspend fun upsert(person: Person): String {
        val id = person.id.ifBlank { UUID.randomUUID().toString() }
        personDao.upsert(
            PersonEntity(
                id = id, name = person.name, phone = person.phone, email = person.email,
                address = person.address, photoPath = person.photoPath, notes = person.notes,
                isFavourite = person.isFavourite, createdAt = System.currentTimeMillis(),
            )
        )
        return id
    }

    // People are archived, never hard-deleted, so their loan history is never lost (Part 10).
    override suspend fun archive(id: String) = personDao.archive(id)
}
