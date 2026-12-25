package com.example.nobelprizeapp.domain

import androidx.compose.runtime.Immutable
import com.example.nobelprizeapp.domain.model.Laureate

@Immutable
data class LaureatesPage(
    val items: List<Laureate>,
    val nextOffset: Int,
    val totalCount: Int,
    val hasMore: Boolean
)

interface NobelPrizeRepository {
    suspend fun getLaureates(
        offset: Int = 0,
        limit: Int = 25
    ): LaureatesPage

    suspend fun searchLaureates(
        query: String,
        offset: Int = 0,
        limit: Int = 25
    ): LaureatesPage

    suspend fun getByCategory(
        category: String,
        awardYear: String? = null,
        excludeId: String? = null,
        offset: Int = 0,
        limit: Int = 25
    ): LaureatesPage

    suspend fun getLaureate(id: String): Laureate?
}