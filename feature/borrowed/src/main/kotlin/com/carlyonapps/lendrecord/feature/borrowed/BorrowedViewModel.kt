package com.carlyonapps.lendrecord.feature.borrowed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import kotlinx.coroutines.flow.*

class BorrowedViewModel(loanRepository: LoanRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<List<LoanRecord>> = combine(loanRepository.observeBorrowed(), query) { records, q ->
        records.filter { it.item.name.contains(q, true) || it.person.name.contains(q, true) }
            .sortedWith(compareBy(nullsLast()) { it.expectedReturnDate })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(q: String) { query.value = q }

    class Factory(private val loanRepository: LoanRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return BorrowedViewModel(loanRepository) as T
        }
    }
}
