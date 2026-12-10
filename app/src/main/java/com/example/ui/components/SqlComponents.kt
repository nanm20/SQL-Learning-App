package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sql.QueryExecutionResult
import com.example.sql.TableSchemaInfo
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SqlPalette

private val SQL_KEYWORDS = setOf(
    "SELECT", "FROM", "WHERE", "AND", "OR", "NOT", "IN", "BETWEEN", "LIKE",
    "IS", "NULL", "AS", "ORDER", "BY", "ASC", "DESC", "LIMIT", "OFFSET",
    "DISTINCT", "GROUP", "HAVING", "JOIN", "INNER", "LEFT", "RIGHT", "CROSS", "ON",
    "CASE", "WHEN", "THEN", "ELSE", "END", "INSERT", "INTO", "VALUES",
    "UPDATE", "SET", "DELETE", "EXISTS", "WITH", "RECURSIVE", "OVER", "PARTITION",
    "ROWS", "PRECEDING", "FOLLOWING", "CURRENT", "ROW", "UNION", "ALL", "INTERSECT", "EXCEPT",
    "EXPLAIN", "QUERY", "PLAN", "CREATE", "INDEX", "VIEW", "IF", "TABLE",
    "PRIMARY", "KEY", "UNIQUE", "CHECK", "DEFAULT", "BEGIN", "COMMIT", "ROLLBACK", "TRANSACTION"
)

private val SQL_FUNCTIONS = setOf(
    "COUNT", "SUM", "AVG", "MIN", "MAX", "ROUND", "COALESCE", "UPPER",
    "LOWER", "LENGTH", "SUBSTR", "STRFTIME", "ROW_NUMBER", "RANK", "DENSE_RANK", "LAG", "LEAD"
)

private val TOKEN_REGEX = Regex("('[^']*'|\\b[A-Za-z_][A-Za-z0-9_]*\\b|\\b\\d+(?:\\.\\d+)?\\b)")

fun highlightSql(sql: String): AnnotatedString {
    return buildAnnotatedString {
        append(sql)
        TOKEN_REGEX.findAll(sql).forEach { match ->
            val token = match.value
            val start = match.range.first
            val end = match.range.last + 1
            val style = when {
                token.startsWith("'") -> SpanStyle(color = SqlPalette.SyntaxString)
                token[0].isDigit() -> SpanStyle(color = SqlPalette.SyntaxNumber)
                token.uppercase() in SQL_KEYWORDS -> SpanStyle(
                    color = SqlPalette.SyntaxKeyword,
                    fontWeight = FontWeight.Bold
                )
                token.uppercase() in SQL_FUNCTIONS -> SpanStyle(
                    color = SqlPalette.SyntaxFunction,
                    fontWeight = FontWeight.Medium
                )
                else -> null
            }
            if (style != null) {
                addStyle(style, start, end)
            }
        }
    }
}

class SqlSyntaxVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(highlightSql(text.text), OffsetMapping.Identity)
    }
}

