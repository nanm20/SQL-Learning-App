package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sql.LessonInteractiveState
import com.example.sql.SqlCourseUiState
import com.example.sql.SqlCurriculum
import com.example.sql.SqlLesson
import com.example.ui.components.LessonVisualDiagram
import com.example.ui.components.QueryResultCard
import com.example.ui.components.SchemaTableCard
import com.example.ui.components.SqlCodeEditor
import com.example.ui.components.SqlSnippetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    uiState: SqlCourseUiState,
    onBack: () -> Unit,
    onNavigateToLesson: (String) -> Unit,
    onRunExample: (lessonId: String, index: Int, query: String) -> Unit,
    onOpenInConsole: (String) -> Unit,
    onExerciseSqlChange: (lessonId: String, sql: String) -> Unit,
    onResetExerciseSql: (lessonId: String) -> Unit,
    onEvaluateExercise: (lessonId: String) -> Unit,
    onSelectQuizOption: (lessonId: String, questionIndex: Int, optionIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lesson = SqlCurriculum.lessonById(lessonId)
    if (lesson == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Lección no encontrada")
        }
        return
    }

    val interactiveState = uiState.lessonStates[lesson.id]
        ?: LessonInteractiveState(exerciseSql = lesson.exercise.starterQuery)
    var selectedTab by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    val nextLesson = SqlCurriculum.nextLessonAfter(lesson.id)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lección ${lesson.number} · ${lesson.level.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = levelColor(lesson.level)
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_button_cd)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.widthIn(max = 760.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.tab_learn)) },
                    modifier = Modifier.testTag("tab_learn")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        val solved = lesson.id in uiState.progress.solvedExercises
                        Text(if (solved) "Ejercicio ✓" else stringResource(R.string.tab_practice))
                    },
                    modifier = Modifier.testTag("tab_practice")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        val passed = lesson.id in uiState.progress.passedQuizzes
                        Text(if (passed) "Repaso ✓" else "${stringResource(R.string.tab_quiz)} (${lesson.quizzes.size})")
                    },
                    modifier = Modifier.testTag("tab_quiz")
                )
            }

            when (selectedTab) {
                0 -> LessonExplainTab(
                    lesson = lesson,
                    interactiveState = interactiveState,
                    onRunExample = { idx, query -> onRunExample(lesson.id, idx, query) },
                    onOpenInConsole = onOpenInConsole,
                    onGoToExercise = { selectedTab = 1 }
                )
                1 -> LessonExerciseTab(
                    lesson = lesson,
                    uiState = uiState,
                    interactiveState = interactiveState,
                    onSqlChange = { onExerciseSqlChange(lesson.id, it) },
                    onResetSql = { onResetExerciseSql(lesson.id) },
                    onEvaluate = { onEvaluateExercise(lesson.id) },
                    onGoToQuiz = { selectedTab = 2 }
                )
                2 -> LessonQuizTab(
                    lesson = lesson,
                    interactiveState = interactiveState,
                    nextLesson = nextLesson,
                    onSelectOption = { qIdx, optIdx -> onSelectQuizOption(lesson.id, qIdx, optIdx) },
                    onNextLesson = { next -> onNavigateToLesson(next.id) },
                    onFinishCourse = onBack
                )
            }
        }
    }
}

