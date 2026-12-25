package com.example.nobelprizeapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.nobelprizeapp.domain.model.Laureate
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.clear_filter
import nobelprizeapp.shared.generated.resources.favorites_empty
import nobelprizeapp.shared.generated.resources.favorites_title
import nobelprizeapp.shared.generated.resources.filter_active
import nobelprizeapp.shared.generated.resources.laureates_list_title
import nobelprizeapp.shared.generated.resources.load_error
import nobelprizeapp.shared.generated.resources.nothing_found
import nobelprizeapp.shared.generated.resources.retry
import nobelprizeapp.shared.generated.resources.search_hint
import org.jetbrains.compose.resources.stringResource

@Composable
fun LaureateListScreen(
    state: NobelPrizeState,
    onIntent: (NobelPrizeIntent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(Res.string.laureates_list_title)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !state.showFavorites,
                    onClick = { onIntent(NobelPrizeIntent.SelectSection(false)) },
                    label = { Text(stringResource(Res.string.laureates_list_title)) }
                )
                FilterChip(
                    selected = state.showFavorites,
                    onClick = { onIntent(NobelPrizeIntent.SelectSection(true)) },
                    label = { Text(stringResource(Res.string.favorites_title)) }
                )
            }

            if (!state.showFavorites) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { onIntent(NobelPrizeIntent.UpdateQuery(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    label = { Text(stringResource(Res.string.search_hint)) },
                    singleLine = true
                )

                if (state.hasActiveFilter) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.filter_active,
                                state.prizeCategoryFilter.orEmpty(),
                                state.prizeYearFilter.orEmpty()
                            ),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = { onIntent(NobelPrizeIntent.ClearPrizeFilter) }) {
                            Text(stringResource(Res.string.clear_filter))
                        }
                    }
                }
            }

            if (state.showFavorites) {
                if (state.favorites.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.favorites_empty))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.favorites, key = { it.id }) { laureate ->
                            LaureateCard(
                                laureate = laureate,
                                isFavorite = true,
                                isSelected = laureate.id == state.selectedLaureateId,
                                onClick = { onIntent(NobelPrizeIntent.SelectLaureate(laureate.id)) },
                                onToggleFavorite = {
                                    onIntent(NobelPrizeIntent.ToggleFavorite(laureate))
                                }
                            )
                        }
                    }
                }
            } else {
                when {
                    state.isLoading && state.allLaureates.isEmpty() -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    state.errorMessage != null && state.allLaureates.isEmpty() -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(Res.string.load_error),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { onIntent(NobelPrizeIntent.Retry) }) {
                                    Text(stringResource(Res.string.retry))
                                }
                            }
                        }
                    }

                    state.isNothingFound -> {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(Res.string.nothing_found))
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.laureates, key = { it.id }) { laureate ->
                                LaureateCard(
                                    laureate = laureate,
                                    isFavorite = laureate.id in state.favoriteIds,
                                    isSelected = laureate.id == state.selectedLaureateId,
                                    onClick = { onIntent(NobelPrizeIntent.SelectLaureate(laureate.id)) },
                                    onToggleFavorite = {
                                        onIntent(NobelPrizeIntent.ToggleFavorite(laureate))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaureateCard(
    laureate: Laureate,
    isFavorite: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = if (isSelected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = laureate.knownName.firstOrNull()?.toString() ?: "?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = laureate.knownName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = laureate.nobelPrizes.firstOrNull()?.category ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = laureate.nobelPrizes.firstOrNull()?.awardYear ?: "",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Text(
                    text = if (isFavorite) "★" else "☆",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}