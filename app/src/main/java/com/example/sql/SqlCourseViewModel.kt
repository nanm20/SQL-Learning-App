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
    val quizAnswers: Map<Int, Int> = emptyMap()
)

data class ChallengeInteractiveState(
    val sql: String = "",
    val evaluationResult: ExerciseEvaluationResult? = null
)

data class SqlCourseUiState(
    val lessons: List<SqlLesson> = SqlCurriculum.allLessons,
    val challenges: List<SqlChallenge> = SqlChallengesCatalog.challenges,
    val selectedLevelFilter: SqlLevel? = null,
    val selectedChallengeDifficulty: ChallengeDifficulty? = null,
    val progress: CourseProgress = CourseProgress(),
    val tableSchemas: List<TableSchemaInfo> = emptyList(),
    val playgroundSql: String = "SELECT nombre, precio, stock\nFROM productos\nORDER BY precio DESC\nLIMIT 6;",
    val playgroundResult: QueryExecutionResult? = null,
    val referenceSearchQuery: String = "",
    val selectedReferenceCategory: String = "Todas",
    val lessonStates: Map<String, LessonInteractiveState> = emptyMap(),
    val challengeStates: Map<String, ChallengeInteractiveState> = emptyMap(),
    val statusBanner: String? = null
) {
    val totalXp: Int
        get() {
            val lessonXp = lessons.filter { it.id in progress.completedLessons }.sumOf { it.xpReward }
            val challengeXp = challenges.filter { it.id in progress.solvedChallenges }.sumOf { it.xpReward }
            return lessonXp + challengeXp
        }

    val completionFraction: Float
        get() = if (lessons.isEmpty()) 0f else progress.completedLessons.size.toFloat() / lessons.size

    val nextRecommendedLesson: SqlLesson
        get() = lessons.firstOrNull { it.id !in progress.completedLessons } ?: lessons.first()

    val learnerTitle: String
        get() = when {
            totalXp >= 2200 -> "Arquitecto SQL"
            totalXp >= 1300 -> "Analista Senior"
            totalXp >= 600 -> "Desarrollador SQL"
            totalXp >= 150 -> "Explorador de Datos"
            else -> "Aprendiz"
        }
}

class SqlCourseViewModel(application: Application) : AndroidViewModel(application) {

    private val sandboxEngine = SqlSandboxEngine(application)
    private val progressRepo = CourseProgressRepository(application)

    private val internalState = MutableStateFlow(
        SqlCourseUiState(
            lessonStates = SqlCurriculum.allLessons.associate { lesson ->
                lesson.id to LessonInteractiveState(exerciseSql = lesson.exercise.starterQuery)
            },
            challengeStates = SqlChallengesCatalog.challenges.associate { challenge ->
                challenge.id to ChallengeInteractiveState(sql = challenge.exercise.starterQuery)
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
        executePlaygroundQuery(recordHistory = false)
    }

    fun setLevelFilter(level: SqlLevel?) {
        internalState.update { it.copy(selectedLevelFilter = level) }
    }

    fun setChallengeDifficultyFilter(difficulty: ChallengeDifficulty?) {
        internalState.update { it.copy(selectedChallengeDifficulty = difficulty) }
    }

    fun updatePlaygroundSql(sql: String) {
        internalState.update { it.copy(playgroundSql = sql, statusBanner = null) }
    }

    fun loadAndRunInPlayground(sql: String) {
        internalState.update { it.copy(playgroundSql = sql, statusBanner = null) }
        executePlaygroundQuery(recordHistory = true)
    }

    fun executePlaygroundQuery(recordHistory: Boolean = true) {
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
            if (recordHistory && result !is QueryExecutionResult.ErrorResult) {
                progressRepo.recordQueryHistory(sql)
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
            executePlaygroundQuery(recordHistory = false)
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

    fun selectQuizOption(lessonId: String, questionIndex: Int, optionIndex: Int) {
        val lesson = SqlCurriculum.lessonById(lessonId) ?: return
        internalState.update { state ->
            val current = state.lessonStates[lessonId] ?: LessonInteractiveState()
            val updatedAnswers = current.quizAnswers + (questionIndex to optionIndex)
            state.copy(
                lessonStates = state.lessonStates + (
                    lessonId to current.copy(quizAnswers = updatedAnswers)
                )
            )
        }
        val answers = internalState.value.lessonStates[lessonId]?.quizAnswers ?: emptyMap()
        val allCorrect = lesson.quizzes.indices.all { idx ->
            answers[idx] == lesson.quizzes[idx].correctIndex
        }
        if (allCorrect) {
            viewModelScope.launch {
                progressRepo.markQuizPassed(lessonId)
            }
        }
    }

    fun updateChallengeSql(challengeId: String, sql: String) {
        internalState.update { state ->
            val current = state.challengeStates[challengeId] ?: ChallengeInteractiveState()
            state.copy(
                challengeStates = state.challengeStates + (challengeId to current.copy(sql = sql))
            )
        }
    }

    fun resetChallengeSql(challengeId: String) {
        val challenge = SqlChallengesCatalog.challengeById(challengeId) ?: return
        internalState.update { state ->
            val current = state.challengeStates[challengeId] ?: ChallengeInteractiveState()
            state.copy(
                challengeStates = state.challengeStates + (
                    challengeId to current.copy(
                        sql = challenge.exercise.starterQuery,
                        evaluationResult = null
                    )
                )
            )
        }
    }

    fun evaluateChallenge(challengeId: String) {
        val challenge = SqlChallengesCatalog.challengeById(challengeId) ?: return
        val currentSql = internalState.value.challengeStates[challengeId]?.sql
            ?: challenge.exercise.starterQuery

        viewModelScope.launch {
            val eval = withContext(Dispatchers.IO) {
                sandboxEngine.evaluateExercise(currentSql, challenge.exercise)
            }
            internalState.update { state ->
                val current = state.challengeStates[challengeId] ?: ChallengeInteractiveState()
                state.copy(
                    challengeStates = state.challengeStates + (challengeId to current.copy(evaluationResult = eval))
                )
            }
            if (eval.passed) {
                progressRepo.markChallengeSolved(challengeId)
            }
        }
    }

    fun updateReferenceSearch(query: String) {
        internalState.update { it.copy(referenceSearchQuery = query) }
    }

    fun updateReferenceCategory(category: String) {
        internalState.update { it.copy(selectedReferenceCategory = category) }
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
