package com.example.nobelprizeapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LaureatesResponseDto(
    val meta: MetaDto = MetaDto(),
    val laureates: List<LaureateDto> = emptyList()
)

@Serializable
data class MetaDto(
    val offset: Int = 0,
    val limit: Int = 0,
    val count: Int = 0
)

@Serializable
data class LaureateDto(
    val id: String,
    val knownName: Map<String, String>? = null,
    val fullName: Map<String, String>? = null,
    val orgName: Map<String, String>? = null,
    val gender: String? = null,
    val birth: BirthDto? = null,
    val nobelPrizes: List<PrizeDto> = emptyList()
)

@Serializable
data class BirthDto(
    val date: String? = null,
    val place: PlaceDto? = null
)

@Serializable
data class PlaceDto(
    val country: Map<String, String>? = null
)

@Serializable
data class PrizeDto(
    val awardYear: String? = null,
    val category: Map<String, String>? = null,
    val motivation: Map<String, String>? = null
)