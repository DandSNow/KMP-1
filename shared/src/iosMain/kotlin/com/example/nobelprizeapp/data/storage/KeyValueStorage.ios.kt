package com.example.nobelprizeapp.data.storage

import platform.Foundation.NSKit

actual fun createKeyValueStorage(): KeyValueStorage = IosKeyValueStorage()

private class IosKeyValueStorage : KeyValueStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? =
        defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}