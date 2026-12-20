package com.carlyonapps.lendrecord.feature.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import com.carlyonapps.lendrecord.domain.model.Photo
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose
import com.carlyonapps.lendrecord.domain.repository.ActivityRepository
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RecordDetailViewModel(
    private val loanRecordId: String,
    private val loanRepository: LoanRepository,
    private val photoRepository: PhotoRepository,
    private val activityRepository: ActivityRepository,
) : ViewModel() {

    val record: StateFlow<LoanRecord?> = loanRepository.observeById(loanRecordId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val photos: StateFlow<List<Photo>> = photoRepository.observeForLoan(loanRecordId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** This record's own history — newest first (Part 16/24 audit trail). */
    val activity: StateFlow<List<ActivityEntry>> = activityRepository.observeForLoan(loanRecordId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addPhoto(uri: String) { viewModelScope.launch { photoRepository.addPhoto(loanRecordId, PhotoPurpose.ITEM, uri) } }

    fun deletePhoto(photoId: String) { viewModelScope.launch { photoRepository.deletePhoto(photoId) } }

    fun archive() { viewModelScope.launch { loanRepository.archive(loanRecordId) } }

    fun markReturned(returnedDateMillis: Long, condition: ItemCondition, allAccessoriesReturned: Boolean, missingAccessoryIds: List<String>, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            loanRepository.markReturned(
                ReturnRequest(loanRecordId, returnedDateMillis, condition, allAccessoriesReturned, missingAccessoryIds, notes)
            )
            onDone()
        }
    }

    class Factory(
        private val loanRecordId: String,
        private val loanRepository: LoanRepository,
        private val photoRepository: PhotoRepository,
        private val activityRepository: ActivityRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return RecordDetailViewModel(loanRecordId, loanRepository, photoRepository, activityRepository) as T
        }
    }
}
