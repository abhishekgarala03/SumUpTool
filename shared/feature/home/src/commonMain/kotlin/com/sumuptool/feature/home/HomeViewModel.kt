package com.sumuptool.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.usecase.ProviderRepository
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    summaryRepository: SummaryRepository,
    providerRepository: ProviderRepository
) : ViewModel() {
    data class UiState(val recent: List<Summary> = emptyList(), val providers: Int = 0)

    val uiState: StateFlow<UiState> = summaryRepository.observeAll()
        .map { UiState(recent = it.take(10)) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiState())
}