@Composable
private fun LessonExplainTab(
    lesson: SqlLesson,
    interactiveState: LessonInteractiveState,
    onRunExample: (Int, String) -> Unit,
    onOpenInConsole: (String) -> Unit,
    onGoToExercise: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "En palabras simples",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = lesson.analogy,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        if (lesson.diagramType != null) {
            item {
                LessonVisualDiagram(diagramType = lesson.diagramType)
            }
        }

        itemsIndexed(lesson.sections) { _, section ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = section.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (section.codeSnippet != null) {
                        SqlSnippetCard(
                            code = section.codeSnippet,
                            label = "Sintaxis",
                            onRunClick = { onOpenInConsole(section.codeSnippet) },
                            runLabel = "Consola"
                        )
                    }
                    if (section.tip != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TipsAndUpdates,
                                    contentDescription = "Consejo",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = section.tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    if (section.warning != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Advertencia",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = section.warning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Ejemplos prácticos ejecutables",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        itemsIndexed(lesson.examples) { index, example ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = example.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = example.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SqlSnippetCard(
                        code = example.query,
                        label = "Ejemplo ${index + 1}",
                        onRunClick = { onRunExample(index, example.query) },
                        runLabel = "Ejecutar"
                    )
                    val result = interactiveState.exampleResults[index]
                    if (result != null) {
                        QueryResultCard(result = result)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onOpenInConsole(example.query) }) {
                            Icon(
                                imageVector = Icons.Rounded.Terminal,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar en Consola SQL")
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onGoToExercise,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("go_to_exercise_button")
            ) {
                Text("Practicar con el ejercicio interactivo")
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LessonExerciseTab(
    lesson: SqlLesson,
    uiState: SqlCourseUiState,
    interactiveState: LessonInteractiveState,
    onSqlChange: (String) -> Unit,
    onResetSql: () -> Unit,
    onEvaluate: () -> Unit,
    onGoToQuiz: () -> Unit
) {
    var showSchemas by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var showHint by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var showSolution by rememberSaveable(lesson.id) { mutableStateOf(false) }

    val relevantSchemas = uiState.tableSchemas.filter {
        it.tableName in lesson.exercise.relevantTables
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Reto práctico (+${lesson.xpReward} XP)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = lesson.exercise.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showSchemas = !showSchemas },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (showSchemas) "Ocultar tablas del reto"
                    else "Ver columnas de: ${lesson.exercise.relevantTables.joinToString(", ")}"
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (showSchemas) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = showSchemas) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    relevantSchemas.forEach { schema ->
                        SchemaTableCard(
                            schema = schema,
                            onColumnClick = { colName ->
                                val current = interactiveState.exerciseSql
                                val spacer = if (current.isNotEmpty() && !current.endsWith(" ") && !current.endsWith("\n")) " " else ""
                                onSqlChange("$current$spacer$colName")
                            }
                        )
                    }
                }
            }
        }

        item {
            SqlCodeEditor(
                value = interactiveState.exerciseSql,
                onValueChange = onSqlChange,
                onClearClick = { onSqlChange("") },
                editorTestTag = "exercise_sql_editor"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEvaluate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("verify_exercise_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.run_and_verify))
                }
                OutlinedButton(
                    onClick = onResetSql,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reiniciar código",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = { showHint = !showHint },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showHint) stringResource(R.string.hide_hint) else stringResource(R.string.show_hint))
                }
                TextButton(
                    onClick = { showSolution = !showSolution },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showSolution) stringResource(R.string.hide_solution) else stringResource(R.string.show_solution))
                }
            }

            AnimatedVisibility(visible = showHint) {
                Card(
                    modifier = Modifier.padding(top = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        text = "Pista: ${lesson.exercise.hint}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showSolution) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    SqlSnippetCard(
                        code = lesson.exercise.solutionQuery,
                        label = "Solución sugerida",
                        onRunClick = { onSqlChange(lesson.exercise.solutionQuery) },
                        runLabel = "Usar en editor"
                    )
                }
            }
        }

        val eval = interactiveState.evaluationResult
        if (eval != null) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (eval.passed) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (eval.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (eval.passed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (eval.passed) "¡Reto superado!" else "Aún no coincide",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (eval.passed) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                            Text(
                                text = eval.feedback,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (eval.passed) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                    }
                }
            }

            item {
                QueryResultCard(result = eval.executionResult)
            }

            if (eval.passed) {
                item {
                    Button(
                        onClick = onGoToQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Completar repaso (${lesson.quizzes.size} preguntas)")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LessonQuizTab(
    lesson: SqlLesson,
    interactiveState: LessonInteractiveState,
    nextLesson: SqlLesson?,
    onSelectOption: (questionIndex: Int, optionIndex: Int) -> Unit,
    onNextLesson: (SqlLesson) -> Unit,
    onFinishCourse: () -> Unit
) {
    val correctCount = lesson.quizzes.indices.count { qIdx ->
        interactiveState.quizAnswers[qIdx] == lesson.quizzes[qIdx].correctIndex
    }
    val allAnsweredCorrectly = correctCount == lesson.quizzes.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (allAnsweredCorrectly) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (allAnsweredCorrectly) "¡Repaso completado al 100%!" else "Responde las ${lesson.quizzes.size} preguntas clave",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "$correctCount / ${lesson.quizzes.size} correctas",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        itemsIndexed(lesson.quizzes) { qIdx, quiz ->
            val selectedOpt = interactiveState.quizAnswers[qIdx]
            val submitted = selectedOpt != null

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pregunta ${qIdx + 1} de ${lesson.quizzes.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = quiz.question,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    quiz.options.forEachIndexed { optIdx, option ->
                        val isSelected = selectedOpt == optIdx
                        val isCorrect = optIdx == quiz.correctIndex

                        val containerColor = when {
                            submitted && isCorrect -> MaterialTheme.colorScheme.secondaryContainer
                            submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                        val borderColor = when {
                            submitted && isCorrect -> MaterialTheme.colorScheme.secondary
                            submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }

                        Surface(
                            onClick = { onSelectOption(qIdx, optIdx) },
                            shape = MaterialTheme.shapes.small,
                            color = containerColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("quiz_${qIdx}_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${'A' + optIdx}.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (submitted && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Respuesta correcta",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    if (submitted) {
                        val isRight = selectedOpt == quiz.correctIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isRight) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                            }
                        ) {
                            Text(
                                text = quiz.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (allAnsweredCorrectly) {
            item {
                if (nextLesson != null) {
                    Button(
                        onClick = { onNextLesson(nextLesson) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("next_lesson_button")
                    ) {
                        Text("Siguiente: Lección ${nextLesson.number} · ${nextLesson.title}")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = onFinishCourse,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("¡Curso completado! Volver al inicio")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
