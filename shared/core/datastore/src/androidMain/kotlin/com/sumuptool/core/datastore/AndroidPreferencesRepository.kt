package com.sumuptool.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * JVM/Android implementation backed by Jetpack DataStore Preferences.
 */
public class AndroidPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {
    public override suspend fun putString(key: String, value: String) {
        dataStore.edit { it[stringPreferencesKey(key)] = value }
    }
    public override suspend fun getString(key: String, default: String?): String? =
        dataStore.data.first()[stringPreferencesKey(key)] ?: default
    public override suspend fun putInt(key: String, value: Int) {
        dataStore.edit { it[intPreferencesKey(key)] = value }
    }
    public override suspend fun getInt(key: String, default: Int): Int =
        dataStore.data.first()[intPreferencesKey(key)] ?: default
    public override suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { it[booleanPreferencesKey(key)] = value }
    }
    public override suspend fun getBoolean(key: String, default: Boolean): Boolean =
        dataStore.data.first()[booleanPreferencesKey(key)] ?: default
    public override suspend fun remove(key: String) {
        dataStore.edit { it.remove(stringPreferencesKey(key)) }
    }
    public override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    public override fun observeBoolean(key: String, default: Boolean): Flow<Boolean> =
        dataStore.data.map { it[booleanPreferencesKey(key)] ?: default }

    public override fun observeString(key: String, default: String?): Flow<String?> =
        dataStore.data.map { it[stringPreferencesKey(key)] ?: default }
}