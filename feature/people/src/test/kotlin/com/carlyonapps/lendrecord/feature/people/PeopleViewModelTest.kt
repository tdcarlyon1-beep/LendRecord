package com.carlyonapps.lendrecord.feature.people

import com.carlyonapps.lendrecord.domain.model.Person
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Covers PeopleViewModel's search filtering and addPerson validation.
 *
 * uiState combines the repository's active-people flow with an internal
 * query StateFlow, so (like PersonDetailViewModel's `person`) it only
 * reflects real data once something subscribes. Here the tests keep a
 * background collector running for the whole test (via `launch`) so each
 * `setQuery` call's effect on the filtered list can actually be observed,
 * rather than just reading `.value` once.
 */
class PeopleViewModelTest {

    private lateinit var personRepository: FakePersonRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        personRepository = FakePersonRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun person(id: String, name: String) =
        Person(id, name, phone = null, email = null, address = null, photoPath = null, notes = null, isFavourite = false)

    @Test
    fun `uiState lists everyone active when the query is blank`() = runTest {
        personRepository.setActive(listOf(person("p1", "Alice"), person("p2", "Bob")))
        val vm = PeopleViewModel(personRepository)
        val results = mutableListOf<List<Person>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        assertEquals(listOf("Alice", "Bob"), results.last().map { it.name })
        job.cancel()
    }

    @Test
    fun `setQuery filters by name, case-insensitively`() = runTest {
        personRepository.setActive(listOf(person("p1", "Alice"), person("p2", "Bob"), person("p3", "Albert")))
        val vm = PeopleViewModel(personRepository)
        val results = mutableListOf<List<Person>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setQuery("AL")

        assertEquals(listOf("Alice", "Albert"), results.last().map { it.name })
        job.cancel()
    }

    @Test
    fun `setQuery back to blank restores the full list`() = runTest {
        personRepository.setActive(listOf(person("p1", "Alice"), person("p2", "Bob")))
        val vm = PeopleViewModel(personRepository)
        val results = mutableListOf<List<Person>>()
        val job = launch { vm.uiState.collect { results.add(it) } }

        vm.setQuery("bo")
        vm.setQuery("")

        assertEquals(listOf("Alice", "Bob"), results.last().map { it.name })
        job.cancel()
    }

    @Test
    fun `addPerson does nothing for a blank name`() {
        PeopleViewModel(personRepository).addPerson("   ", "0123456789", null)

        assertEquals(0, personRepository.upsertCallCount)
    }

    @Test
    fun `addPerson creates a new, non-favourite Person with a blank id`() {
        PeopleViewModel(personRepository).addPerson("Charlie", "0123456789", "charlie@example.com")

        val saved = personRepository.lastUpserted!!
        assertEquals("", saved.id)
        assertEquals("Charlie", saved.name)
        assertEquals("0123456789", saved.phone)
        assertEquals("charlie@example.com", saved.email)
        assertEquals(false, saved.isFavourite)
    }
}
