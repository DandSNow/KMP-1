package com.example.nobelprizeapp

import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.nobelprizeapp.ui.locale.ProvideAppLocale
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    var language by remember { mutableStateOf("ru") }

    ProvideAppLocale(language) {
        Window(
            onCloseRequest = ::exitApplication,
            title = stringResource(Res.string.app_name),
        ) {
            App(
                language = language,
                onLanguageChange = { language = it }
            )
        }
    }
}