package com.carlyonapps.lendrecord.feature.people

import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

/** Hand-written fake: only the members PersonDetailViewModel calls have real
 *  behaviour, everything else is TODO so this fails loudly if a future test
 *  starts relying on it unexpectedly. */
class FakePersonRepository : PersonRepository {
    private val personFlow = MutableStateFlow<Person?>(null)
    fun setPerson(person: Person?) { personFlow.value = person }

    private val activeFlow = MutableStateFlow<List<Person>>(emptyList())
    fun setActive(people: List<Person>) { activeFlow.value = people }

    var upsertCallCount = 0
        private set
    var lastUpserted: Person? = null
        private set

    var archiveCallCount = 0
        private set
    var lastArchivedId: String? = null
        private set

    override fun observeActive(): Flow<List<Person>> = activeFlow
    override fun search(query: String): Flow<List<Person>> = emptyFlow()
    override fun observeById(id: String): Flow<Person?> = personFlow

    override suspend fun upsert(person: Person): String {
        upsertCallCount++
        lastUpserted = person
        return person.id
    }

    override suspend fun archive(id: String) {
        archiveCallCount++
        lastArchivedId = id
    }
}
