package com.example.nobelprizeapp.data.storage

import android.content.Context
import android.content.SharedPreferences

private var appContext: Context? = null

fun initAndroidKeyValueStorage(context: Context) {
    appContext = context.applicationContext
}

actual fun createKeyValueStorage(): KeyValueStorage {
    val ctx = appContext
        ?: error("Вызовите initAndroidKeyValueStorage(context) в MainActivity до setContent")
    val prefs = ctx.getSharedPreferences("nobel_prize_kv", Context.MODE_PRIVATE)
    return AndroidKeyValueStorage(prefs)
}

private class AndroidKeyValueStorage(
    private val prefs: SharedPreferences
) : KeyValueStorage {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}