package com.example.nobelprizeapp.data.storage

import java.io.File
import java.util.Properties

actual fun createKeyValueStorage(): KeyValueStorage {
    val dir = File(System.getProperty("user.home"), ".nobel_prize_app").apply { mkdirs() }
    val file = File(dir, "storage.properties")
    return JvmKeyValueStorage(file)
}

private class JvmKeyValueStorage(private val file: File) : KeyValueStorage {
    private val props = Properties().apply {
        if (file.exists()) {
            runCatching { file.inputStream().use { load(it) } }
        }
    }

    @Synchronized
    override fun getString(key: String): String? = props.getProperty(key)

    @Synchronized
    override fun putString(key: String, value: String) {
        props.setProperty(key, value)
        save()
    }

    @Synchronized
    override fun remove(key: String) {
        props.remove(key)
        save()
    }

    private fun save() {
        runCatching {
            file.parentFile?.mkdirs()
            file.outputStream().use { props.store(it, "NobelPrizeApp storage") }
        }
    }
}