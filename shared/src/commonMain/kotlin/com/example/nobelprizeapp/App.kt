package com.example.nobelprizeapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.network.createHttpClient
import com.example.nobelprizeapp.data.repository.NetworkNobelPrizeRepository
import com.example.nobelprizeapp.data.storage.AppPreferences
import com.example.nobelprizeapp.data.storage.createKeyValueStorage
import com.example.nobelprizeapp.ui.locale.ProvideAppLocale
import com.example.nobelprizeapp.ui.navigation.AppNavigation
import com.example.nobelprizeapp.ui.navigation.Route
import com.example.nobelprizeapp.ui.screen.LaureateDetailScreen
import com.example.nobelprizeapp.ui.screen.LaureateListScreen
import com.example.nobelprizeapp.ui.screen.NobelPrizeIntent
import com.example.nobelprizeapp.ui.screen.NobelPrizeViewModel
import com.example.nobelprizeapp.ui.theme.NobelPrizeTheme
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.select_laureate_hint
import nobelprizeapp.shared.generated.resources.theme_dark
import nobelprizeapp.shared.generated.resources.theme_light
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(
    language: String = "ru",
    onLanguageChange: (String) -> Unit = {}
) {
    val storage = remember { createKeyValueStorage() }
    val preferences = remember(storage) { AppPreferences(storage) }

    val httpClient = remember { createHttpClient() }
    DisposableEffect(httpClient) {
        onDispose { httpClient.close() }
    }

    val repository = remember(httpClient, storage) {
        NetworkNobelPrizeRepository(LaureateApi(httpClient))
    }
    val viewModel = remember(repository, preferences) {
        NobelPrizeViewModel(repository, preferences)
    }

    var isDarkTheme by remember { mutableStateOf(preferences.isDarkTheme) }

    LaunchedEffect(Unit) {
        val savedLanguage = preferences.language
        if (language != savedLanguage) {
            onLanguageChange(savedLanguage)
        }
    }

    val backStack = remember { mutableStateListOf<NavKey>(Route.LaureateList) }

    ProvideAppLocale(language) {
        key(language) {
            NobelPrizeTheme(darkTheme = isDarkTheme) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = {
                            isDarkTheme = !isDarkTheme
                            preferences.isDarkTheme = isDarkTheme
                        }) {
                            Text(
                                stringResource(
                                    if (isDarkTheme) Res.string.theme_light else Res.string.theme_dark
                                )
                            )
                        }
                        Button(onClick = {
                            val next = if (language == "ru") "en" else "ru"
                            preferences.language = next
                            onLanguageChange(next)
                        }) {
                            Text(if (language == "ru") "EN" else "RU")
                        }
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWide = maxWidth >= 720.dp

                        if (isWide) {
                            val state by viewModel.state.collectAsState()
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    LaureateListScreen(
                                        state = state,
                                        onIntent = { intent ->
                                            viewModel.onIntent(intent)
                                        }
                                    )
                                }
                                VerticalDivider()
                                Box(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
                                    if (state.selectedLaureateId == null) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(stringResource(Res.string.select_laureate_hint))
                                        }
                                    } else {
                                        LaureateDetailScreen(
                                            state = state,
                                            onBack = {
                                                viewModel.onIntent(NobelPrizeIntent.ClearSelection)
                                            },
                                            onRetry = {
                                                viewModel.onIntent(NobelPrizeIntent.RetryDetail)
                                            },
                                            onToggleFavorite = { laureate ->
                                                viewModel.onIntent(
                                                    NobelPrizeIntent.ToggleFavorite(laureate)
                                                )
                                            },
                                            onShowOtherLaureates = { category, year ->
                                                viewModel.onIntent(
                                                    NobelPrizeIntent.FilterByPrize(
                                                        category = category,
                                                        awardYear = year,
                                                        excludeLaureateId = state.selectedLaureateId
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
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
    }
}