package com.example.nobelprizeapp.ui.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf

expect object LocalAppLocale {
    val current: String
        @Composable get

    @Composable
    infix fun provides(value: String?): ProvidedValue<*>
}

val LocalAppLocaleDefault = staticCompositionLocalOf { "ru" }

@Composable
fun ProvideAppLocale(locale: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLocale provides locale) {
        content()
    }
}