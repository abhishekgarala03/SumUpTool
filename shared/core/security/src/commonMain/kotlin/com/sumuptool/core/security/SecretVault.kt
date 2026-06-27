package com.sumuptool.core.security

/**
 * Higher-level helper that namespaces secrets in [SecureStore] and
 * exposes a typed API for the providers use-case.
 */
public class SecretVault(private val store: SecureStore) {
    private fun key(providerId: String, secretName: String) = "vault::$providerId::$secretName"

    public fun putSecret(providerId: String, secretName: String, value: String) {
        store.putString(key(providerId, secretName), value)
    }

    public fun getSecret(providerId: String, secretName: String): String? =
        store.getString(key(providerId, secretName))

    public fun removeAll(providerId: String) {
        // We don't have enumeration in [SecureStore]; callers must call
        // removeSecret individually. Provided for symmetry in tests.
    }

    public fun removeSecret(providerId: String, secretName: String) {
        store.remove(key(providerId, secretName))
    }
}