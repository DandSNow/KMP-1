package com.example.nobelprizeapp.data.repository

import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.remote.dto.categoryToApiCode
import com.example.nobelprizeapp.data.remote.dto.toDomain
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkNobelPrizeRepository(
    private val api: LaureateApi
) : NobelPrizeRepository {

    override suspend fun getLaureates(): List<Laureate> = try {
        withContext(Dispatchers.Default) {
            val pageSize = 100
            val first = api.getLaureates(offset = 0, limit = pageSize)
            val total = first.meta.count

            val all = ArrayList(first.laureates)
            var offset = first.laureates.size
            while (offset < total && first.laureates.isNotEmpty()) {
                val page = api.getLaureates(offset = offset, limit = pageSize)
                if (page.laureates.isEmpty()) break
                all.addAll(page.laureates)
                offset += page.laureates.size
            }

            all.map { it.toDomain() }
        }
    } catch (e: CancellationException) {
        throw e
    }

    override suspend fun searchLaureates(query: String): List<Laureate> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return getLaureates()

        return try {
            withContext(Dispatchers.Default) {
                val response = api.getLaureates(
                    offset = 0,
                    limit = 100,
                    name = trimmed
                )
                response.laureates.map { it.toDomain() }
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    override suspend fun getByCategory(
        category: String,
        awardYear: String?,
        excludeId: String?
    ): List<Laureate> = try {
        withContext(Dispatchers.Default) {
            val code = categoryToApiCode(category)
            val response = api.getLaureates(
                offset = 0,
                limit = 100,
                categoryCode = code
            )
            response.laureates
                .map { it.toDomain() }
                .filter { laureate ->
                    (awardYear == null || laureate.nobelPrizes.any { it.awardYear == awardYear }) &&
                            (excludeId == null || laureate.id != excludeId)
                }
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