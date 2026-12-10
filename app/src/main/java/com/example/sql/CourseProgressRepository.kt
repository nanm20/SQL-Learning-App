package com.example.sql

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sql_maestro_progress"
)

data class CourseProgress(
    val solvedExercises: Set<String> = emptySet(),
    val passedQuizzes: Set<String> = emptySet(),
    val completedLessons: Set<String> = emptySet(),
    val solvedChallenges: Set<String> = emptySet(),
    val queryHistory: List<String> = emptyList()
)

class CourseProgressRepository(private val context: Context) {

    private val solvedExercisesKey = stringSetPreferencesKey("solved_exercises")
    private val passedQuizzesKey = stringSetPreferencesKey("passed_quizzes")
    private val completedLessonsKey = stringSetPreferencesKey("completed_lessons")
    private val solvedChallengesKey = stringSetPreferencesKey("solved_challenges")
    private val queryHistoryKey = stringPreferencesKey("query_history_json")

    val progressFlow: Flow<CourseProgress> = context.progressDataStore.data.map { prefs ->
        CourseProgress(
            solvedExercises = prefs[solvedExercisesKey] ?: emptySet(),
            passedQuizzes = prefs[passedQuizzesKey] ?: emptySet(),
            completedLessons = prefs[completedLessonsKey] ?: emptySet(),
            solvedChallenges = prefs[solvedChallengesKey] ?: emptySet(),
            queryHistory = decodeHistory(prefs[queryHistoryKey])
        )
    }

    suspend fun markExerciseSolved(lessonId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[solvedExercisesKey] ?: emptySet()
            prefs[solvedExercisesKey] = current + lessonId
            val completed = prefs[completedLessonsKey] ?: emptySet()
            prefs[completedLessonsKey] = completed + lessonId
        }
    }

    suspend fun markQuizPassed(lessonId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[passedQuizzesKey] ?: emptySet()
            prefs[passedQuizzesKey] = current + lessonId
            val completed = prefs[completedLessonsKey] ?: emptySet()
            prefs[completedLessonsKey] = completed + lessonId
        }
    }

    suspend fun markChallengeSolved(challengeId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[solvedChallengesKey] ?: emptySet()
            prefs[solvedChallengesKey] = current + challengeId
        }
    }

    suspend fun recordQueryHistory(sql: String) {
        val normalized = sql.trim()
        if (normalized.isBlank()) return
        context.progressDataStore.edit { prefs ->
            val existing = decodeHistory(prefs[queryHistoryKey]).toMutableList()
            existing.removeAll { it == normalized }
            existing.add(0, normalized)
            val trimmed = existing.take(20)
            prefs[queryHistoryKey] = encodeHistory(trimmed)
        }
    }

    suspend fun resetAllProgress() {
        context.progressDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun decodeHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeHistory(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}
