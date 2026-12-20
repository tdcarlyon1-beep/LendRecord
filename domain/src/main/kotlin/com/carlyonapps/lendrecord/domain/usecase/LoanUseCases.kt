package com.carlyonapps.lendrecord.domain.usecase

import com.carlyonapps.lendrecord.domain.repository.LoanRepository
import com.carlyonapps.lendrecord.domain.repository.NewLoanRequest
import com.carlyonapps.lendrecord.domain.repository.ReturnRequest

class CreateLoanRecordUseCase(private val repository: LoanRepository) {
    suspend operator fun invoke(request: NewLoanRequest): Result<String> = runCatching {
        require(request.itemName.isNotBlank()) { "Item name is required" }
        require(request.existingPersonId != null || !request.newPersonName.isNullOrBlank()) { "Person is required" }
        repository.createLoan(request)
    }
}

class MarkReturnedUseCase(private val repository: LoanRepository) {
    suspend operator fun invoke(request: ReturnRequest): Result<Unit> = runCatching {
        repository.markReturned(request)
    }
}
