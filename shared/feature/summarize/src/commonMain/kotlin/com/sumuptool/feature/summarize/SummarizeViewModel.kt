package com.sumuptool.feature.summarize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sumuptool.core.common.result.AppError
import com.sumuptool.core.util.url.UrlClassifier
import com.sumuptool.domain.model.ModelInfo
import com.sumuptool.domain.model.Provider
import com.sumuptool.domain.model.Source
import com.sumuptool.domain.model.SummarizeProgress
import com.sumuptool.domain.model.SummarizeRequest
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.model.SummaryType
import com.sumuptool.domain.usecase.ModelRepository
import com.sumuptool.domain.usecase.PreferencesRepository
import com.sumuptool.domain.usecase.ProviderRepository
import com.sumuptool.domain.usecase.SummarizeUseCase
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel for the Summarize screen. Owns the streaming generation lifecycle,
 * provider/model selection, retry/regenerate, and persistence.
 */
class SummarizeViewModel(
    private val summarizeUseCase: SummarizeUseCase,
    private val providerRepository: ProviderRepository,
    private val modelRepository: ModelRepository,
    private val summaryRepository: SummaryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    data class UiState(
        val providers: List<Provider> = emptyList(),
        val models: List<ModelInfo> = emptyList(),
        val selectedProviderId: String? = null,
        val selectedModel: String? = null,
        val summaryType: SummaryType = SummaryType.NORMAL,
        val temperature: Double = 0.3,
        val maxTokens: Int = 2048,
        val source: String = "",
        val streaming: Boolean = true,
        val progress: SummarizeProgress? = null,
        val streamed: String = "",
        val finishedSummary: Summary? = null,
        val error: AppError? = null,
        val running: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            val providers = providerRepository.observe().first()
            val lastId = preferencesRepository.lastProviderId()
            val selected = providers.firstOrNull { it.id == lastId } ?: providers.firstOrNull { it.enabled }
            val models = selected?.let { modelRepository.observe(it.id).first() } ?: emptyList()
            val lastModel = selected?.let { preferencesRepository.lastModelId(it.id) }
            val defaultType = preferencesRepository.defaultSummaryType()
            _uiState.value = _uiState.value.copy(
                providers = providers,
                selectedProviderId = selected?.id,
                models = models,
                selectedModel = lastModel ?: selected?.defaultModel ?: models.firstOrNull()?.id,
                summaryType = defaultType,
                temperature = selected?.temperature ?: 0.3,
                maxTokens = selected?.maxTokens ?: 2048,
                streaming = preferencesRepository.streamingEnabled()
            )
        }
    }

    fun setSource(s: String) {
        _uiState.value = _uiState.value.copy(source = s)
    }

    fun setSummaryType(t: SummaryType) {
        _uiState.value = _uiState.value.copy(summaryType = t)
    }

    fun setModel(m: String) {
        _uiState.value = _uiState.value.copy(selectedModel = m)
    }

    fun setProvider(id: String) {
        viewModelScope.launch {
            val provider = _uiState.value.providers.firstOrNull { it.id == id } ?: return@launch
            val models = modelRepository.observe(provider.id).first()
            _uiState.value = _uiState.value.copy(
                selectedProviderId = provider.id,
                models = models,
                selectedModel = provider.defaultModel ?: models.firstOrNull()?.id,
                temperature = provider.temperature,
                maxTokens = provider.maxTokens
            )
        }
    }

    fun run() {
        val s = _uiState.value
        if (s.running) return
        val providerId = s.selectedProviderId ?: return
        val model = s.selectedModel ?: return
        val input = s.source.trim()
        if (input.isEmpty()) {
            _uiState.value = s.copy(error = AppError.Validation("Please paste a URL or some text."))
            return
        }
        val source = if (UrlClassifier.classify(input) != com.sumuptool.core.common.InputKind.MANUAL) Source.Url(input) else Source.Text(input)
        generationJob = viewModelScope.launch {
            try {
                _uiState.value = s.copy(running = true, error = null, streamed = "", finishedSummary = null)
                val cfg = providerRepository.getConfig(providerId) ?: run {
                    _uiState.value = _uiState.value.copy(running = false, error = AppError.Auth("Provider configuration missing"))
                    return@launch
                }
                val request = SummarizeRequest(
                    source = source, summaryType = s.summaryType,
                    providerId = providerId, modelId = model,
                    temperature = s.temperature, maxTokens = s.maxTokens
                )
                summarizeUseCase(request, cfg.provider.baseUrl, cfg.apiKey, s.streaming).collect { ev ->
                    when (ev) {
                        is SummarizeUseCase.Event.Progress -> _uiState.value = _uiState.value.copy(progress = ev.progress)
                        is SummarizeUseCase.Event.Chunk -> { /* could render chunk-by-chunk too */ }
                        is SummarizeUseCase.Event.Finished -> {
                            summaryRepository.upsert(ev.summary)
                            preferencesRepository.setLastProviderId(providerId)
                            preferencesRepository.setLastModelId(providerId, model)
                            preferencesRepository.setDefaultSummaryType(s.summaryType)
                            _uiState.value = _uiState.value.copy(finishedSummary = ev.summary, running = false)
                        }
                        is SummarizeUseCase.Event.Failed -> {
                            _uiState.value = _uiState.value.copy(error = ev.error, running = false)
                        }
                    }
                }
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(error = AppError.from(t), running = false)
            }
        }
    }

    fun stop() {
        generationJob?.cancel()
        _uiState.value = _uiState.value.copy(running = false)
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }

    fun appendStream(delta: String) {
        _uiState.value = _uiState.value.copy(streamed = _uiState.value.streamed + delta)
    }

    fun reset() { _uiState.value = _uiState.value.copy(streamed = "", finishedSummary = null, progress = null) }
}