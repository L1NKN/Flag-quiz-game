package com.l1nkn.flagquiz.data

import android.content.Context

class CountryRepository(context: Context) {
    private val assets = context.applicationContext.assets

    val countries: List<Country> by lazy {
        assets.open("countries.json").bufferedReader().use { reader ->
            CountryJson.parse(reader.readText())
        }
    }
}
