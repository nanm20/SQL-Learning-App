package com.example.sql

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LessonInteractiveState(
    val exampleResults: Map<Int, QueryExecutionResult> = emptyMap(),
    val exerciseSql: String = "",
    val evaluationResult: ExerciseEvaluationResult? = null,
    val selectedQuizOption: Int? = null,
    val quizSubmitted: Boolean = false
)

data class SqlCourseUiState(
    val lessons: List<SqlLesson> = SqlCurriculum.allLessons,
    val selectedLevelFilter: SqlLevel? = null,
    val progress: CourseProgress = CourseProgress(),
    val tableSchemas: List<TableSchemaInfo> = emptyList(),
    val playgroundSql: String = "SELECT nombre, precio, stock\nFROM productos\nORDER BY precio DESC\nLIMIT 6;",
    val playgroundResult: QueryExecutionResult? = null,
    val referenceSearchQuery: String = "",
    val selectedReferenceCategory: String = "Todas",
    val lessonStates: Map<String, LessonInteractiveState> = emptyMap(),
    val statusBanner: String? = null
) {
    val totalXp: Int
        get() = lessons.filter { it.id in progress.completedLessons }.sumOf { it.xpReward }

    val completionFraction: Float
        get() = if (lessons.isEmpty()) 0f else progress.completedLessons.size.toFloat() / lessons.size

    val nextRecommendedLesson: SqlLesson
        get() = lessons.firstOrNull { it.id !in progress.completedLessons } ?: lessons.first()
}

class SqlCourseViewModel(application: Application) : AndroidViewModel(application) {

    private val sandboxEngine = SqlSandboxEngine(application)
    private val progressRepo = CourseProgressRepository(application)

    private val internalState = MutableStateFlow(
        SqlCourseUiState(
            lessonStates = SqlCurriculum.allLessons.associate { lesson ->
                lesson.id to LessonInteractiveState(exerciseSql = lesson.exercise.starterQuery)
            }
        )
    )

    val uiState: StateFlow<SqlCourseUiState> = combine(
        internalState,
        progressRepo.progressFlow
    ) { state, progress ->
        state.copy(progress = progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = internalState.value
    )

    init {
        refreshSchemas()
        executePlaygroundQuery()
    }

    fun setLevelFilter(level: SqlLevel?) {
        internalState.update { it.copy(selectedLevelFilter = level) }
    }

    fun updatePlaygroundSql(sql: String) {
        internalState.update { it.copy(playgroundSql = sql, statusBanner = null) }
    }

    fun loadAndRunInPlayground(sql: String) {
        internalState.update { it.copy(playgroundSql = sql, statusBanner = null) }
        executePlaygroundQuery()
    }

    fun executePlaygroundQuery() {
        val sql = internalState.value.playgroundSql
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                sandboxEngine.executePlaygroundQuery(sql)
            }
            val schemas = withContext(Dispatchers.IO) {
                sandboxEngine.getTableSchemas()
            }
            internalState.update {
                it.copy(playgroundResult = result, tableSchemas = schemas)
            }
        }
    }

    fun resetPlaygroundDatabase() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                sandboxEngine.resetPlaygroundDatabase()
            }
            val schemas = withContext(Dispatchers.IO) {
                sandboxEngine.getTableSchemas()
            }
            internalState.update {
                it.copy(
                    tableSchemas = schemas,
                    statusBanner = "Base de datos restaurada a los valores originales."
                )
            }
            executePlaygroundQuery()
        }
    }

    fun dismissStatusBanner() {
        internalState.update { it.copy(statusBanner = null) }
    }

    fun runLessonExample(lessonId: String, exampleIndex: Int, query: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                sandboxEngine.executePlaygroundQuery(query)
            }
            internalState.update { state ->
                val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
                val updatedMap = current.exampleResults + (exampleIndex to result)
                state.copy(
                    lessonStates = state.lessonStates + (lessonId to current.copy(exampleResults = updatedMap))
                )
            }
        }
    }

    fun updateExerciseSql(lessonId: String, sql: String) {
        internalState.update { state ->
            val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
            state.copy(
                lessonStates = state.lessonStates + (lessonId to current.copy(exerciseSql = sql))
            )
        }
    }

    fun resetExerciseSql(lessonId: String) {
        val lesson = SqlCurriculum.lessonById(lessonId) ?: return
        internalState.update { state ->
            val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
            state.copy(
                lessonStates = state.lessonStates + (
                    lessonId to current.copy(
                        exerciseSql = lesson.exercise.starterQuery,
                        evaluationResult = null
                    )
                )
            )
        }
    }

    fun evaluateLessonExercise(lessonId: String) {
        val lesson = SqlCurriculum.lessonById(lessonId) ?: return
        val currentSql = internalState.value.lessonStates[lessonId]?.exerciseSql
            ?: lesson.exercise.starterQuery

        viewModelScope.launch {
            val eval = withContext(Dispatchers.IO) {
                sandboxEngine.evaluateExercise(currentSql, lesson.exercise)
            }
            internalState.update { state ->
                val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
                state.copy(
                    lessonStates = state.lessonStates + (lessonId to current.copy(evaluationResult = eval))
                )
            }
            if (eval.passed) {
                progressRepo.markExerciseSolved(lessonId)
            }
        }
    }

    fun selectQuizOption(lessonId: String, optionIndex: Int) {
        internalState.update { state ->
            val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
            state.copy(
                lessonStates = state.lessonStates + (
                    lessonId to current.copy(
                        selectedQuizOption = optionIndex,
                        quizSubmitted = true
                    )
                )
            )
        }
        val lesson = SqlCurriculum.lessonById(lessonId) ?: return
        if (optionIndex == lesson.quiz.correctIndex) {
            viewModelScope.launch {
                progressRepo.markQuizPassed(lessonId)
            }
        }
    }

    fun updateReferenceSearch(query: String) {
        internalState.update { it.copy(referenceSearchQuery = query) }
    }

    fun updateReferenceCategory(category: String) {
        internalState.update { it.copy(selectedReferenceCategory = category) }
    }

    fun resetAllCourseProgress() {
        viewModelScope.launch {
            progressRepo.resetAllProgress()
            internalState.update {
                it.copy(statusBanner = "Progreso del curso reiniciado.")
            }
        }
    }

    private fun refreshSchemas() {
        viewModelScope.launch {
            val schemas = withContext(Dispatchers.IO) {
                sandboxEngine.getTableSchemas()
            }
            internalState.update { it.copy(tableSchemas = schemas) }
        }
    }
}
