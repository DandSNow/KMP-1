package com.example.nobelprizeapp.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.example.nobelprizeapp.ui.screen.LaureateDetailScreen
import com.example.nobelprizeapp.ui.screen.LaureateListScreen
import com.example.nobelprizeapp.ui.screen.NobelPrizeIntent
import com.example.nobelprizeapp.ui.screen.NobelPrizeViewModel

@Composable
fun AppNavigation(
    backStack: MutableList<NavKey>,
    viewModel: NobelPrizeViewModel,
    onIntent: (NobelPrizeIntent) -> Unit
) {
    NavDisplay(
        backStack = backStack,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it / 3 })
        },
        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it / 3 }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        entryProvider = { route ->
            when (route) {
                is Route.LaureateList -> NavEntry(route) {
                    val state by viewModel.state.collectAsState()
                    LaureateListScreen(
                        state = state,
                        onIntent = onIntent
                    )
                }

                is Route.LaureateDetail -> NavEntry(route) {
                    val state by viewModel.state.collectAsState()
                    LaureateDetailScreen(
                        state = state,
                        onBack = {
                            viewModel.onIntent(NobelPrizeIntent.ClearSelection)
                            backStack.removeLastOrNull()
                        },
                        onRetry = { onIntent(NobelPrizeIntent.RetryDetail) },
                        onToggleFavorite = { laureate ->
                            onIntent(NobelPrizeIntent.ToggleFavorite(laureate))
                        },
                        onShowOtherLaureates = { category, year ->
                            onIntent(
                                NobelPrizeIntent.FilterByPrize(
                                    category = category,
                                    awardYear = year,
                                    excludeLaureateId = route.id
                                )
                            )
                            backStack.removeLastOrNull()
                        }
                    )
                }

                else -> error("Unknown route: $route")
            }
        }
    )
}