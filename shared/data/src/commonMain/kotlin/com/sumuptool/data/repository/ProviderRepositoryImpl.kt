package com.sumuptool.data.repository

import com.sumuptool.core.database.SumUpDao
import com.sumuptool.core.database.models.ProviderEntity
import com.sumuptool.core.database.toEntity
import com.sumuptool.core.security.SecretVault
import com.sumuptool.domain.model.Provider
import com.sumuptool.domain.model.ProviderConfig
import com.sumuptool.domain.usecase.ProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

public class ProviderRepositoryImpl(
    private val dao: SumUpDao,
    private val vault: SecretVault
) : ProviderRepository {

    override fun observe(): Flow<List<Provider>> =
        dao.observeProviders().map { list -> list.map { it.toDomain() } }

    override suspend fun get(id: String): Provider? =
        dao.providerById(id)?.toDomain()

    override suspend fun upsert(provider: Provider) {
        dao.upsertProvider(provider.toEntity())
    }

    override suspend fun delete(id: String) {
        dao.deleteProvider(id)
        vault.removeSecret(id, "api_key")
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        dao.setProviderEnabled(id, enabled)
    }

    override suspend fun getConfig(id: String): ProviderConfig? {
        val p = dao.providerById(id)?.toDomain() ?: return null
        val key = vault.getSecret(id, "api_key").orEmpty()
        return ProviderConfig(p, key)
    }

    override suspend fun setApiKey(providerId: String, key: String) {
        vault.putSecret(providerId, "api_key", key)
    }
}

internal fun ProviderEntity.toDomain(): Provider = Provider(
    id = id, name = name, baseUrl = baseUrl, enabled = enabled,
    defaultModel = defaultModel, temperature = temperature, maxTokens = maxTokens,
    systemPrompt = systemPrompt, isFavorite = isFavorite, position = position, notes = notes
)

internal fun Provider.toEntity(): ProviderEntity = ProviderEntity(
    id = id, name = name, baseUrl = baseUrl, enabled = enabled,
    defaultModel = defaultModel, temperature = temperature, maxTokens = maxTokens,
    systemPrompt = systemPrompt, isFavorite = isFavorite, position = position, notes = notes
)