package com.example.nobelprizeapp.ui.screen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nobelprizeapp.domain.LaureatesPage
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nobelprizeapp.shared.generated.resources.Res
import nobelprizeapp.shared.generated.resources.laureate_not_found
import nobelprizeapp.shared.generated.resources.load_error
import org.jetbrains.compose.resources.StringResource

class NobelPrizeViewModel(
    private val repository: NobelPrizeRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NobelPrizeState())
    val state: StateFlow<NobelPrizeState> = _state.asStateFlow()

    private var listJob: Job? = null
    private var detailJob: Job? = null

    init {
        loadLaureates()
    }

    fun loadLaureates() {
        listJob?.cancel()
        val current = _state.value
        _state.update { it.copy(listState = LaureateListState.Loading) }

        listJob = viewModelScope.launch {
            try {
                val page = fetchPage(
                    query = current.query,
                    category = current.prizeCategoryFilter,
                    awardYear = current.prizeYearFilter,
                    excludeId = current.excludedLaureateId,
                    offset = 0
                )
                if (isClosed) return@launch

                if (page.items.isEmpty() && current.query.isNotBlank()) {
                    _state.update {
                        it.copy(listState = LaureateListState.NothingFound(current.query))
                    }
                } else {
                    _state.update {
                        it.copy(
                            listState = LaureateListState.Content(
                                laureates = page.items,
                                isLoadingNextPage = false,
                                hasMore = page.hasMore,
                                nextOffset = page.nextOffset
                            )
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (isClosed) return@launch
                _state.update {
                    it.copy(listState = LaureateListState.Error(Res.string.load_error))
                }
            }
        }
    }

    private fun loadNextPage() {
        val current = _state.value
        val content = current.listState as? LaureateListState.Content ?: return
        if (!content.hasMore || content.isLoadingNextPage) return

        _state.update {
            it.copy(listState = content.copy(isLoadingNextPage = true))
        }

        viewModelScope.launch {
            try {
                val page = fetchPage(
                    query = current.query,
                    category = current.prizeCategoryFilter,
                    awardYear = current.prizeYearFilter,
                    excludeId = current.excludedLaureateId,
                    offset = content.nextOffset
                )
                if (isClosed) return@launch

                val existingIds = content.laureates.mapTo(HashSet()) { it.id }
                val merged = content.laureates + page.items.filter { it.id !in existingIds }

                _state.update {
                    it.copy(
                        listState = LaureateListState.Content(
                            laureates = merged,
                            isLoadingNextPage = false,
                            hasMore = page.hasMore,
                            nextOffset = page.nextOffset
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (isClosed) return@launch
                _state.update {
                    it.copy(listState = content.copy(isLoadingNextPage = false))
                }
            }
        }
    }

    private suspend fun fetchPage(
        query: String,
        category: String?,
        awardYear: String?,
        excludeId: String?,
        offset: Int
    ): LaureatesPage {
        return when {
            category != null || awardYear != null -> repository.getByCategory(
                category = category.orEmpty(),
                awardYear = awardYear,
                excludeId = excludeId,
                offset = offset,
                limit = PAGE_SIZE
            )

            query.isNotBlank() -> repository.searchLaureates(
                query = query,
                offset = offset,
                limit = PAGE_SIZE
            )

            else -> repository.getLaureates(
                offset = offset,
                limit = PAGE_SIZE
            )
        }
    }

    private fun loadLaureate(id: String) {
        detailJob?.cancel()
        _state.update {
            it.copy(
                selectedLaureateId = id,
                detailState = LaureateDetailState.Loading
            )
        }

        detailJob = viewModelScope.launch {
            try {
                val laureate = repository.getLaureate(id)
                if (isClosed) return@launch

                if (laureate == null) {
                    _state.update {
                        it.copy(
                            detailState = LaureateDetailState.NotFound(
                                Res.string.laureate_not_found
                            )
                        )
                    }
                    return@launch
                }

                val related = runCatching {
                    repository.getByCategory(
                        category = laureate.category,
                        awardYear = laureate.nobelPrizes.firstOrNull()?.awardYear,
                        excludeId = id,
                        offset = 0,
                        limit = RELATED_LIMIT
                    ).items
                }.getOrDefault(emptyList())

                if (isClosed) return@launch
                _state.update {
                    it.copy(
                        detailState = LaureateDetailState.Content(
                            laureate = laureate,
                            related = related
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (isClosed) return@launch
                _state.update {
                    it.copy(detailState = LaureateDetailState.Error(Res.string.load_error))
                }
            }
        }
    }

    private fun retryDetail() {
        val id = _state.value.selectedLaureateId ?: return
        loadLaureate(id)
    }

    fun onIntent(intent: NobelPrizeIntent) {
        when (intent) {
            is NobelPrizeIntent.SelectLaureate -> loadLaureate(intent.id)

            is NobelPrizeIntent.UpdateQuery -> {
                _state.update { it.copy(query = intent.query) }
                loadLaureates()
            }

            is NobelPrizeIntent.FilterByPrize -> {
                _state.update {
                    it.copy(
                        prizeCategoryFilter = intent.category,
                        prizeYearFilter = intent.awardYear,
                        excludedLaureateId = intent.excludeLaureateId,
                        query = ""
                    )
                }
                loadLaureates()
            }

            NobelPrizeIntent.ClearPrizeFilter -> {
                _state.update {
                    it.copy(
                        prizeCategoryFilter = null,
                        prizeYearFilter = null,
                        excludedLaureateId = null
                    )
                }
                loadLaureates()
            }

            NobelPrizeIntent.Retry -> loadLaureates()

            NobelPrizeIntent.RetryDetail -> retryDetail()

            NobelPrizeIntent.LoadNextPage -> loadNextPage()
        }
    }

    private companion object {
        const val PAGE_SIZE = 25
        const val RELATED_LIMIT = 10
    }
}

@Immutable
sealed interface LaureateListState {
    data object Loading : LaureateListState

    @Immutable
    data class Content(
        val laureates: List<Laureate>,
        val isLoadingNextPage: Boolean = false,
        val hasMore: Boolean = true,
        val nextOffset: Int = 0
    ) : LaureateListState

    @Immutable
    data class Error(val messageRes: StringResource) : LaureateListState

    @Immutable
    data class NothingFound(val query: String = "") : LaureateListState
}

@Immutable
sealed interface LaureateDetailState {
    data object Idle : LaureateDetailState
    data object Loading : LaureateDetailState

    @Immutable
    data class Content(
        val laureate: Laureate,
        val related: List<Laureate>
    ) : LaureateDetailState

    @Immutable
    data class NotFound(val messageRes: StringResource) : LaureateDetailState

    @Immutable
    data class Error(val messageRes: StringResource) : LaureateDetailState
}

@Immutable
data class NobelPrizeState(
    val query: String = "",
    val prizeCategoryFilter: String? = null,
    val prizeYearFilter: String? = null,
    val excludedLaureateId: String? = null,
    val listState: LaureateListState = LaureateListState.Loading,
    val selectedLaureateId: String? = null,
    val detailState: LaureateDetailState = LaureateDetailState.Idle
) {
    val hasActiveFilter: Boolean
        get() = prizeCategoryFilter != null || prizeYearFilter != null
}

sealed interface NobelPrizeIntent {
    data class SelectLaureate(val id: String) : NobelPrizeIntent
    data class UpdateQuery(val query: String) : NobelPrizeIntent
    data class FilterByPrize(
        val category: String,
        val awardYear: String,
        val excludeLaureateId: String? = null
    ) : NobelPrizeIntent
    data object ClearPrizeFilter : NobelPrizeIntent
    data object Retry : NobelPrizeIntent
    data object RetryDetail : NobelPrizeIntent
    data object LoadNextPage : NobelPrizeIntent
}