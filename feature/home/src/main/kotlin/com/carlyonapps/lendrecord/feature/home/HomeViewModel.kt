package com.carlyonapps.lendrecord.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.model.DashboardSummary
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.repository.ActivityRepository
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import kotlinx.coroutines.flow.*

data class HomeUiState(
    val summary: DashboardSummary = DashboardSummary(0, 0, 0, 0),
    val dueSoon: List<LoanRecord> = emptyList(),
    val overdue: List<LoanRecord> = emptyList(),
    val recentActivity: List<ActivityEntry> = emptyList(),
    val isLoading: Boolean = true,
)

class HomeViewModel(
    private val loanRepository: LoanRepository,
    private val activityRepository: ActivityRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        loanRepository.observeDashboardSummary(),
        loanRepository.observeDueSoon(),
        loanRepository.observeOverdue(),
        activityRepository.observeRecent(limit = 5),
    ) { summary, dueSoon, overdue, recentActivity -> HomeUiState(summary, dueSoon, overdue, recentActivity, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    class Factory(
        private val loanRepository: LoanRepository,
        private val activityRepository: ActivityRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(loanRepository, activityRepository) as T
        }
    }
}
