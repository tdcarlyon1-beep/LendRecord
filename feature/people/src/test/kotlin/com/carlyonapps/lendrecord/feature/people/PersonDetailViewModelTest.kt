package com.carlyonapps.lendrecord.feature.people

import com.carlyonapps.lendrecord.domain.model.Person
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Covers PersonDetailViewModel's action methods. Unlike RecordDetailViewModel,
 * toggleFavourite() and updateDetails() read `person.value` directly — and
 * since `person` is built with `.stateIn(..., SharingStarted.WhileSubscribed(5000), null)`,
 * that value only gets populated once something has actually subscribed to
 * the StateFlow (WhileSubscribed means the upstream repository flow isn't
 * collected until there's a subscriber). So tests that need a loaded person
 * first call `vm.person.first()` to trigger that subscription and let the
 * fake's value flow through — a real quirk of this sharing strategy, not an
 * artifact of the test.
 */
class PersonDetailViewModelTest {

    private lateinit var personRepository: FakePersonRepository
    private lateinit var loanRepository: FakeLoanRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        personRepository = FakePersonRepository()
        loanRepository = FakeLoanRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun samplePerson(isFavourite: Boolean = false) = Person(
        id = "p1",
        name = "Alex",
        phone = null,
        email = null,
        address = null,
        photoPath = null,
        notes = null,
        isFavourite = isFavourite,
    )

    private fun viewModel(id: String = "p1") =
        PersonDetailViewModel(id, personRepository, loanRepository)

    @Test
    fun `toggleFavourite does nothing when there's no current person`() {
        val vm = viewModel("missing-person")

        vm.toggleFavourite()

        assertEquals(0, personRepository.upsertCallCount)
    }

    @Test
    fun `toggleFavourite flips isFavourite for the loaded person`() = runTest {
        personRepository.setPerson(samplePerson(isFavourite = false))
        val vm = viewModel("p1")
        vm.person.first()

        vm.toggleFavourite()

        assertEquals(1, personRepository.upsertCallCount)
        assertTrue(personRepository.lastUpserted!!.isFavourite)
    }

    @Test
    fun `updateDetails rejects a blank name without touching the repository`() = runTest {
        personRepository.setPerson(samplePerson())
        val vm = viewModel("p1")
        vm.person.first()

        vm.updateDetails("   ", "0123456789", null, null, null)

        assertEquals(0, personRepository.upsertCallCount)
    }

    @Test
    fun `updateDetails saves the new details over the existing person`() = runTest {
        personRepository.setPerson(samplePerson())
        val vm = viewModel("p1")
        vm.person.first()

        vm.updateDetails("Alex Smith", "0123456789", "alex@example.com", "1 Main St", "Trusted neighbour")

        val saved = personRepository.lastUpserted!!
        assertEquals("Alex Smith", saved.name)
        assertEquals("0123456789", saved.phone)
        assertEquals("alex@example.com", saved.email)
        assertEquals("1 Main St", saved.address)
        assertEquals("Trusted neighbour", saved.notes)
    }

    @Test
    fun `archivePerson archives this person and calls onDone`() {
        var done = false

        viewModel("p9").archivePerson { done = true }

        assertEquals(1, personRepository.archiveCallCount)
        assertEquals("p9", personRepository.lastArchivedId)
        assertTrue(done)
    }
}
