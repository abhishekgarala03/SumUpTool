package com.sumuptool.feature.providers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sumuptool.domain.model.ModelInfo
import com.sumuptool.domain.model.Provider
import com.sumuptool.domain.usecase.ModelRepository
import com.sumuptool.domain.usecase.ProviderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages the list of providers, models, and connection tests.
 */
class ProvidersViewModel(
    private val providerRepository: ProviderRepository,
    private val modelRepository: ModelRepository
) : ViewModel() {

    data class UiState(
        val providers: List<Provider> = emptyList(),
        val modelsByProvider: Map<String, List<ModelInfo>> = emptyMap(),
        val testingConnection: Boolean = false,
        val error: String? = null
    )

    private val testing = MutableStateFlow(false)
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> = combine(
        providerRepository.observe(),
        testing,
        errorState
    ) { providers, isTesting, error ->
        UiState(providers = providers, testingConnection = isTesting, error = error)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    fun addProvider(provider: Provider, apiKey: String) = viewModelScope.launch {
        providerRepository.upsert(provider)
        providerRepository.setApiKey(provider.id, apiKey)
    }

    fun updateProvider(provider: Provider, apiKey: String?) = viewModelScope.launch {
        providerRepository.upsert(provider)
        if (apiKey != null) {
            providerRepository.setApiKey(provider.id, apiKey)
        }
    }

    fun deleteProvider(id: String) = viewModelScope.launch {
        providerRepository.delete(id)
    }

    fun setEnabled(id: String, enabled: Boolean) = viewModelScope.launch {
        providerRepository.setEnabled(id, enabled)
    }

    suspend fun loadConfig(id: String) = providerRepository.getConfig(id)

    fun getApiKey(id: String): String? {
        // Since it's a suspend call in repository but we need it for initial state in UI,
        // we usually would fetch it when the screen opens or handle it via a state.
        // For simplicity, we can let the UI call a separate fetch if needed, 
        // but here we'll just return null to indicate it's not pre-fetched synchronously.
        return null 
    }

    fun testConnection(id: String) = viewModelScope.launch {
        testing.value = true
        errorState.value = null
        val cfg = providerRepository.getConfig(id)
        errorState.value = when {
            cfg == null -> "Provider not found"
            cfg.apiKey.isBlank() -> "API key is missing"
            !cfg.provider.baseUrl.startsWith("http") -> "Invalid base URL"
            else -> null
        }
        testing.value = false
    }

    fun clearError() { errorState.value = null }
}