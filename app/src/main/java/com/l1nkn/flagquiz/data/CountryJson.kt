package com.l1nkn.flagquiz.data

import kotlinx.serialization.json.Json

object CountryJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): List<Country> = json.decodeFromString(text)
}
