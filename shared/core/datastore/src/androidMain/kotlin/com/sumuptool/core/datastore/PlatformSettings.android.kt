package com.sumuptool.core.datastore

public actual object PlatformSettings {
    public actual fun putString(key: String, value: String) {}
    public actual fun getString(key: String): String? = null
    public actual fun putInt(key: String, value: Int) {}
    public actual fun getInt(key: String, default: Int): Int = default
    public actual fun putBoolean(key: String, value: Boolean) {}
    public actual fun getBoolean(key: String, default: Boolean): Boolean = default
    public actual fun remove(key: String) {}
    public actual fun clear() {}
}