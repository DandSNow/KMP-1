package com.example.nobelprizeapp.data.repository

import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.remote.dto.categoryToApiCode
import com.example.nobelprizeapp.data.remote.dto.toDomain
import com.example.nobelprizeapp.domain.LaureatesPage
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkNobelPrizeRepository(
    private val api: LaureateApi
) : NobelPrizeRepository {

    override suspend fun getLaureates(
        offset: Int,
        limit: Int
    ): LaureatesPage = try {
        withContext(Dispatchers.Default) {
            val response = api.getLaureates(offset = offset, limit = limit)
            val loaded = offset + response.laureates.size
            LaureatesPage(
                items = response.laureates.map { it.toDomain() },
                nextOffset = loaded,
                totalCount = response.meta.count,
                hasMore = loaded < response.meta.count && response.laureates.isNotEmpty()
            )
        }
    } catch (e: CancellationException) {
        throw e
    }

    override suspend fun searchLaureates(
        query: String,
        offset: Int,
        limit: Int
    ): LaureatesPage {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return getLaureates(offset, limit)

        return try {
            withContext(Dispatchers.Default) {
                val response = api.getLaureates(
                    offset = offset,
                    limit = limit,
                    name = trimmed
                )
                val loaded = offset + response.laureates.size
                LaureatesPage(
                    items = response.laureates.map { it.toDomain() },
                    nextOffset = loaded,
                    totalCount = response.meta.count,
                    hasMore = loaded < response.meta.count && response.laureates.isNotEmpty()
                )
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    override suspend fun getByCategory(
        category: String,
        awardYear: String?,
        excludeId: String?,
        offset: Int,
        limit: Int
    ): LaureatesPage = try {
        withContext(Dispatchers.Default) {
            val code = categoryToApiCode(category)
            val response = api.getLaureates(
                offset = offset,
                limit = limit,
                categoryCode = code
            )
            val filtered = response.laureates
                .map { it.toDomain() }
                .filter { laureate ->
                    (awardYear == null || laureate.nobelPrizes.any { it.awardYear == awardYear }) &&
                            (excludeId == null || laureate.id != excludeId)
                }
            val loaded = offset + response.laureates.size
            LaureatesPage(
                items = filtered,
                nextOffset = loaded,
                totalCount = response.meta.count,
                hasMore = loaded < response.meta.count && response.laureates.isNotEmpty()
            )
        }
    } catch (e: CancellationException) {
        throw e
    }

    override suspend fun getLaureate(id: String): Laureate? = try {
        withContext(Dispatchers.Default) {
            api.getLaureateById(id).firstOrNull()?.toDomain()
        }
    } catch (e: CancellationException) {
        throw e
    }
}