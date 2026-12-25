package com.example.nobelprizeapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.nobelprizeapp.domain.model.Laureate
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.clear_filter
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
            OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(NobelPrizeIntent.UpdateQuery(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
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

            when (val listState = state.listState) {
                LaureateListState.Loading -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is LaureateListState.Error -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(listState.messageRes),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { onIntent(NobelPrizeIntent.Retry) }) {
                                Text(stringResource(Res.string.retry))
                            }
                        }
                    }
                }

                is LaureateListState.NothingFound -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.nothing_found))
                    }
                }

                is LaureateListState.Content -> {
                    val listStateScroll = rememberLazyListState()
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val total = listStateScroll.layoutInfo.totalItemsCount
                            val lastVisible =
                                listStateScroll.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            total > 0 && lastVisible >= total - 3
                        }
                    }

                    LaunchedEffect(shouldLoadMore, listState) {
                        if (shouldLoadMore &&
                            listState.hasMore &&
                            !listState.isLoadingNextPage
                        ) {
                            onIntent(NobelPrizeIntent.LoadNextPage)
                        }
                    }

                    LazyColumn(
                        state = listStateScroll,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(listState.laureates, key = { it.id }) { laureate ->
                            LaureateCard(
                                laureate = laureate,
                                onClick = {
                                    onIntent(NobelPrizeIntent.SelectLaureate(laureate.id))
                                }
                            )
                        }

                        if (listState.isLoadingNextPage) {
                            item(key = "loading_next_page") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaureateCard(laureate: Laureate, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
            Column {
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
        }
    }
}