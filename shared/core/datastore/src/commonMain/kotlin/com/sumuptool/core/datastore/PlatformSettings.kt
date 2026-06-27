package com.sumuptool.core.datastore

/**
 * iOS wrapper over NSUserDefaults.
 */
public expect object PlatformSettings {
    public fun putString(key: String, value: String)
    public fun getString(key: String): String?
    public fun putInt(key: String, value: Int)
    public fun getInt(key: String, default: Int): Int
    public fun putBoolean(key: String, value: Boolean)
    public fun getBoolean(key: String, default: Boolean): Boolean
    public fun remove(key: String)
    public fun clear()
}