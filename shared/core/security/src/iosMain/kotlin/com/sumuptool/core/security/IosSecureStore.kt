package com.sumuptool.core.security

import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.dataWithBytes
import platform.Foundation.create
import platform.Foundation.stringWithData
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.kSecAttrAccessibleAfterFirstUnlock
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

/**
 * iOS Keychain-backed implementation.
 */
public class IosSecureStore(private val serviceName: String = "com.sumuptool.secrets") : SecureStore {

    private fun nsStringData(s: String): NSData = s.encodeToByteArray().usePinned { bytes ->
        NSData.dataWithBytes(bytes, bytes.size.toULong())
    }

    private fun String.encodeToByteArray(): ByteArray = (this as NSString).dataUsingEncoding(NSUTF8StringEncoding)
        ?.let { ByteArray(it.length.toInt()).also { ba -> it.getBytes(ba) } } ?: ByteArray(0)

    private fun query(key: String): Map<Any?, Any?> = mapOf(
        kSecClass to kSecClassGenericPassword,
        kSecAttrService to serviceName,
        kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlock,
        kSecReturnData to true,
        kSecMatchLimit to kSecMatchLimitOne,
        "acct" to key
    )

    override fun putString(key: String, value: String) {
        val bytes = (value as NSString).dataUsingEncoding(NSUTF8StringEncoding) ?: return
        val addQuery = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to serviceName,
            kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlock,
            "acct" to key,
            kSecValueData to bytes
        )
        // Delete existing then add (simpler than update + error handling).
        SecItemDelete(query(key) as CFDictionary)
        SecItemAdd(addQuery as CFDictionary, null)
    }

    override fun getString(key: String): String? {
        val result = mutableListOf<Any?>()
        val status = SecItemCopyMatching(query(key) as CFDictionary, result.let { cfArrayOfNulls() })
        if (status != 0 || result.isEmpty()) return null
        @Suppress("UNCHECKED_CAST")
        val data = result.first() as? NSData ?: return null
        return NSString.create(data = data, encoding = NSUTF8StringEncoding) as String?
    }

    override fun remove(key: String) {
        SecItemDelete(query(key) as CFDictionary)
    }

    override fun clear() {
        // Without enumeration, providers must remove individually.
    }

    override fun contains(key: String): Boolean = getString(key) != null

    // Helpers
    private fun cfArrayOfNulls(): CFArrayRef = kCFNull as CFArrayRef

    private inline fun <T> ByteArray.usePinned(block: (ByteArray) -> T): T = block(this)
}

private typealias CFDictionary = platform.CoreFoundation.__CFDictionary
private typealias CFArrayRef = platform.CoreFoundation.__CFArray

private val kCFNull: CFArrayRef get() = platform.CoreFoundation.kCFNull as CFArrayRef