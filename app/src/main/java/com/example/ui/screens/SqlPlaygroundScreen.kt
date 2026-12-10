package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.sql.SqlCourseUiState
import com.example.ui.components.DatabaseErdDiagram
import com.example.ui.components.QueryResultCard
import com.example.ui.components.SchemaTableCard
import com.example.ui.components.SqlCodeEditor
import com.example.ui.components.highlightSql
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SqlPalette

private val PLAYGROUND_PRESETS = listOf(
    "Catálogo" to "SELECT nombre, precio, stock\nFROM productos\nORDER BY precio DESC\nLIMIT 6;",
    "JOIN Pedidos" to "SELECT pe.id AS pedido, cl.nombre AS cliente, pe.estado, pe.total\nFROM pedidos pe\nINNER JOIN clientes cl ON pe.cliente_id = cl.id\nORDER BY pe.fecha DESC;",
    "Top Clientes" to "WITH gasto AS (\n  SELECT cliente_id, SUM(total) AS total_gastado\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.total_gastado\nFROM clientes c\nJOIN gasto g ON c.id = g.cliente_id\nORDER BY g.total_gastado DESC;",
    "Jerarquía" to "WITH RECURSIVE arbol AS (\n  SELECT id, nombre, jefe_id, 1 AS nivel FROM empleados WHERE jefe_id IS NULL\n  UNION ALL\n  SELECT e.id, e.nombre, e.jefe_id, a.nivel + 1 FROM empleados e JOIN arbol a ON e.jefe_id = a.id\n)\nSELECT nombre, nivel FROM arbol ORDER BY nivel, nombre;",
    "Ranking Salarios" to "SELECT nombre, departamento_id, salario,\n  RANK() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS puesto\nFROM empleados;"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SqlPlaygroundScreen(
    uiState: SqlCourseUiState,
    onSqlChange: (String) -> Unit,
    onExecuteClick: () -> Unit,
    onLoadAndRun: (String) -> Unit,
    onResetDbClick: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSchemaSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Consola SQL en vivo",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Motor SQLite real · Soporta DDL, CTEs y Ventanas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showHistorySheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Historial de consultas"
                            )
                        }
                        OutlinedButton(
                            onClick = { showSchemaSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_schema_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tablas (${uiState.tableSchemas.size})")
                        }
                    }
                }
            }

            if (uiState.statusBanner != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.statusBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissBanner) {
                                Text("OK")
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Consultas de ejemplo rápido",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PLAYGROUND_PRESETS) { (label, query) ->
                            AssistChip(
                                onClick = { onLoadAndRun(query) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            item {
                SqlCodeEditor(
                    value = uiState.playgroundSql,
                    onValueChange = onSqlChange,
                    minHeightDp = 152,
                    onClearClick = { onSqlChange("") },
                    editorTestTag = "playground_sql_editor"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExecuteClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("playground_run_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.run_query))
                    }
                    OutlinedButton(
                        onClick = onResetDbClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reset_db_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.reset_db))
                    }
                }
            }

            if (uiState.playgroundResult != null) {
                item {
                    QueryResultCard(result = uiState.playgroundResult)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showSchemaSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var schemaTab by remember { mutableIntStateOf(0) }

        ModalBottomSheet(
            onDismissRequest = { showSchemaSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SecondaryTabRow(selectedTabIndex = schemaTab) {
                    Tab(
                        selected = schemaTab == 0,
                        onClick = { schemaTab = 0 },
                        text = { Text("Tablas (${uiState.tableSchemas.size})") }
                    )
                    Tab(
                        selected = schemaTab == 1,
                        onClick = { schemaTab = 1 },
                        text = { Text("Mapa Relacional (ERD)") }
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (schemaTab == 1) {
                        item {
                            DatabaseErdDiagram(
                                onTableTap = { table ->
                                    showSchemaSheet = false
                                    onLoadAndRun("SELECT * FROM $table;")
                                }
                            )
                        }
                    } else {
                        item {
                            Text(
                                text = "Toca 'SELECT *' para explorar una tabla o toca una columna para insertarla.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(uiState.tableSchemas, key = { it.tableName }) { schema ->
                            SchemaTableCard(
                                schema = schema,
                                onSelectTableClick = { table ->
                                    showSchemaSheet = false
                                    onLoadAndRun("SELECT * FROM $table;")
                                },
                                onColumnClick = { colName ->
                                    val current = uiState.playgroundSql
                                    val spacer = if (current.isNotEmpty() && !current.endsWith(" ") && !current.endsWith("\n")) " " else ""
                                    onSqlChange("$current$spacer$colName")
                                    showSchemaSheet = false
                                }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    if (showHistorySheet) {
        val historySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = historySheetState
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Historial de consultas",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Toca cualquier consulta ejecutada anteriormente para cargarla y correrla de nuevo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (uiState.progress.queryHistory.isEmpty()) {
                    item {
                        Text(
                            text = "Aún no hay consultas en el historial. Ejecuta una consulta para guardarla aquí.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(uiState.progress.queryHistory) { query ->
                        Surface(
                            onClick = {
                                showHistorySheet = false
                                onLoadAndRun(query)
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = SqlPalette.EditorBg,
                            border = BorderStroke(1.dp, SqlPalette.EditorBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = highlightSql(query),
                                style = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.5.sp,
                                    color = SqlPalette.EditorText
                                ),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}
