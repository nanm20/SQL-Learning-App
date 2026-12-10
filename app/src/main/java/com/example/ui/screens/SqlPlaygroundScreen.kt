package com.example.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sql.SqlCourseUiState
import com.example.ui.components.QueryResultCard
import com.example.ui.components.SchemaTableCard
import com.example.ui.components.SqlCodeEditor

private val PLAYGROUND_PRESETS = listOf(
    "Catálogo" to "SELECT nombre, precio, stock\nFROM productos\nORDER BY precio DESC\nLIMIT 6;",
    "JOIN Pedidos" to "SELECT pe.id AS pedido, cl.nombre AS cliente, pe.estado, pe.total\nFROM pedidos pe\nINNER JOIN clientes cl ON pe.cliente_id = cl.id\nORDER BY pe.fecha DESC;",
    "Top Clientes" to "WITH gasto AS (\n  SELECT cliente_id, SUM(total) AS total_gastado\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.total_gastado\nFROM clientes c\nJOIN gasto g ON c.id = g.cliente_id\nORDER BY g.total_gastado DESC;",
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
                            text = "Motor SQLite real con 7 tablas de práctica",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
        ModalBottomSheet(
            onDismissRequest = { showSchemaSheet = false },
            sheetState = sheetState
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Esquema de la base de datos",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Toca 'SELECT *' para explorar una tabla o toca una columna para insertarla en tu consulta.",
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
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}
