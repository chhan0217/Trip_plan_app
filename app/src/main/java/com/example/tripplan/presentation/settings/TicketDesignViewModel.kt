package com.example.tripplan.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripplan.domain.repository.TicketDesign
import com.example.tripplan.domain.usecase.TicketDesignUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TicketDesignViewModel @Inject constructor(private val useCase: TicketDesignUseCase) : ViewModel() {
    val design = useCase.observe().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TicketDesign.CLASSIC)
    fun select(design: TicketDesign) { viewModelScope.launch { useCase.set(design) } }
}
