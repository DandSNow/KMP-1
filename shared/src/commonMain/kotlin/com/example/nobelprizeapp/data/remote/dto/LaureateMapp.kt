package com.example.nobelprizeapp.data.remote.dto

import com.example.nobelprizeapp.domain.model.Laureate
import com.example.nobelprizeapp.domain.model.Prize

fun LaureateDto.toDomain(): Laureate {
    val resolvedKnownName = localized(knownName)
        .ifEmpty { localized(orgName) }
        .ifEmpty { localized(fullName) }
        .ifEmpty { "Unknown" }

    val resolvedFullName = localized(fullName)
        .ifEmpty { resolvedKnownName }

    return Laureate(
        id = id,
        knownName = resolvedKnownName,
        fullName = resolvedFullName,
        gender = gender.orEmpty(),
        birthDate = birth?.date.orEmpty(),
        birthPlace = localized(birth?.place?.country),
        nobelPrizes = nobelPrizes.map { it.toDomain() }
    )
}

fun PrizeDto.toDomain(): Prize = Prize(
    awardYear = awardYear.orEmpty(),
    category = localized(category),
    motivation = localized(motivation)
)

private fun localized(map: Map<String, String>?): String {
    if (map == null) return ""
    return map["en"] ?: map["ru"] ?: map.values.firstOrNull().orEmpty()
}

fun categoryToApiCode(category: String): String? {
    return when (category.lowercase()) {
        "physics" -> "phy"
        "chemistry" -> "che"
        "medicine" -> "med"
        "literature" -> "lit"
        "peace" -> "pea"
        "economics" -> "eco"
        else -> null
    }
}