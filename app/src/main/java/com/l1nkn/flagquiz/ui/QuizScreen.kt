package com.l1nkn.flagquiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.l1nkn.flagquiz.data.Country
import com.l1nkn.flagquiz.quiz.AnswerChecker
import com.l1nkn.flagquiz.quiz.QuestionStyle
import com.l1nkn.flagquiz.quiz.QuizQuestion

@Composable
fun QuizScreen(
    question: QuizQuestion,
    index: Int,
    total: Int,
    score: Int,
    draft: String,
    suggestions: List<Country>,
    revealed: Boolean,
    lastCorrect: Boolean,
    selectedAnswer: String?,
    onDraftChange: (String) -> Unit,
    onSuggestion: (String) -> Unit,
    onSubmit: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(index, revealed) {
        if (revealed) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Question ${index + 1} of $total",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Score $score",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        FlagCard(
            code = question.country.code,
            contentDescription = if (revealed) "Flag of ${question.country.name}" else "Country flag",
        )
        if (revealed) {
            Feedback(lastCorrect = lastCorrect, countryName = question.country.name, selectedAnswer = selectedAnswer)
        }
        when (question.style) {
            QuestionStyle.MULTIPLE_CHOICE -> ChoiceList(
                choices = question.choices,
                country = question.country,
                revealed = revealed,
                selectedAnswer = selectedAnswer,
                onSubmit = onSubmit,
            )
            QuestionStyle.TYPED -> TypedAnswer(
                draft = draft,
                suggestions = suggestions,
                revealed = revealed,
                onDraftChange = onDraftChange,
                onSuggestion = onSuggestion,
                onSubmit = onSubmit,
            )
            QuestionStyle.MIXED -> error("Questions are multiple choice or typed before they are shown")
        }
        if (revealed) {
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (index == total - 1) "See results" else "Next")
            }
        }
    }
}

@Composable
private fun FlagCard(code: String, contentDescription: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF4F5F7),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            FlagImage(
                code = code,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun Feedback(lastCorrect: Boolean, countryName: String, selectedAnswer: String?) {
    val color = if (lastCorrect) Color(0xFF1B7F4E) else MaterialTheme.colorScheme.error
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = if (lastCorrect) "Correct" else "It was $countryName",
            style = MaterialTheme.typography.titleLarge,
            color = color,
        )
        if (!lastCorrect && !selectedAnswer.isNullOrBlank()) {
            Text(
                text = "You answered $selectedAnswer",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChoiceList(
    choices: List<String>,
    country: Country,
    revealed: Boolean,
    selectedAnswer: String?,
    onSubmit: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { choice ->
            val correctChoice = AnswerChecker.matches(country, choice)
            val selected = choice == selectedAnswer
            val container = when {
                revealed && correctChoice -> Color(0xFF1B7F4E)
                revealed && selected -> MaterialTheme.colorScheme.error
                revealed -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.primary
            }
            val onColor = when {
                revealed && correctChoice -> Color.White
                revealed && selected -> MaterialTheme.colorScheme.onError
                revealed -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.onPrimary
            }
            Button(
                onClick = { onSubmit(choice) },
                enabled = !revealed,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = onColor,
                    disabledContainerColor = container,
                    disabledContentColor = onColor,
                ),
            ) {
                Text(text = choice, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun TypedAnswer(
    draft: String,
    suggestions: List<Country>,
    revealed: Boolean,
    onDraftChange: (String) -> Unit,
    onSuggestion: (String) -> Unit,
    onSubmit: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            enabled = !revealed,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Country") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit(draft) }),
        )
        if (!revealed) {
            suggestions.forEach { country ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSuggestion(country.name) },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = country.name,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Button(
                onClick = { onSubmit(draft) },
                enabled = draft.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Submit")
            }
        }
    }
}
