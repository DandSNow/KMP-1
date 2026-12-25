package com.example.nobelprizeapp.data.storage

import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AppPreferences(private val storage: KeyValueStorage) {

    private val json = Json { ignoreUnknownKeys = true }

    var isDarkTheme: Boolean
        get() = runCatching { storage.getString(KEY_THEME) != "light" }.getOrDefault(true)
        set(value) {
            runCatching { storage.putString(KEY_THEME, if (value) "dark" else "light") }
        }

    var language: String
        get() = runCatching {
            val raw = storage.getString(KEY_LANGUAGE)
            if (raw == "en" || raw == "ru") raw!! else "ru"
        }.getOrDefault("ru")
        set(value) {
            runCatching { storage.putString(KEY_LANGUAGE, value) }
        }

    var favorites: List<Laureate>
        get() = runCatching {
            val raw = storage.getString(KEY_FAVORITES) ?: return@runCatching emptyList()
            json.decodeFromString<List<Laureate>>(raw)
        }.getOrDefault(emptyList())
        set(value) {
            runCatching {
                storage.putString(KEY_FAVORITES, json.encodeToString(value))
            }
        }

    private companion object {
        const val KEY_THEME = "settings.theme"
        const val KEY_LANGUAGE = "settings.language"
        const val KEY_FAVORITES = "favorites.items"
    }
}