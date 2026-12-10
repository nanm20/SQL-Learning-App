package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sql.ChallengeDifficulty
import com.example.sql.ChallengeInteractiveState
import com.example.sql.SqlChallenge
import com.example.sql.SqlChallengesCatalog
import com.example.sql.SqlCourseUiState
import com.example.ui.components.QueryResultCard
import com.example.ui.components.SchemaTableCard
import com.example.ui.components.SqlCodeEditor
import com.example.ui.components.SqlSnippetCard
import com.example.ui.theme.SqlPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengesScreen(
    uiState: SqlCourseUiState,
    onSelectDifficulty: (ChallengeDifficulty?) -> Unit,
    onOpenChallenge: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = if (uiState.selectedChallengeDifficulty == null) {
        uiState.challenges
    } else {
        uiState.challenges.filter { it.difficulty == uiState.selectedChallengeDifficulty }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Desafíos de Entrevista y Negocio",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Pon a prueba lo aprendido con ${uiState.challenges.size} casos reales resueltos contra SQLite.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedChallengeDifficulty == null,
                            onClick = { onSelectDifficulty(null) },
                            label = { Text("Todos (${uiState.challenges.size})") }
                        )
                    }
                    items(ChallengeDifficulty.entries) { diff ->
                        FilterChip(
                            selected = uiState.selectedChallengeDifficulty == diff,
                            onClick = {
                                onSelectDifficulty(
                                    if (uiState.selectedChallengeDifficulty == diff) null else diff
                                )
                            },
                            label = { Text(diff.label) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { challenge ->
                val solved = challenge.id in uiState.progress.solvedChallenges
                val badgeColor = difficultyColor(challenge.difficulty)

                Card(
                    onClick = { onOpenChallenge(challenge.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("challenge_card_${challenge.id}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (solved) 1.5.dp else 1.dp,
                        color = if (solved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = challenge.difficulty.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (solved) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Resuelto",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Resuelto",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "+${challenge.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }

                        Text(
                            text = challenge.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = challenge.companyContext,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                challenge.tags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Resolver desafío",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeDetailScreen(
    challengeId: String,
    uiState: SqlCourseUiState,
    onBack: () -> Unit,
    onSqlChange: (String, String) -> Unit,
    onResetSql: (String) -> Unit,
    onEvaluate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val challenge: SqlChallenge? = SqlChallengesCatalog.challengeById(challengeId)
    if (challenge == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Desafío no encontrado")
        }
        return
    }

    val state = uiState.challengeStates[challenge.id]
        ?: ChallengeInteractiveState(sql = challenge.exercise.starterQuery)
    var showSchemas by rememberSaveable(challengeId) { mutableStateOf(false) }
    var showHint by rememberSaveable(challengeId) { mutableStateOf(false) }
    var showSolution by rememberSaveable(challengeId) { mutableStateOf(false) }

    val relevantSchemas = uiState.tableSchemas.filter {
        it.tableName in challenge.exercise.relevantTables
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Caso ${challenge.difficulty.label} · +${challenge.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = difficultyColor(challenge.difficulty)
                        )
                        Text(
                            text = challenge.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BusinessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = challenge.companyContext,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = challenge.exercise.prompt,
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
                            if (showSchemas) "Ocultar tablas del caso"
                            else "Ver columnas de: ${challenge.exercise.relevantTables.joinToString(", ")}"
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
                                    onColumnClick = { col ->
                                        val cur = state.sql
                                        val sp = if (cur.isNotEmpty() && !cur.endsWith(" ") && !cur.endsWith("\n")) " " else ""
                                        onSqlChange(challenge.id, "$cur$sp$col")
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    SqlCodeEditor(
                        value = state.sql,
                        onValueChange = { onSqlChange(challenge.id, it) },
                        onClearClick = { onSqlChange(challenge.id, "") },
                        minHeightDp = 160,
                        editorTestTag = "challenge_sql_editor"
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onEvaluate(challenge.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("verify_challenge_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.run_and_verify))
                        }
                        OutlinedButton(
                            onClick = { onResetSql(challenge.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar código", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showHint = !showHint }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showHint) stringResource(R.string.hide_hint) else stringResource(R.string.show_hint))
                        }
                        TextButton(onClick = { showSolution = !showSolution }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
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
                                text = "Pista: ${challenge.exercise.hint}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSolution) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            SqlSnippetCard(
                                code = challenge.exercise.solutionQuery,
                                label = "Solución de referencia",
                                onRunClick = { onSqlChange(challenge.id, challenge.exercise.solutionQuery) },
                                runLabel = "Cargar en editor"
                            )
                        }
                    }
                }

                val eval = state.evaluationResult
                if (eval != null) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (eval.passed) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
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
                                        text = if (eval.passed) "¡Desafío completado! (+${challenge.xpReward} XP)" else "Revisa tu consulta",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = eval.feedback,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                    item {
                        QueryResultCard(result = eval.executionResult)
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

private fun difficultyColor(difficulty: ChallengeDifficulty): Color {
    return when (difficulty) {
        ChallengeDifficulty.JUNIOR -> SqlPalette.LevelBeginner
        ChallengeDifficulty.MID -> SqlPalette.LevelIntermediate
        ChallengeDifficulty.SENIOR -> SqlPalette.LevelExpert
    }
}
