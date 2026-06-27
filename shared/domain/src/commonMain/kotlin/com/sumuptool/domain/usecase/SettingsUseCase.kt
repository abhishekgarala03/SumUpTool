package com.sumuptool.domain.usecase

import com.sumuptool.domain.model.SummaryType
import kotlinx.coroutines.flow.Flow

/**
 * Reads and writes user-facing preferences. Non-secret settings live in
 * PreferencesRepository; secrets are delegated to ProviderRepository.
 */
public class SettingsUseCase(
    private val prefs: PreferencesRepository
) {
    public fun streamEnabled(): Flow<Boolean> = kotlinx.coroutines.flow.flow {
        emit(prefs.streamingEnabled())
    }

    public suspend fun setStreamEnabled(enabled: Boolean) = prefs.setStreamingEnabled(enabled)

    public suspend fun defaultSummaryType(): SummaryType = prefs.defaultSummaryType()

    public suspend fun setDefaultSummaryType(t: SummaryType) = prefs.setDefaultSummaryType(t)
}