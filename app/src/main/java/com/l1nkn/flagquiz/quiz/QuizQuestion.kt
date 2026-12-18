package com.l1nkn.flagquiz.quiz

import com.l1nkn.flagquiz.data.Country

data class QuizQuestion(
    val country: Country,
    val style: QuestionStyle,
    val choices: List<String>,
)