@Composable
fun SqlSnippetCard(
    code: String,
    modifier: Modifier = Modifier,
    label: String = "SQL",
    onRunClick: (() -> Unit)? = null,
    runLabel: String = "Probar"
) {
    val clipboard = LocalClipboardManager.current
    val highlighted = remember(code) { highlightSql(code) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = SqlPalette.EditorBg,
        border = BorderStroke(1.dp, SqlPalette.EditorBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SqlPalette.EditorSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SqlPalette.SyntaxKeyword)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SqlPalette.EditorText.copy(alpha = 0.85f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { clipboard.setText(AnnotatedString(code)) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copiar código SQL",
                            tint = SqlPalette.EditorText.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (onRunClick != null) {
                        TextButton(
                            onClick = onRunClick,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = SqlPalette.SyntaxString
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(runLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Text(
                text = highlighted,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = SqlPalette.EditorText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
            )
        }
    }
}

private val QUICK_SQL_TOKENS = listOf(
    "SELECT", "FROM", "WHERE", "AND", "OR", "ORDER BY", "DESC",
    "LIMIT", "GROUP BY", "HAVING", "INNER JOIN", "LEFT JOIN",
    "ON", "AS", "CASE WHEN", "WITH", "OVER ()", "UNION", "EXCEPT", "*"
)

@Composable
fun SqlCodeEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    minHeightDp: Int = 136,
    onClearClick: (() -> Unit)? = null,
    editorTestTag: String = "sql_editor_input"
) {
    val visualTransformation = remember { SqlSyntaxVisualTransformation() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = SqlPalette.EditorBg,
        border = BorderStroke(1.5.dp, SqlPalette.EditorBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SqlPalette.EditorSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(SqlPalette.SyntaxNumber)
                    )
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(SqlPalette.SyntaxString)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Editor SQLite en vivo",
                        style = MaterialTheme.typography.labelSmall,
                        color = SqlPalette.EditorText.copy(alpha = 0.85f)
                    )
                }
                if (onClearClick != null) {
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Limpiar editor",
                            tint = SqlPalette.EditorText.copy(alpha = 0.75f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = "Escribe tu consulta aquí, ej: SELECT * FROM productos;",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            color = SqlPalette.SyntaxComment
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(minHeightDp.dp)
                        .testTag(editorTestTag),
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = SqlPalette.EditorText
                    ),
                    cursorBrush = SolidColor(SqlPalette.SyntaxKeyword),
                    visualTransformation = visualTransformation
                )
            }

            HorizontalDivider(color = SqlPalette.EditorBorder)

            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(QUICK_SQL_TOKENS) { token ->
                    Surface(
                        onClick = {
                            val spacer = if (value.isNotEmpty() && !value.endsWith(" ") && !value.endsWith("\n")) " " else ""
                            onValueChange("$value$spacer$token ")
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = SqlPalette.EditorSurface,
                        border = BorderStroke(1.dp, SqlPalette.EditorBorder)
                    ) {
                        Text(
                            text = token,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SqlPalette.SyntaxKeyword
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QueryResultCard(
    result: QueryExecutionResult,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedCsv by remember(result) { mutableStateOf(false) }

    when (result) {
        is QueryExecutionResult.TableResult -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${result.rows.size} fila(s) · ${result.columns.size} col. · ${result.executionTimeMs} ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = {
                                val header = result.columns.joinToString(",")
                                val body = result.rows.joinToString("\n") { row ->
                                    row.joinToString(",") { cell -> cell ?: "NULL" }
                                }
                                clipboard.setText(AnnotatedString("$header\n$body"))
                                copiedCsv = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (copiedCsv) "CSV copiado ✓" else "Copiar CSV",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (result.rows.isEmpty()) {
                        Text(
                            text = "La consulta se ejecutó correctamente, pero devolvió 0 filas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        val hScroll = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(hScroll)
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                                    .padding(vertical = 10.dp, horizontal = 8.dp)
                            ) {
                                result.columns.forEach { col ->
                                    Text(
                                        text = col,
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .widthIn(min = 110.dp, max = 210.dp)
                                            .padding(horizontal = 8.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                            result.rows.forEachIndexed { idx, row ->
                                val bgColor = if (idx % 2 == 0) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                }
                                Row(
                                    modifier = Modifier
                                        .background(bgColor)
                                        .padding(vertical = 9.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    row.forEach { cell ->
                                        if (cell == null) {
                                            Box(
                                                modifier = Modifier
                                                    .widthIn(min = 110.dp, max = 210.dp)
                                                    .padding(horizontal = 8.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Text(
                                                        text = "NULL",
                                                        style = TextStyle(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 11.sp,
                                                            fontStyle = FontStyle.Italic,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = cell,
                                                style = TextStyle(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 12.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .widthIn(min = 110.dp, max = 210.dp)
                                                    .padding(horizontal = 8.dp)
                                            )
                                        }
                                    }
                                }
                                if (idx < result.rows.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                }
                            }
                        }
                    }
                }
            }
        }

        is QueryExecutionResult.MutationResult -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = result.message,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Filas afectadas: ${result.rowsAffected} · ${result.executionTimeMs} ms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        is QueryExecutionResult.ErrorResult -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = result.friendlyTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = result.friendlyExplanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SchemaTableCard(
    schema: TableSchemaInfo,
    onSelectTableClick: ((String) -> Unit)? = null,
    onColumnClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = schema.tableName,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${schema.rowCount} filas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (schema.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = schema.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onSelectTableClick != null) {
                    TextButton(onClick = { onSelectTableClick(schema.tableName) }) {
                        Text("SELECT *")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                schema.columns.forEach { col ->
                    Surface(
                        onClick = { onColumnClick?.invoke(col.name) },
                        enabled = onColumnClick != null,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (col.isPrimaryKey) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = "Clave primaria",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (col.foreignKeyHint != null) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = "Clave foránea",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = col.name,
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (col.foreignKeyHint != null) {
                                    Text(
                                        text = "→ ${col.foreignKeyHint}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    text = col.type,
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
