package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country
import java.util.Locale

object CountrySuggestions {
    fun suggest(countries: List<Country>, query: String, limit: Int = 5): List<Country> {
        val needle = AnswerChecker.normalize(query)
        if (needle.isEmpty()) return emptyList()
        return countries
            .mapNotNull { country ->
                rank(country, needle)?.let { score -> country to score }
            }
            .sortedWith(
                compareBy<Pair<Country, Int>> { (_, score) -> score }
                    .thenBy { (country, _) -> country.name.lowercase(Locale.ROOT) },
            )
            .map { (country, _) -> country }
            .distinctBy { country -> country.code }
            .take(limit)
    }

    private fun rank(country: Country, needle: String): Int? {
        val name = AnswerChecker.normalize(country.name)
        val aliases = country.aliases.map(AnswerChecker::normalize).filter { it.isNotEmpty() }
        val needleCompact = needle.replace(" ", "")
        val nameCompact = name.replace(" ", "")
        if (nameCompact == needleCompact) return 0
        if (aliases.any { alias -> alias.replace(" ", "") == needleCompact }) return 1
        if (name.startsWith(needle) || nameCompact.startsWith(needleCompact)) return 2
        if (aliases.any { alias -> alias.startsWith(needle) || alias.replace(" ", "").startsWith(needleCompact) }) {
            return 3
        }
        if (laterWords(name).any { word -> word.startsWith(needle) }) return 4
        if (aliases.any { alias -> laterWords(alias).any { word -> word.startsWith(needle) } }) return 5
        return null
    }

    private fun laterWords(value: String): List<String> =
        value.split(" ").filter { word -> word.isNotEmpty() }.drop(1)
}
