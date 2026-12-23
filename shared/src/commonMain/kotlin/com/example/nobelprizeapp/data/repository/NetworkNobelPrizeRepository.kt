package com.example.nobelprizeapp.data.repository

import com.example.nobelprizeapp.data.network.AppJson
import com.example.nobelprizeapp.data.network.LaureateApi
import com.example.nobelprizeapp.data.network.LoadException
import com.example.nobelprizeapp.data.remote.dto.LaureateDto
import com.example.nobelprizeapp.data.remote.dto.toDomain
import com.example.nobelprizeapp.data.storage.KeyValueStorage
import com.example.nobelprizeapp.domain.NobelPrizeRepository
import com.example.nobelprizeapp.domain.model.Laureate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class NetworkNobelPrizeRepository(
    private val api: LaureateApi,
    private val storage: KeyValueStorage
) : NobelPrizeRepository {

    private val mutex = Mutex()
    private var cachedLaureates: List<Laureate>? = null

    private fun readCacheFromStorage(): List<Laureate>? = runCatching {
        val raw = storage.getString(KEY_CACHE) ?: return@runCatching null
        val dtos = AppJson.decodeFromString<List<LaureateDto>>(raw)
        dtos.map { it.toDomain() }
    }.getOrNull()

    private fun writeCacheToStorage(dtos: List<LaureateDto>) {
        runCatching {
            storage.putString(KEY_CACHE, AppJson.encodeToString(dtos))
        }
    }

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

                    writeCacheToStorage(allDtos)
                    allDtos.map { it.toDomain() }
                }

                cachedLaureates = loaded
                loaded
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fallback = readCacheFromStorage()
            if (!fallback.isNullOrEmpty()) {
                cachedLaureates = fallback
                fallback
            } else {
                throw if (e is LoadException) e else LoadException(e.message ?: "Ошибка сети", e)
            }
        }
    }

    override suspend fun getLaureate(id: String): Laureate? {
        return try {
            withContext(Dispatchers.Default) {
                api.getLaureateById(id).firstOrNull()?.toDomain()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cachedLaureates?.firstOrNull { it.id == id }
                ?: readCacheFromStorage()?.firstOrNull { it.id == id }
                ?: throw if (e is LoadException) e else LoadException(e.message ?: "Ошибка сети", e)
        }
    }

    private companion object {
        const val KEY_CACHE = "cache.laureates.v1"
    }
}