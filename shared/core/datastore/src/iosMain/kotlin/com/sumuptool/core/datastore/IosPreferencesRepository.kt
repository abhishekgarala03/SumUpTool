package com.sumuptool.core.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * iOS-friendly preferences. On Apple platforms we use NSUserDefaults through
 * the platform expect/actual API exposed in `PlatformSettings.ios.kt`.
 *
 * Implementations are intentionally simple and synchronous — for the size of data
 * we keep here (theme, last model, etc.) this is fine. Switch to a real key/value
 * store later if profiling shows contention.
 */
public class IosPreferencesRepository : PreferencesRepository {
    public override suspend fun putString(key: String, value: String): Unit = PlatformSettings.putString(key, value)
    public override suspend fun getString(key: String, default: String?): String? = PlatformSettings.getString(key) ?: default
    public override suspend fun putInt(key: String, value: Int): Unit = PlatformSettings.putInt(key, value)
    public override suspend fun getInt(key: String, default: Int): Int = PlatformSettings.getInt(key, default)
    public override suspend fun putBoolean(key: String, value: Boolean): Unit = PlatformSettings.putBoolean(key, value)
    public override suspend fun getBoolean(key: String, default: Boolean): Boolean = PlatformSettings.getBoolean(key, default)
    public override suspend fun remove(key: String): Unit = PlatformSettings.remove(key)
    public override suspend fun clear(): Unit = PlatformSettings.clear()

    public override fun observeBoolean(key: String, default: Boolean): Flow<Boolean> = flow {
        emit(getBoolean(key, default))
    }

    public override fun observeString(key: String, default: String?): Flow<String?> = flow {
        emit(getString(key, default))
    }
}