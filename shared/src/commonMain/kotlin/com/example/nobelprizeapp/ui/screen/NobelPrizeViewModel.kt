package com.example.nobelprizeapp.ui.screen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nobelprizeapp.data.storage.AppPreferences
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NobelPrizeViewModel(
    private val repository: NobelPrizeRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(
        NobelPrizeState(favorites = preferences.favorites)
    )
    val state: StateFlow<NobelPrizeState> = _state.asStateFlow()

    private var detailJob: Job? = null

    init {
        loadLaureates()
    }

    fun loadLaureates() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val laureates = repository.getLaureates()
                _state.update {
                    it.copy(
                        allLaureates = laureates,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Ошибка загрузки"
                    )
                }
            }
        }
    }

    private fun loadLaureate(id: String) {
        detailJob?.cancel()

        val favoriteFromStorage = _state.value.favorites.firstOrNull { it.id == id }
        val cachedFromList = _state.value.allLaureates.firstOrNull { it.id == id }
        val knownLaureate = cachedFromList ?: favoriteFromStorage

        _state.update {
            it.copy(
                selectedLaureateId = id,
                selectedLaureate = knownLaureate,
                isDetailLoading = true,
                detailError = null
            )
        }

        detailJob = viewModelScope.launch {
            try {
                val laureate = repository.getLaureate(id)

                if (_state.value.selectedLaureateId != id) return@launch

                if (laureate == null && knownLaureate == null) {
                    _state.update {
                        it.copy(
                            selectedLaureate = null,
                            isDetailLoading = false,
                            detailError = "Лауреат не найден"
                        )
                    }
                    return@launch
                }

                _state.update {
                    it.copy(
                        selectedLaureate = laureate ?: knownLaureate,
                        isDetailLoading = false,
                        detailError = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_state.value.selectedLaureateId != id) return@launch
                if (knownLaureate != null) {
                    _state.update {
                        it.copy(
                            selectedLaureate = knownLaureate,
                            isDetailLoading = false,
                            detailError = null
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isDetailLoading = false,
                            detailError = e.message ?: "Ошибка загрузки"
                        )
                    }
                }
            }
        }
    }

    private fun retryDetail() {
        val id = _state.value.selectedLaureateId ?: return
        loadLaureate(id)
    }

    private fun toggleFavorite(laureate: Laureate) {
        val current = _state.value.favorites
        val exists = current.any { it.id == laureate.id }
        val updated = if (exists) {
            current.filterNot { it.id == laureate.id }
        } else {
            current + laureate
        }
        preferences.favorites = updated
        _state.update { it.copy(favorites = updated) }
    }

    fun onIntent(intent: NobelPrizeIntent) {
        when (intent) {
            is NobelPrizeIntent.SelectLaureate -> loadLaureate(intent.id)

            is NobelPrizeIntent.UpdateQuery ->
                _state.update { it.copy(query = intent.query) }

            is NobelPrizeIntent.FilterByPrize ->
                _state.update {
                    it.copy(
                        prizeCategoryFilter = intent.category,
                        prizeYearFilter = intent.awardYear,
                        excludedLaureateId = intent.excludeLaureateId
                    )
                }

            NobelPrizeIntent.ClearPrizeFilter ->
                _state.update {
                    it.copy(
                        prizeCategoryFilter = null,
                        prizeYearFilter = null,
                        excludedLaureateId = null
                    )
                }

            NobelPrizeIntent.Retry -> loadLaureates()

            NobelPrizeIntent.RetryDetail -> retryDetail()

            is NobelPrizeIntent.ToggleFavorite -> toggleFavorite(intent.laureate)

            is NobelPrizeIntent.SelectSection ->
                _state.update { it.copy(showFavorites = intent.showFavorites) }

            NobelPrizeIntent.ClearSelection -> {
                detailJob?.cancel()
                _state.update {
                    it.copy(
                        selectedLaureateId = null,
                        selectedLaureate = null,
                        isDetailLoading = false,
                        detailError = null
                    )
                }
            }
        }
    }
}

@Immutable
data class NobelPrizeState(
    val allLaureates: List<Laureate> = emptyList(),
    val query: String = "",
    val prizeCategoryFilter: String? = null,
    val prizeYearFilter: String? = null,
    val excludedLaureateId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedLaureateId: String? = null,
    val selectedLaureate: Laureate? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val favorites: List<Laureate> = emptyList(),
    val showFavorites: Boolean = false
) {
    val favoriteIds: Set<String>
        get() = favorites.map { it.id }.toSet()

    val laureates: List<Laureate>
        get() = allLaureates.filter { laureate ->
            val q = query.trim()

            val matchesQuery = q.isEmpty() ||
                    laureate.knownName.contains(q, ignoreCase = true) ||
                    laureate.fullName.contains(q, ignoreCase = true)

            val matchesPrize = (prizeCategoryFilter == null && prizeYearFilter == null) ||
                    laureate.nobelPrizes.any { prize ->
                        (prizeCategoryFilter == null ||
                                prize.category.equals(prizeCategoryFilter, ignoreCase = true)) &&
                                (prizeYearFilter == null || prize.awardYear == prizeYearFilter)
                    }

            val notExcluded = excludedLaureateId == null ||
                    laureate.id != excludedLaureateId

            matchesQuery && matchesPrize && notExcluded
        }

    val isNothingFound: Boolean
        get() = !isLoading && errorMessage == null && laureates.isEmpty()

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
    data class ToggleFavorite(val laureate: Laureate) : NobelPrizeIntent
    data class SelectSection(val showFavorites: Boolean) : NobelPrizeIntent
    data object ClearSelection : NobelPrizeIntent
}