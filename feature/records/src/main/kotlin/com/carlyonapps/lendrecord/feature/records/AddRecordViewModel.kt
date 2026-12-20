package com.carlyonapps.lendrecord.feature.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.Person
import com.carlyonapps.lendrecord.domain.model.PhotoPurpose
import com.carlyonapps.lendrecord.domain.repository.FreeLimitReachedException
import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.PersonRepository
import com.carlyonapps.lendrecord.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AddRecordFormState(
    val direction: LoanDirection? = null,
    val itemName: String = "",
    val description: String = "",
    val brand: String = "",
    val model: String = "",
    val serialNumber: String = "",
    val estimatedValue: String = "",
    val existingPersonId: String? = null,
    val newPersonName: String = "",
    val newPersonPhone: String = "",
    val startDateMillis: Long = System.currentTimeMillis(),
    val expectedReturnDateMillis: Long? = null,
    val conditionAtHandover: ItemCondition = ItemCondition.GOOD,
    val handoverNotes: String = "",
    val accessories: List<String> = emptyList(),
    /** Content URIs (as strings) for photos picked/taken before the record is
     *  saved — copied into app-private storage once we have a record id. */
    val pendingPhotoUris: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val savedRecordId: String? = null,
    val errorMessage: String? = null,
)

class AddRecordViewModel(
    private val loanRepository: LoanRepository,
    private val photoRepository: PhotoRepository,
    personRepository: PersonRepository,
) : ViewModel() {

    val people: StateFlow<List<Person>> = personRepository.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _form = MutableStateFlow(AddRecordFormState())
    val form: StateFlow<AddRecordFormState> = _form

    fun update(block: (AddRecordFormState) -> AddRecordFormState) { _form.value = block(_form.value) }

    fun addPendingPhoto(uri: String) {
        _form.value = _form.value.copy(pendingPhotoUris = _form.value.pendingPhotoUris + uri)
    }

    fun removePendingPhoto(uri: String) {
        _form.value = _form.value.copy(pendingPhotoUris = _form.value.pendingPhotoUris - uri)
    }

    fun submit() {
        val f = _form.value
        val direction = f.direction ?: return
        if (f.expectedReturnDateMillis != null && f.expectedReturnDateMillis < f.startDateMillis) {
            _form.value = f.copy(errorMessage = "Expected return date can't be before the start date.")
            return
        }
        viewModelScope.launch {
            _form.value = f.copy(isSaving = true, errorMessage = null)
            val request = NewLoanRequest(
                direction = direction,
                itemName = f.itemName.trim(),
                categoryName = null,
                itemDescription = f.description.ifBlank { null },
                brand = f.brand.ifBlank { null },
                model = f.model.ifBlank { null },
                serialNumber = f.serialNumber.ifBlank { null },
                estimatedValue = f.estimatedValue.toDoubleOrNull(),
                itemNotes = null,
                existingPersonId = f.existingPersonId,
                newPersonName = if (f.existingPersonId == null) f.newPersonName.trim() else null,
                newPersonPhone = f.newPersonPhone.ifBlank { null },
                newPersonEmail = null,
                startDate = f.startDateMillis,
                expectedReturnDate = f.expectedReturnDateMillis,
                conditionAtHandover = f.conditionAtHandover,
                handoverNotes = f.handoverNotes.ifBlank { null },
                accessoryNames = f.accessories,
            )
            try {
                val id = loanRepository.createLoan(request)
                f.pendingPhotoUris.forEach { uri ->
                    try { photoRepository.addPhoto(id, PhotoPurpose.ITEM, uri) }
                    catch (e: Exception) { /* one bad photo shouldn't lose the saved record — Part 17 */ }
                }
                _form.value = _form.value.copy(isSaving = false, savedRecordId = id)
            } catch (e: FreeLimitReachedException) {
                _form.value = _form.value.copy(isSaving = false, errorMessage = "You've reached the Free plan's limit of ${e.limit} active records. Upgrade to LendRecord Plus for unlimited records.")
            } catch (e: Exception) {
                _form.value = _form.value.copy(isSaving = false, errorMessage = e.message ?: "Something went wrong saving this record.")
            }
        }
    }

    class Factory(
        private val loanRepository: LoanRepository,
        private val photoRepository: PhotoRepository,
        private val personRepository: PersonRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AddRecordViewModel(loanRepository, photoRepository, personRepository) as T
        }
    }
}
