package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country
import java.text.Normalizer
import java.util.Locale

object AnswerChecker {
    fun normalize(raw: String): String {
        val withoutMarks = Normalizer.normalize(raw, Normalizer.Form.NFD)
            .replace("\\p{M}+".toRegex(), "")
        val spaced = withoutMarks
            .lowercase(Locale.ROOT)
            .replace("[^a-z0-9\\s]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
        return if (spaced.startsWith("the ")) spaced.removePrefix("the ") else spaced
    }

    fun compact(raw: String): String = normalize(raw).replace(" ", "")

    fun matches(country: Country, answer: String): Boolean {
        val given = compact(answer)
        if (given.isEmpty()) return false
        if (given == compact(country.name)) return true
        return country.aliases.any { alias -> compact(alias) == given }
    }
}
