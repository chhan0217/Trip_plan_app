package com.example.tripplan.domain.usecase

import com.example.tripplan.domain.repository.TicketDesign
import com.example.tripplan.domain.repository.TicketDesignRepository
import javax.inject.Inject

class TicketDesignUseCase @Inject constructor(private val repository: TicketDesignRepository) {
    fun observe() = repository.observe()
    suspend fun set(design: TicketDesign) = repository.set(design)
}
