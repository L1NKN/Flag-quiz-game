package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizEngineTest {
    private val engine = QuizEngine(Random(1))

    @Test
    fun poolsIncludeThatTierAndEasierOnes() {
        val easy = country("fr", "France", "Europe", Difficulty.EASY)
        val medium = country("ng", "Nigeria", "Africa", Difficulty.MEDIUM)
        val hard = country("nr", "Nauru", "Oceania", Difficulty.HARD)
        val all = listOf(easy, medium, hard)

        assertEquals(listOf(easy), engine.pool(all, Difficulty.EASY))
        assertEquals(setOf(easy, medium), engine.pool(all, Difficulty.MEDIUM).toSet())
        assertEquals(all.toSet(), engine.pool(all, Difficulty.HARD).toSet())
    }

    @Test
    fun roundsStayInsideTheDifficultyAndDoNotRepeatFlags() {
        val easy = List(12) { index ->
            country("e$index", "Easy $index", if (index % 2 == 0) "Europe" else "Asia", Difficulty.EASY)
        }
        val medium = country("md", "Mediumland", "Europe", Difficulty.MEDIUM)
        val round = engine.buildRound(easy + medium, Difficulty.EASY, QuestionStyle.MULTIPLE_CHOICE)

        assertEquals(10, round.size)
        assertEquals(round.size, round.map { it.country.code }.distinct().size)
        assertTrue(round.all { it.country.difficulty == Difficulty.EASY })
        assertTrue(round.all { it.style == QuestionStyle.MULTIPLE_CHOICE })
        round.forEach { question ->
            assertEquals(4, question.choices.size)
            assertEquals(question.choices.distinct(), question.choices)
            assertEquals(1, question.choices.count { it == question.country.name })
            assertFalse(question.choices.any { it == medium.name })
        }
    }

    @Test
    fun shortPoolsUseEveryCountryOnce() {
        val only = country("fr", "France", "Europe", Difficulty.EASY)
        val round = engine.buildRound(
            listOf(only, country("ng", "Nigeria", "Africa", Difficulty.MEDIUM)),
            Difficulty.EASY,
            QuestionStyle.TYPED,
            count = 10,
        )
        assertEquals(1, round.size)
        assertEquals("fr", round.first().country.code)
        assertTrue(round.first().choices.isEmpty())
        assertEquals(QuestionStyle.TYPED, round.first().style)
    }

    @Test
    fun easyDistractorsComeFromOtherRegionsWhenEnoughExist() {
        val france = country("fr", "France", "Europe", Difficulty.EASY)
        val americas = List(5) { index ->
            country("a$index", "America $index", "Americas", Difficulty.EASY)
        }
        val round = QuizEngine(Random(3)).buildRound(
            listOf(france) + americas,
            Difficulty.EASY,
            QuestionStyle.MULTIPLE_CHOICE,
            count = 6,
        )
        val franceQuestion = round.first { it.country.code == "fr" }
        val distractors = franceQuestion.choices.filter { it != france.name }
        assertEquals(3, distractors.size)
        assertTrue(distractors.all { name -> americas.any { it.name == name } })
    }

    @Test
    fun mediumDistractorsStayInTheSameRegionWhenEnoughExist() {
        val europe = List(5) { index ->
            country("e$index", "Europe $index", "Europe", Difficulty.MEDIUM)
        }
        val asia = List(4) { index ->
            country("s$index", "Asia $index", "Asia", Difficulty.MEDIUM)
        }
        val round = QuizEngine(Random(4)).buildRound(
            europe + asia,
            Difficulty.MEDIUM,
            QuestionStyle.MULTIPLE_CHOICE,
            count = 9,
        )
        assertEquals(9, round.size)
        round.forEach { question ->
            val distractors = question.choices.filter { it != question.country.name }
            assertTrue(
                distractors.all { name ->
                    val match = (europe + asia).first { it.name == name }
                    match.region == question.country.region
                },
            )
        }
    }

    @Test
    fun hardDistractorsPreferLookalikes() {
        val indonesia = country(
            "id",
            "Indonesia",
            "Asia",
            Difficulty.HARD,
            lookalikes = listOf("mc", "pl", "pe"),
        )
        val lookalikes = listOf(
            country("mc", "Monaco", "Europe", Difficulty.HARD, lookalikes = listOf("id")),
            country("pl", "Poland", "Europe", Difficulty.HARD, lookalikes = listOf("id")),
            country("pe", "Peru", "Americas", Difficulty.HARD, lookalikes = listOf("id")),
        )
        val filler = List(4) { index ->
            country("f$index", "Filler $index", "Africa", Difficulty.HARD)
        }
        val round = QuizEngine(Random(5)).buildRound(
            listOf(indonesia) + lookalikes + filler,
            Difficulty.HARD,
            QuestionStyle.MULTIPLE_CHOICE,
            count = 8,
        )
        val question = round.first { it.country.code == "id" }
        assertEquals(setOf("Monaco", "Poland", "Peru"), question.choices.filter { it != "Indonesia" }.toSet())
    }

    @Test
    fun mixedRoundsUseBothQuestionStyles() {
        val countries = List(12) { index ->
            country("c$index", "Country $index", "Europe", Difficulty.EASY)
        }
        val styles = QuizEngine(Random(1)).buildRound(
            countries,
            Difficulty.EASY,
            QuestionStyle.MIXED,
            count = 12,
        ).map { it.style }.toSet()
        assertEquals(setOf(QuestionStyle.MULTIPLE_CHOICE, QuestionStyle.TYPED), styles)
        assertTrue(
            QuizEngine(Random(1)).buildRound(countries, Difficulty.EASY, QuestionStyle.MIXED, count = 12)
                .none { it.style == QuestionStyle.MIXED },
        )
    }
}
