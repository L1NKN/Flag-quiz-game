package com.l1nkn.flagquiz

import android.app.Application
import com.l1nkn.flagquiz.data.BestScoreStore
import com.l1nkn.flagquiz.data.CountryRepository
import com.l1nkn.flagquiz.quiz.QuizEngine

class FlagQuizApp : Application() {
    val repository by lazy { CountryRepository(this) }
    val bestScores by lazy { BestScoreStore(this) }
    val engine by lazy { QuizEngine() }
}
