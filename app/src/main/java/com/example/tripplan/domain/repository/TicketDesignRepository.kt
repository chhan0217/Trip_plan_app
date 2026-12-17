package com.example.tripplan.domain.repository

import kotlinx.coroutines.flow.Flow

enum class TicketDesign(val label: String) { CLASSIC("클래식"), SUNSET("선셋"), NIGHT("나이트") }
interface TicketDesignRepository {
    fun observe(): Flow<TicketDesign>
    suspend fun set(design: TicketDesign)
}
