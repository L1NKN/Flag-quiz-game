package com.l1nkn.flagquiz.data

import com.l1nkn.flagquiz.assetFile
import com.l1nkn.flagquiz.quiz.AnswerChecker
import com.l1nkn.flagquiz.quiz.CountrySuggestions
import com.l1nkn.flagquiz.quiz.QuestionStyle
import com.l1nkn.flagquiz.quiz.QuizEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class CountryCatalogTest {
    private val countriesFile = assetFile("src/main/assets/countries.json")
    private val countries = CountryJson.parse(countriesFile.readText())
    private val flags = File(
        countriesFile.parentFile ?: error("assets directory missing"),
        "flags",
    )

    @Test
    fun catalogCoversTheQuizSetWithFlagsAndUniqueAnswers() {
        assertEquals(197, countries.size)
        assertEquals(40, countries.count { it.difficulty == Difficulty.EASY })
        assertTrue(countries.count { it.difficulty == Difficulty.MEDIUM } > 40)
        assertEquals(countries.size, countries.map { it.code }.distinct().size)
        assertEquals(countries.size, countries.map { it.name }.distinct().size)
        val codes = countries.map { it.code }.toSet()
        val answerOwners = mutableMapOf<String, String>()
        countries.forEach { country ->
            assertEquals(country.code.lowercase(), country.code)
            assertTrue(country.name.isNotBlank())
            assertTrue(File(flags, "${country.code}.png").isFile)
            country.lookalikes.forEach { other ->
                assertTrue("$other missing for ${country.code}", other in codes)
                assertNotEquals(country.code, other)
                val match = countries.first { it.code == other }
                assertTrue(country.code in match.lookalikes)
            }
            (listOf(country.name) + country.aliases).forEach { answer ->
                val key = AnswerChecker.compact(answer)
                val previous = answerOwners.putIfAbsent(key, country.code)
                assertTrue(
                    "Answer '$answer' belongs to ${country.code} and $previous",
                    previous == null || previous == country.code,
                )
            }
        }
        listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD).forEach { difficulty ->
            assertTrue(QuizEngine().pool(countries, difficulty).size >= QuizEngine.ROUND_SIZE)
        }
    }

    @Test
    fun familiarAliasesMatch() {
        val unitedStates = countries.first { it.code == "us" }
        val unitedKingdom = countries.first { it.code == "gb" }
        val ivoryCoast = countries.first { it.code == "ci" }
        val gambia = countries.first { it.code == "gm" }
        assertTrue(AnswerChecker.matches(unitedStates, "USA"))
        assertTrue(AnswerChecker.matches(unitedStates, "The United States"))
        assertTrue(AnswerChecker.matches(unitedKingdom, "UK"))
        assertTrue(AnswerChecker.matches(unitedKingdom, "Britain"))
        assertTrue(AnswerChecker.matches(ivoryCoast, "Ivory Coast"))
        assertTrue(AnswerChecker.matches(ivoryCoast, "Cote d'Ivoire"))
        assertTrue(AnswerChecker.matches(gambia, "The Gambia"))
    }

    @Test
    fun suggestionsFindFranceTheUkAndBothKoreas() {
        assertEquals("France", CountrySuggestions.suggest(countries, "Fra").first().name)
        assertEquals("United Kingdom", CountrySuggestions.suggest(countries, "UK").first().name)
        val korea = CountrySuggestions.suggest(countries, "Korea").map { it.name }
        assertTrue("South Korea" in korea)
        assertTrue("North Korea" in korea)
        assertTrue(CountrySuggestions.suggest(countries, "a").size <= 5)
    }

    @Test
    fun realRoundsFollowTheDifficultyRules() {
        val engine = QuizEngine(Random(7))
        val easyPool = engine.pool(countries, Difficulty.EASY)
        engine.buildRound(countries, Difficulty.EASY, QuestionStyle.MULTIPLE_CHOICE).forEach { question ->
            val otherRegions = easyPool.count { country ->
                country.code != question.country.code && country.region != question.country.region
            }
            if (otherRegions >= 3) {
                question.choices.filter { it != question.country.name }.forEach { name ->
                    assertNotEquals(question.country.region, easyPool.first { it.name == name }.region)
                }
            }
        }

        val mediumPool = engine.pool(countries, Difficulty.MEDIUM)
        engine.buildRound(countries, Difficulty.MEDIUM, QuestionStyle.MULTIPLE_CHOICE).forEach { question ->
            val sameRegion = mediumPool.count { country ->
                country.code != question.country.code && country.region == question.country.region
            }
            if (sameRegion >= 3) {
                question.choices.filter { it != question.country.name }.forEach { name ->
                    assertEquals(question.country.region, mediumPool.first { it.name == name }.region)
                }
            }
        }

        engine.buildRound(countries, Difficulty.HARD, QuestionStyle.MULTIPLE_CHOICE).forEach { question ->
            if (question.country.lookalikes.size >= 3) {
                val distractorCodes = question.choices
                    .filter { it != question.country.name }
                    .map { name -> countries.first { it.name == name }.code }
                assertTrue(distractorCodes.all { it in question.country.lookalikes })
            }
            assertEquals(4, question.choices.size)
            assertEquals(1, question.choices.count { it == question.country.name })
        }
    }
}
