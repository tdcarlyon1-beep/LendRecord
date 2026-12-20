package com.carlyonapps.lendrecord.feature.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RecordDetailViewModel(private val loanRecordId: String, private val loanRepository: LoanRepository) : ViewModel() {

    val record: StateFlow<LoanRecord?> = loanRepository.observeById(loanRecordId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun archive() { viewModelScope.launch { loanRepository.archive(loanRecordId) } }

    fun markReturned(condition: ItemCondition, allAccessoriesReturned: Boolean, missingAccessoryIds: List<String>, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            loanRepository.markReturned(
                ReturnRequest(loanRecordId, System.currentTimeMillis(), condition, allAccessoriesReturned, missingAccessoryIds, notes)
            )
            onDone()
        }
    }

    class Factory(private val loanRecordId: String, private val loanRepository: LoanRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return RecordDetailViewModel(loanRecordId, loanRepository) as T
        }
    }
}
