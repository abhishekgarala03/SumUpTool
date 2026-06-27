package com.sumuptool.core.datastore

import platform.Foundation.NSUserDefaults

public actual object PlatformSettings {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    public actual fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    public actual fun getString(key: String): String? =
        defaults.stringForKey(key)

    public actual fun putInt(key: String, value: Int) {
        defaults.setInteger(value.toLong(), forKey = key)
    }

    public actual fun getInt(key: String, default: Int): Int =
        if (defaults.objectForKey(key) == null) default
        else defaults.integerForKey(key).toInt()

    public actual fun putBoolean(key: String, value: Boolean) {
        defaults.setBool(value, forKey = key)
    }

    public actual fun getBoolean(key: String, default: Boolean): Boolean =
        if (defaults.objectForKey(key) == null) default
        else defaults.boolForKey(key)

    public actual fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }

    public actual fun clear() {
        val bundleId = NSUserDefaults.standardUserDefaults.dictionaryRepresentation().keys
        for (k in bundleId) defaults.removeObjectForKey(k as String)
    }
}