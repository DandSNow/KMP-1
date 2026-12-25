package com.example.nobelprizeapp.domain

import com.example.nobelprizeapp.domain.model.Laureate

interface NobelPrizeRepository {
    suspend fun getLaureates(): List<Laureate>

    suspend fun searchLaureates(query: String): List<Laureate>

    suspend fun getByCategory(
        category: String,
        awardYear: String? = null,
        excludeId: String? = null
    ): List<Laureate>

    suspend fun getLaureate(id: String): Laureate?
}