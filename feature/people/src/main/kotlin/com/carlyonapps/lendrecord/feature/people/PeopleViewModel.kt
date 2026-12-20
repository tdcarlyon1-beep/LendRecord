package com.carlyonapps.lendrecord.feature.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PeopleViewModel(private val personRepository: PersonRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<List<Person>> = combine(personRepository.observeActive(), query) { people, q ->
        if (q.isBlank()) people else people.filter { it.name.contains(q, true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(q: String) { query.value = q }

    fun addPerson(name: String, phone: String?, email: String?) {
        if (name.isBlank()) return
        viewModelScope.launch { personRepository.upsert(Person("", name, phone, email, null, null, null, false)) }
    }

    class Factory(private val personRepository: PersonRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return PeopleViewModel(personRepository) as T
        }
    }
}
