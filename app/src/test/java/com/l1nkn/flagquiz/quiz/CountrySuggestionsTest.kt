package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.data.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CountrySuggestionsTest {
    private val countries = listOf(
        country("fr", "France", "Europe", Difficulty.EASY),
        country("gb", "United Kingdom", "Europe", Difficulty.EASY, aliases = listOf("UK", "Britain")),
        country("ua", "Ukraine", "Europe", Difficulty.MEDIUM),
        country("us", "United States", "Americas", Difficulty.EASY, aliases = listOf("USA", "US")),
        country("kr", "South Korea", "Asia", Difficulty.EASY, aliases = listOf("Republic of Korea")),
        country("kp", "North Korea", "Asia", Difficulty.MEDIUM, aliases = listOf("DPRK")),
        country("gn", "Guinea", "Africa", Difficulty.HARD),
        country("pg", "Papua New Guinea", "Oceania", Difficulty.HARD),
        country("za", "Zambia", "Africa", Difficulty.HARD),
        country("zw", "Zimbabwe", "Africa", Difficulty.HARD),
        country("z1", "Zaire", "Africa", Difficulty.HARD),
        country("z2", "Zanzibar", "Africa", Difficulty.HARD),
        country("z3", "Zeeland", "Europe", Difficulty.HARD),
        country("z4", "Zululand", "Africa", Difficulty.HARD),
    )

    @Test
    fun blankQuerySuggestsNothing() {
        assertTrue(CountrySuggestions.suggest(countries, "").isEmpty())
        assertTrue(CountrySuggestions.suggest(countries, "   ").isEmpty())
    }

    @Test
    fun namePrefixAliasAndLaterWordMatchInRankOrder() {
        assertEquals("France", CountrySuggestions.suggest(countries, "Fra").first().name)
        assertEquals("United Kingdom", CountrySuggestions.suggest(countries, "UK").first().name)
        assertEquals("United States", CountrySuggestions.suggest(countries, "u.s.").first().name)

        val korea = CountrySuggestions.suggest(countries, "Korea").map { it.name }
        assertEquals(listOf("North Korea", "South Korea"), korea)

        val guinea = CountrySuggestions.suggest(countries, "Guinea").map { it.name }
        assertEquals("Guinea", guinea.first())
        assertTrue("Papua New Guinea" in guinea)
    }

    @Test
    fun suggestionsAreCappedAtFive() {
        val matches = CountrySuggestions.suggest(countries, "Z")
        assertEquals(5, matches.size)
        assertTrue(matches.all { it.name.startsWith("Z") })
    }
}

internal fun country(
    code: String,
    name: String,
    region: String,
    difficulty: Difficulty,
    aliases: List<String> = emptyList(),
    lookalikes: List<String> = emptyList(),
) = Country(
    code = code,
    name = name,
    aliases = aliases,
    region = region,
    difficulty = difficulty,
    lookalikes = lookalikes,
)
