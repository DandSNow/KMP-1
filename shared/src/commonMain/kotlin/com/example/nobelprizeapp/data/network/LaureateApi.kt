package com.example.nobelprizeapp.data.network

import com.example.nobelprizeapp.data.remote.dto.LaureateDto
import com.example.nobelprizeapp.data.remote.dto.LaureatesResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LaureateApi(
    private val client: HttpClient
) {
    suspend fun getLaureates(
        offset: Int,
        limit: Int,
        name: String? = null,
        categoryCode: String? = null
    ): LaureatesResponseDto = try {
        withContext(Dispatchers.Default) {
            client.get("$NOBEL_API_BASE_URL/laureates") {
                parameter("offset", offset)
                parameter("limit", limit)
                if (!name.isNullOrBlank()) {
                    parameter("name", name.trim())
                }
                if (!categoryCode.isNullOrBlank()) {
                    parameter("nobelPrizeCategory", categoryCode)
                }
            }.body()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw LoadException("Не удалось загрузить список лауреатов: ${e.message}", e)
    }

    suspend fun getLaureateById(id: String): List<LaureateDto> = try {
        withContext(Dispatchers.Default) {
            client.get("$NOBEL_API_BASE_URL/laureate/$id").body()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw LoadException("Не удалось загрузить лауреата $id: ${e.message}", e)
    }
}