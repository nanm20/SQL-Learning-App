package com.example.sql

enum class SqlLevel(
    val title: String,
    val badge: String,
    val subtitle: String,
    val order: Int
) {
    BEGINNER(
        title = "Principiante",
        badge = "Nivel 1",
        subtitle = "Tablas, SELECT, filtros y orden",
        order = 1
    ),
    INTERMEDIATE(
        title = "Intermedio",
        badge = "Nivel 2",
        subtitle = "Agregaciones, lógica CASE y cambios",
        order = 2
    ),
    ADVANCED(
        title = "Avanzado",
        badge = "Nivel 3",
        subtitle = "JOINs, relaciones y subconsultas",
        order = 3
    ),
    EXPERT(
        title = "Experto",
        badge = "Nivel 4",
        subtitle = "CTEs, funciones de ventana e índices",
        order = 4
    )
}

data class LessonSection(
    val title: String,
    val body: String,
    val codeSnippet: String? = null,
    val tip: String? = null,
    val warning: String? = null
)

data class PracticalExample(
    val title: String,
    val explanation: String,
    val query: String
)

data class SqlExercise(
    val prompt: String,
    val starterQuery: String,
    val solutionQuery: String,
    val hint: String,
    val relevantTables: List<String>,
    val isMutationExercise: Boolean = false,
    val verificationQuery: String? = null,
    val orderMatters: Boolean = false
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class SqlLesson(
    val id: String,
    val number: Int,
    val level: SqlLevel,
    val title: String,
    val summary: String,
    val analogy: String,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val sections: List<LessonSection>,
    val examples: List<PracticalExample>,
    val exercise: SqlExercise,
    val quiz: QuizQuestion
)

data class SqlReferenceItem(
    val id: String,
    val keyword: String,
    val category: String,
    val syntax: String,
    val description: String,
    val exampleQuery: String
)

data class TableColumnInfo(
    val name: String,
    val type: String,
    val isPrimaryKey: Boolean = false,
    val foreignKeyHint: String? = null
)

data class TableSchemaInfo(
    val tableName: String,
    val description: String,
    val columns: List<TableColumnInfo>,
    val rowCount: Int
)

sealed interface QueryExecutionResult {
    data class TableResult(
        val columns: List<String>,
        val rows: List<List<String?>>,
        val executionTimeMs: Long
    ) : QueryExecutionResult

    data class MutationResult(
        val message: String,
        val rowsAffected: Int,
        val executionTimeMs: Long
    ) : QueryExecutionResult

    data class ErrorResult(
        val friendlyTitle: String,
        val friendlyExplanation: String,
        val rawError: String
    ) : QueryExecutionResult
}

data class ExerciseEvaluationResult(
    val passed: Boolean,
    val feedback: String,
    val executionResult: QueryExecutionResult
)
