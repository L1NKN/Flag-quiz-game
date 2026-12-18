package com.l1nkn.flagquiz.ui

import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.data.Difficulty
import com.l1nkn.flagquiz.quiz.QuestionStyle
import com.l1nkn.flagquiz.quiz.QuizQuestion

enum class Screen {
    HOME,
    QUIZ,
    RESULTS,
}

data class Miss(
    val country: Country,
    val givenAnswer: String,
)

data class QuizUiState(
    val screen: Screen = Screen.HOME,
    val difficulty: Difficulty = Difficulty.EASY,
    val style: QuestionStyle = QuestionStyle.MULTIPLE_CHOICE,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val score: Int = 0,
    val draft: String = "",
    val selectedAnswer: String? = null,
    val revealed: Boolean = false,
    val lastCorrect: Boolean = false,
    val misses: List<Miss> = emptyList(),
    val bestScore: Int? = null,
)
