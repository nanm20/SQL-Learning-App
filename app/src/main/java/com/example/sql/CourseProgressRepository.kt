package com.example.sql

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sql_maestro_progress"
)

data class CourseProgress(
    val solvedExercises: Set<String> = emptySet(),
    val passedQuizzes: Set<String> = emptySet(),
    val completedLessons: Set<String> = emptySet()
)

class CourseProgressRepository(private val context: Context) {

    private val solvedExercisesKey = stringSetPreferencesKey("solved_exercises")
    private val passedQuizzesKey = stringSetPreferencesKey("passed_quizzes")
    private val completedLessonsKey = stringSetPreferencesKey("completed_lessons")

    val progressFlow: Flow<CourseProgress> = context.progressDataStore.data.map { prefs ->
        CourseProgress(
            solvedExercises = prefs[solvedExercisesKey] ?: emptySet(),
            passedQuizzes = prefs[passedQuizzesKey] ?: emptySet(),
            completedLessons = prefs[completedLessonsKey] ?: emptySet()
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

    suspend fun resetAllProgress() {
        context.progressDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
