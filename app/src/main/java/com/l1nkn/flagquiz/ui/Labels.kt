package com.l1nkn.flagquiz.ui

import com.l1nkn.flagquiz.data.Difficulty
import com.l1nkn.flagquiz.quiz.QuestionStyle

fun Difficulty.label(): String = when (this) {
    Difficulty.EASY -> "Easy"
    Difficulty.MEDIUM -> "Medium"
    Difficulty.HARD -> "Hard"
}

fun Difficulty.blurb(): String = when (this) {
    Difficulty.EASY -> "Familiar flags. The other choices are from different parts of the world."
    Difficulty.MEDIUM -> "A wider set. The other choices are from the same region."
    Difficulty.HARD -> "Every flag in the quiz, with lookalike countries as the other choices."
}

fun QuestionStyle.label(): String = when (this) {
    QuestionStyle.MULTIPLE_CHOICE -> "Choices"
    QuestionStyle.TYPED -> "Typed"
    QuestionStyle.MIXED -> "Mixed"
}

fun QuestionStyle.blurb(): String = when (this) {
    QuestionStyle.MULTIPLE_CHOICE -> "Pick the country from four names."
    QuestionStyle.TYPED -> "Type the country. Suggestions appear as you spell it."
    QuestionStyle.MIXED -> "Each question is either four choices or a typed answer."
}
