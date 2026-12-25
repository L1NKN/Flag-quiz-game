package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.data.Difficulty
import kotlin.random.Random

class QuizEngine(
    private val random: Random = Random.Default,
) {
    fun pool(countries: List<Country>, difficulty: Difficulty): List<Country> =
        countries.filter { country -> difficulty.accepts(country.difficulty) }

    fun buildRound(
        countries: List<Country>,
        difficulty: Difficulty,
        style: QuestionStyle,
        count: Int = ROUND_SIZE,
    ): List<QuizQuestion> {
        val available = pool(countries, difficulty).shuffled(random)
        return available.take(count.coerceAtLeast(0)).map { country ->
            val resolved = resolveStyle(style)
            QuizQuestion(
                country = country,
                style = resolved,
                choices = when (resolved) {
                    QuestionStyle.MULTIPLE_CHOICE -> choiceNames(country, available, difficulty)
                    QuestionStyle.TYPED -> emptyList()
                    QuestionStyle.MIXED -> error("A question style is chosen before choices are built")
                },
            )
        }
    }

    private fun resolveStyle(style: QuestionStyle): QuestionStyle = when (style) {
        QuestionStyle.MULTIPLE_CHOICE -> QuestionStyle.MULTIPLE_CHOICE
        QuestionStyle.TYPED -> QuestionStyle.TYPED
        QuestionStyle.MIXED ->
            if (random.nextBoolean()) QuestionStyle.MULTIPLE_CHOICE else QuestionStyle.TYPED
    }

    private fun choiceNames(
        answer: Country,
        pool: List<Country>,
        difficulty: Difficulty,
    ): List<String> {
        val names = distractors(answer, pool, difficulty).map { country -> country.name } + answer.name
        return names.distinct().shuffled(random)
    }

    private fun distractors(
        answer: Country,
        pool: List<Country>,
        difficulty: Difficulty,
    ): List<Country> {
        val others = pool.filter { country -> country.code != answer.code }
        val lookalikeCodes = answer.lookalikes.toSet()
        val lookalikes = others.filter { country -> country.code in lookalikeCodes }
        val sameRegion = others.filter { country ->
            country.region == answer.region && country.code !in lookalikeCodes
        }
        val differentRegion = others.filter { country ->
            country.region != answer.region && country.code !in lookalikeCodes
        }
        val ordered = when (difficulty) {
            Difficulty.EASY -> differentRegion.shuffled(random) + sameRegion.shuffled(random)
            Difficulty.MEDIUM -> sameRegion.shuffled(random) + differentRegion.shuffled(random)
            Difficulty.HARD ->
                lookalikes.shuffled(random) + sameRegion.shuffled(random) + differentRegion.shuffled(random)
        }
        return ordered.distinctBy { country -> country.code }.take(3)
    }

    companion object {
        const val ROUND_SIZE = 10
    }
}
