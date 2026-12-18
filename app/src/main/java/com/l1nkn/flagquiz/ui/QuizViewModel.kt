package com.l1nkn.flagquiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.l1nkn.flagquiz.data.BestScoreStore
import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.data.CountryRepository
import com.l1nkn.flagquiz.data.Difficulty
import com.l1nkn.flagquiz.quiz.QuestionStyle
import com.l1nkn.flagquiz.quiz.QuizEngine
import com.l1nkn.flagquiz.quiz.AnswerChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    val countries: List<Country>,
    private val bestScores: BestScoreStore,
    private val engine: QuizEngine,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                bestScores.scores,
                _state.map { state -> state.difficulty to state.style }.distinctUntilChanged(),
            ) { scores, (difficulty, style) ->
                scores[BestScoreStore.scoreKey(difficulty, style)]
            }.collect { best ->
                _state.update { state -> state.copy(bestScore = best) }
            }
        }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        if (_state.value.screen != Screen.HOME) return
        _state.update { state -> state.copy(difficulty = difficulty) }
    }

    fun selectStyle(style: QuestionStyle) {
        if (_state.value.screen != Screen.HOME) return
        _state.update { state -> state.copy(style = style) }
    }

    fun start() {
        val state = _state.value
        val questions = engine.buildRound(countries, state.difficulty, state.style)
        _state.update {
            it.copy(
                screen = Screen.QUIZ,
                questions = questions,
                index = 0,
                score = 0,
                draft = "",
                selectedAnswer = null,
                revealed = false,
                lastCorrect = false,
                misses = emptyList(),
            )
        }
    }

    fun onDraftChange(value: String) {
        if (_state.value.revealed) return
        _state.update { state -> state.copy(draft = value) }
    }

    fun useSuggestion(name: String) {
        if (_state.value.revealed) return
        _state.update { state -> state.copy(draft = name) }
    }

    fun submit(answer: String) {
        val state = _state.value
        if (state.screen != Screen.QUIZ || state.revealed) return
        val question = state.questions.getOrNull(state.index) ?: return
        val trimmed = answer.trim()
        if (trimmed.isEmpty()) return
        val correct = AnswerChecker.matches(question.country, trimmed)
        _state.update {
            it.copy(
                revealed = true,
                selectedAnswer = trimmed,
                lastCorrect = correct,
                score = it.score + if (correct) 1 else 0,
                misses = if (correct) it.misses else it.misses + Miss(question.country, trimmed),
                draft = if (question.style == QuestionStyle.TYPED) trimmed else it.draft,
            )
        }
    }

    fun next() {
        val state = _state.value
        if (state.screen != Screen.QUIZ || !state.revealed) return
        val finished = state.index >= state.questions.lastIndex
        if (finished) {
            val score = state.score
            viewModelScope.launch {
                bestScores.record(state.difficulty, state.style, score)
            }
            _state.update { it.copy(screen = Screen.RESULTS) }
            return
        }
        _state.update {
            it.copy(
                index = it.index + 1,
                draft = "",
                selectedAnswer = null,
                revealed = false,
                lastCorrect = false,
            )
        }
    }

    fun playAgain() {
        start()
    }

    fun home() {
        _state.update {
            it.copy(
                screen = Screen.HOME,
                questions = emptyList(),
                index = 0,
                score = 0,
                draft = "",
                selectedAnswer = null,
                revealed = false,
                lastCorrect = false,
                misses = emptyList(),
            )
        }
    }

    companion object {
        fun factory(
            repository: CountryRepository,
            bestScores: BestScoreStore,
            engine: QuizEngine,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return QuizViewModel(repository.countries, bestScores, engine) as T
                }
                error("Unknown ViewModel: ${modelClass.name}")
            }
        }
    }
}
