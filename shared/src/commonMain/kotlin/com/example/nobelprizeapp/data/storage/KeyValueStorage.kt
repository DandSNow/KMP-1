package com.example.nobelprizeapp.data.storage

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

expect fun createKeyValueStorage(): KeyValueStorage