package com.example.nobelprizeapp.data.storage

import kotlinx.browser.window

actual fun createKeyValueStorage(): KeyValueStorage = WasmKeyValueStorage()

private class WasmKeyValueStorage : KeyValueStorage {
    override fun getString(key: String): String? =
        runCatching { window.localStorage.getItem(key) }.getOrNull()

    override fun putString(key: String, value: String) {
        runCatching { window.localStorage.setItem(key, value) }
    }

    override fun remove(key: String) {
        runCatching { window.localStorage.removeItem(key) }
    }
}