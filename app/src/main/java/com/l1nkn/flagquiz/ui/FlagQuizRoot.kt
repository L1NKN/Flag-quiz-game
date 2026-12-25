package com.l1nkn.flagquiz.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.quiz.CountrySuggestions
import com.l1nkn.flagquiz.quiz.QuestionStyle
import kotlin.math.max

@Composable
fun FlagQuizRoot(
    state: QuizUiState,
    countries: List<Country>,
    viewModel: QuizViewModel,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .imePadding()
        when (state.screen) {
            Screen.HOME -> HomeScreen(
                difficulty = state.difficulty,
                style = state.style,
                bestScore = state.bestScore,
                onDifficulty = viewModel::selectDifficulty,
                onStyle = viewModel::selectStyle,
                onStart = viewModel::start,
                modifier = contentModifier,
            )
            Screen.QUIZ -> {
                val question = state.questions.getOrNull(state.index)
                if (question == null) {
                    Text(
                        text = "No questions available.",
                        modifier = contentModifier,
                    )
                } else {
                    val suggestions = if (question.style == QuestionStyle.TYPED && !state.revealed) {
                        // The full country list is a spelling aid, not a hint about this difficulty.
                        CountrySuggestions.suggest(countries, state.draft)
                    } else {
                        emptyList()
                    }
                    QuizScreen(
                        question = question,
                        index = state.index,
                        total = state.questions.size,
                        score = state.score,
                        draft = state.draft,
                        suggestions = suggestions,
                        revealed = state.revealed,
                        lastCorrect = state.lastCorrect,
                        selectedAnswer = state.selectedAnswer,
                        onDraftChange = viewModel::onDraftChange,
                        onSuggestion = viewModel::useSuggestion,
                        onSubmit = viewModel::submit,
                        onNext = viewModel::next,
                        modifier = contentModifier,
                    )
                }
            }
            Screen.RESULTS -> {
                val total = state.questions.size
                val best = max(state.bestScore ?: state.score, state.score)
                ResultsScreen(
                    score = state.score,
                    total = total,
                    best = best,
                    misses = state.misses,
                    onAgain = viewModel::playAgain,
                    onHome = viewModel::home,
                    modifier = contentModifier,
                )
            }
        }
    }
}
