package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.data.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerCheckerTest {
    private val unitedStates = Country(
        code = "us",
        name = "United States",
        aliases = listOf("USA", "US", "America"),
        region = "Americas",
        difficulty = Difficulty.EASY,
    )

    @Test
    fun normalizeDropsAccentsPunctuationAndALeadingThe() {
        assertEquals("cote d ivoire", AnswerChecker.normalize("Côte d'Ivoire"))
        assertEquals("united states", AnswerChecker.normalize("The United States"))
        assertEquals("sao tome", AnswerChecker.normalize("São Tomé"))
        assertEquals("u s a", AnswerChecker.normalize("U.S.A."))
        assertEquals("", AnswerChecker.normalize("   "))
    }

    @Test
    fun aliasesAndLoosePunctuationMatchTheCountry() {
        assertTrue(AnswerChecker.matches(unitedStates, "USA"))
        assertTrue(AnswerChecker.matches(unitedStates, "U.S.A."))
        assertTrue(AnswerChecker.matches(unitedStates, "The United States"))
        assertTrue(AnswerChecker.matches(unitedStates, "america"))
        assertFalse(AnswerChecker.matches(unitedStates, "Mexico"))
        assertFalse(AnswerChecker.matches(unitedStates, "   "))
    }
}
