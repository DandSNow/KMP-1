package com.example.nobelprizeapp.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Prize(
    val awardYear: String,
    val category: String,
    val motivation: String
)