package com.sumuptool.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

/**
 * Cross-cutting user preferences. Encrypted secret material lives in [SecureStore];
 * this interface handles only non-sensitive UI/UX state.
 */
public interface PreferencesRepository {
    public suspend fun putString(key: String, value: String)
    public suspend fun getString(key: String, default: String? = null): String?
    public suspend fun putInt(key: String, value: Int)
    public suspend fun getInt(key: String, default: Int = 0): Int
    public suspend fun putBoolean(key: String, value: Boolean)
    public suspend fun getBoolean(key: String, default: Boolean = false): Boolean
    public suspend fun remove(key: String)
    public suspend fun clear()

    public fun observeBoolean(key: String, default: Boolean): kotlinx.coroutines.flow.Flow<Boolean>
    public fun observeString(key: String, default: String?): kotlinx.coroutines.flow.Flow<String?>
}