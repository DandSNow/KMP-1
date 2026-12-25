package com.example.nobelprizeapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.back
import nobelprizeapp.shared.generated.resources.back_arrow
import nobelprizeapp.shared.generated.resources.birth_date_label
import nobelprizeapp.shared.generated.resources.birth_place_label
import nobelprizeapp.shared.generated.resources.gender_label
import nobelprizeapp.shared.generated.resources.laureate_not_found
import nobelprizeapp.shared.generated.resources.load_error
import nobelprizeapp.shared.generated.resources.other_laureates_same_prize
import nobelprizeapp.shared.generated.resources.prizes_title
import nobelprizeapp.shared.generated.resources.retry
import org.jetbrains.compose.resources.stringResource

@Composable
fun LaureateDetailScreen(
    state: NobelPrizeState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onShowOtherLaureates: (category: String, awardYear: String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = when (val detail = state.detailState) {
                        is LaureateDetailState.Content -> detail.laureate.knownName
                        else -> ""
                    }
                    Text(title)
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.back_arrow))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(Res.string.back))
                        }
                    }
                }
            )
        }
    ) { padding ->
        when (val detailState = state.detailState) {
            LaureateDetailState.Idle,
            LaureateDetailState.Loading -> {
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is LaureateDetailState.Error -> {
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(detailState.messageRes))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text(stringResource(Res.string.retry))
                        }
                    }
                }
            }

            is LaureateDetailState.NotFound -> {
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(detailState.messageRes))
                }
            }

            is LaureateDetailState.Content -> {
                val laureate = detailState.laureate
                Column(
                    modifier = Modifier.padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(laureate.fullName, style = MaterialTheme.typography.headlineSmall)
                    Text("${stringResource(Res.string.birth_date_label)}: ${laureate.birthDate}")
                    Text("${stringResource(Res.string.birth_place_label)}: ${laureate.birthPlace}")
                    Text("${stringResource(Res.string.gender_label)}: ${laureate.gender}")
                    HorizontalDivider()
                    Text(stringResource(Res.string.prizes_title), style = MaterialTheme.typography.titleLarge)

                    laureate.nobelPrizes.forEach { prize ->
                        Card {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "${prize.category}, ${prize.awardYear}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(prize.motivation, style = MaterialTheme.typography.bodyMedium)
                                TextButton(
                                    onClick = { onShowOtherLaureates(prize.category, prize.awardYear) }
                                ) {
                                    Text(stringResource(Res.string.other_laureates_same_prize))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}