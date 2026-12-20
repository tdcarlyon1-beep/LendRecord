package com.carlyonapps.lendrecord.feature.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PersonDetailViewModel(
    private val personId: String,
    private val personRepository: PersonRepository,
    private val loanRepository: LoanRepository,
) : ViewModel() {

    val person: StateFlow<Person?> = personRepository.observeById(personId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Every record involving this person, any state — not just currently
     *  active ones, since this is meant to be their whole history. */
    val loanHistory: StateFlow<List<LoanRecord>> = loanRepository.observeForPerson(personId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleFavourite() {
        val current = person.value ?: return
        viewModelScope.launch { personRepository.upsert(current.copy(isFavourite = !current.isFavourite)) }
    }

    fun updateDetails(name: String, phone: String?, email: String?, address: String?, notes: String?) {
        val current = person.value ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            personRepository.upsert(current.copy(name = name, phone = phone, email = email, address = address, notes = notes))
        }
    }

    fun archivePerson(onDone: () -> Unit) {
        viewModelScope.launch { personRepository.archive(personId); onDone() }
    }

    class Factory(
        private val personId: String,
        private val personRepository: PersonRepository,
        private val loanRepository: LoanRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return PersonDetailViewModel(personId, personRepository, loanRepository) as T
        }
    }
}
