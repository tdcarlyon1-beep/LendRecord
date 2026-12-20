package com.carlyonapps.lendrecord.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Part 17 — a one-shot snapshot refreshed on entry/pull-to-refresh rather
 *  than a live Flow (see [StatisticsSummary]'s own doc comment for why). */
class StatisticsViewModel(private val loanRepository: LoanRepository) : ViewModel() {

    private val _summary = MutableStateFlow<StatisticsSummary?>(null)
    val summary: StateFlow<StatisticsSummary?> = _summary.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _summary.value = loanRepository.getStatistics()
            _isLoading.value = false
        }
    }

    class Factory(private val loanRepository: LoanRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return StatisticsViewModel(loanRepository) as T
        }
    }
}
