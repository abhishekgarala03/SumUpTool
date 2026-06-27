package com.sumuptool.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: SummaryRepository
) : ViewModel() {

    data class UiState(
        val summaries: List<Summary> = emptyList(),
        val query: String = ""
    )

    val uiState: StateFlow<UiState> = repository.observeAll()
        .map { UiState(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    fun delete(id: String) = viewModelScope.launch { repository.delete(id) }
    fun setFavorite(id: String, value: Boolean) = viewModelScope.launch { repository.setFavorite(id, value) }
    fun setPinned(id: String, value: Boolean) = viewModelScope.launch { repository.setPinned(id, value) }

    suspend fun byId(id: String): Summary? = repository.get(id)
}

class SummaryDetailViewModel(
    private val repository: SummaryRepository
) : ViewModel() {
    private val _state = MutableStateFlow<Summary?>(null)
    val state: StateFlow<Summary?> = _state.asStateFlow()

    fun load(id: String) {
        viewModelScope.launch {
            _state.value = repository.get(id)
        }
    }

    fun setFavorite(id: String, value: Boolean) = viewModelScope.launch { repository.setFavorite(id, value) }
    fun setPinned(id: String, value: Boolean) = viewModelScope.launch { repository.setPinned(id, value) }
    fun delete(id: String) = viewModelScope.launch { repository.delete(id) }
    suspend fun refresh(id: String) { _state.value = repository.get(id) }
}