package com.l1nkn.flagquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.l1nkn.flagquiz.ui.FlagQuizRoot
import com.l1nkn.flagquiz.ui.QuizViewModel
import com.l1nkn.flagquiz.ui.theme.FlagQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FlagQuizApp
        setContent {
            FlagQuizTheme {
                val viewModel: QuizViewModel = viewModel(
                    factory = QuizViewModel.factory(app.repository, app.bestScores, app.engine),
                )
                val state by viewModel.state.collectAsState()
                FlagQuizRoot(state = state, countries = viewModel.countries, viewModel = viewModel)
            }
        }
    }
}
