package com.carlyonapps.lendrecord.feature.lent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import kotlinx.coroutines.flow.*

enum class RecordFilter { ALL_ACTIVE, DUE_SOON, OVERDUE, NO_RETURN_DATE }
enum class RecordSort { NEWEST, OLDEST, ITEM_NAME, PERSON, DUE_DATE }

class LentViewModel(loanRepository: LoanRepository) : ViewModel() {
    private val filter = MutableStateFlow(RecordFilter.ALL_ACTIVE)
    private val sort = MutableStateFlow(RecordSort.DUE_DATE)
    private val query = MutableStateFlow("")

    val uiState: StateFlow<List<LoanRecord>> = combine(
        loanRepository.observeLent(), filter, sort, query,
    ) { records, f, s, q ->
        records
            .filter { r ->
                when (f) {
                    RecordFilter.ALL_ACTIVE -> true
                    RecordFilter.DUE_SOON -> r.status.name == "DUE_SOON"
                    RecordFilter.OVERDUE -> r.status.name == "OVERDUE"
                    RecordFilter.NO_RETURN_DATE -> r.expectedReturnDate == null
                }
            }
            .filter { it.item.name.contains(q, true) || it.person.name.contains(q, true) }
            .let { list ->
                when (s) {
                    RecordSort.NEWEST -> list.sortedByDescending { it.startDate }
                    RecordSort.OLDEST -> list.sortedBy { it.startDate }
                    RecordSort.ITEM_NAME -> list.sortedBy { it.item.name.lowercase() }
                    RecordSort.PERSON -> list.sortedBy { it.person.name.lowercase() }
                    RecordSort.DUE_DATE -> list.sortedWith(compareBy(nullsLast()) { it.expectedReturnDate })
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(f: RecordFilter) { filter.value = f }
    fun setSort(s: RecordSort) { sort.value = s }
    fun setQuery(q: String) { query.value = q }

    class Factory(private val loanRepository: LoanRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return LentViewModel(loanRepository) as T
        }
    }
}
