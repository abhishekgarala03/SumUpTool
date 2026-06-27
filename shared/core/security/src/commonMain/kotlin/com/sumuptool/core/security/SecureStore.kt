package com.sumuptool.core.security

/**
 * Encrypted key-value storage. Backed by Android Keystore on Android,
 * and by Keychain on iOS.
 *
 * Used to persist API keys and other secrets at rest.
 *
 * Platform-specific implementations live in `androidMain` and `iosMain`.
 */
public interface SecureStore {
    public fun putString(key: String, value: String)
    public fun getString(key: String): String?
    public fun remove(key: String)
    public fun clear()
    public fun contains(key: String): Boolean
}