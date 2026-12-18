package com.l1nkn.flagquiz.data

import kotlinx.serialization.Serializable

@Serializable
data class Country(
    val code: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val region: String,
    val difficulty: Difficulty,
    val lookalikes: List<String> = emptyList(),
)
