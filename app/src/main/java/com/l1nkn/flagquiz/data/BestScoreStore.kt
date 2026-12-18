package com.l1nkn.flagquiz.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.l1nkn.flagquiz.quiz.QuestionStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bestScoreDataStore by preferencesDataStore(name = "best_scores")

class BestScoreStore(context: Context) {
    private val dataStore = context.applicationContext.bestScoreDataStore

    val scores: Flow<Map<String, Int>> = dataStore.data.map { preferences ->
        preferences.asMap().entries.mapNotNull { (key, value) ->
            val score = value as? Int ?: return@mapNotNull null
            key.name to score
        }.toMap()
    }

    suspend fun record(difficulty: Difficulty, style: QuestionStyle, score: Int) {
        val key = intPreferencesKey(scoreKey(difficulty, style))
        dataStore.edit { preferences ->
            val current = preferences[key]
            if (current == null || score > current) {
                preferences[key] = score
            }
        }
    }

    companion object {
        fun scoreKey(difficulty: Difficulty, style: QuestionStyle): String =
            "best_${difficulty.name}_${style.name}"
    }
}
