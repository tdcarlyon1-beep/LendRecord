package com.carlyonapps.lendrecord.feature.records

import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

/** Hand-written fake: AddRecordViewModel only reads [observeActive]. */
class FakePersonRepository(private val activePeople: List<Person> = emptyList()) : PersonRepository {
    override fun observeActive(): Flow<List<Person>> = flowOf(activePeople)
    override fun search(query: String): Flow<List<Person>> = emptyFlow()
    override fun observeById(id: String): Flow<Person?> = emptyFlow()
    override suspend fun upsert(person: Person): String = TODO("not used by AddRecordViewModelTest")
    override suspend fun archive(id: String): Unit = TODO("not used by AddRecordViewModelTest")
}
