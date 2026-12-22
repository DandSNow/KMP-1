package com.example.nobelprizeapp.data.repository

import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.remote.dto.LaureateDto
import com.example.nobelprizeapp.data.remote.dto.toDomain
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class NetworkNobelPrizeRepository(
    private val api: LaureateApi
) : NobelPrizeRepository {

    private val mutex = Mutex()
    private var cachedLaureates: List<Laureate>? = null

    override suspend fun getLaureates(): List<Laureate> {
        cachedLaureates?.let { return it }

        return try {
            mutex.withLock {
                cachedLaureates?.let { return@withLock it }

                val loaded = withContext(Dispatchers.Default) {
                    val pageSize = 100
                    val firstPage = api.getLaureates(offset = 0, limit = pageSize)
                    val totalCount = firstPage.meta.count

                    val allDtos = ArrayList<LaureateDto>(
                        totalCount.coerceAtLeast(firstPage.laureates.size)
                    )
                    allDtos.addAll(firstPage.laureates)

                    var offset = firstPage.laureates.size
                    while (offset < totalCount && firstPage.laureates.isNotEmpty()) {
                        val page = api.getLaureates(offset = offset, limit = pageSize)
                        if (page.laureates.isEmpty()) break
                        allDtos.addAll(page.laureates)
                        offset += page.laureates.size
                    }

                    allDtos.map { it.toDomain() }
                }

                cachedLaureates = loaded
                loaded
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    override suspend fun getLaureate(id: String): Laureate? {
        return try {
            withContext(Dispatchers.Default) {
                api.getLaureateById(id)
                    .firstOrNull()
                    ?.toDomain()
            }
        } catch (e: CancellationException) {
            throw e
        }
    }
}