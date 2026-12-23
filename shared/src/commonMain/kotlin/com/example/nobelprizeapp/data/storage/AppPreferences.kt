package com.example.nobelprizeapp.data.storage

class AppPreferences(private val storage: KeyValueStorage) {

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

    var favoriteIds: Set<String>
        get() = runCatching {
            val raw = storage.getString(KEY_FAVORITES) ?: return@runCatching emptySet()
            raw.split(",").filter { it.isNotBlank() }.toSet()
        }.getOrDefault(emptySet())
        set(value) {
            runCatching { storage.putString(KEY_FAVORITES, value.joinToString(",")) }
        }

    private companion object {
        const val KEY_THEME = "settings.theme"
        const val KEY_LANGUAGE = "settings.language"
        const val KEY_FAVORITES = "favorites.ids"
    }
}