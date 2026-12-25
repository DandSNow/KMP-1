package com.example.nobelprizeapp.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Prize(
    val awardYear: String,
    val category: String,
    val motivation: String
)