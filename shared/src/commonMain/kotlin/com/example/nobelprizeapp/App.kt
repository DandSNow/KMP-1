package com.example.nobelprizeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.network.createHttpClient
import com.example.nobelprizeapp.data.repository.NetworkNobelPrizeRepository
import com.example.nobelprizeapp.ui.locale.ProvideAppLocale
import com.example.nobelprizeapp.ui.navigation.AppNavigation
import com.example.nobelprizeapp.ui.navigation.Route
import com.example.nobelprizeapp.ui.screen.NobelPrizeIntent
import com.example.nobelprizeapp.ui.screen.NobelPrizeViewModel
import com.example.nobelprizeapp.ui.theme.NobelPrizeTheme
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.theme_dark
import nobelprizeapp.shared.generated.resources.theme_light
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(
    language: String = "ru",
    onLanguageChange: (String) -> Unit = {}
) {
    val httpClient = remember { createHttpClient() }
    DisposableEffect(httpClient) {
        onDispose { httpClient.close() }
    }

    val repository = remember(httpClient) {
        NetworkNobelPrizeRepository(LaureateApi(httpClient))
    }
    val viewModel = remember(repository) {
        NobelPrizeViewModel(repository)
    }

    val backStack = remember { mutableStateListOf<NavKey>(Route.LaureateList) }
    var isDarkTheme by remember { mutableStateOf(true) }

    ProvideAppLocale(language) {
        key(language) {
            NobelPrizeTheme(darkTheme = isDarkTheme) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { isDarkTheme = !isDarkTheme }) {
                            Text(
                                stringResource(
                                    if (isDarkTheme) Res.string.theme_light else Res.string.theme_dark
                                )
                            )
                        }
                        Button(onClick = {
                            onLanguageChange(if (language == "ru") "en" else "ru")
                        }) {
                            Text(if (language == "ru") "EN" else "RU")
                        }
                    }

                    AppNavigation(
                        backStack = backStack,
                        viewModel = viewModel,
                        onIntent = { intent ->
                            viewModel.onIntent(intent)
                            when (intent) {
                                is NobelPrizeIntent.SelectLaureate -> {
                                    backStack.add(Route.LaureateDetail(intent.id))
                                }
                                else -> Unit
                            }
                        }
                    )
                }
            }
        }
    }
}