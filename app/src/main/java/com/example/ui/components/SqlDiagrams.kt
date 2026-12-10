package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.JoinInner
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sql.SqlDiagramType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SqlPalette

@Composable
fun LessonVisualDiagram(
    diagramType: SqlDiagramType,
    modifier: Modifier = Modifier
) {
    when (diagramType) {
        SqlDiagramType.TABLE_ANATOMY -> TableAnatomyDiagram(modifier)
        SqlDiagramType.EXECUTION_ORDER -> ExecutionOrderDiagram(modifier)
        SqlDiagramType.JOIN_VENN_INTERACTIVE -> JoinVennDiagram(modifier)
        SqlDiagramType.WINDOW_VS_GROUP_BY -> WindowVsGroupByDiagram(modifier)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TableAnatomyDiagram(modifier: Modifier = Modifier) {
    val parts = listOf(
        "PK (Clave Primaria)" to "Identifica de forma única cada fila (ej. id = 1, 2, 3). Nunca se repite ni es NULL.",
        "Columnas" to "Definen los atributos y su tipo (nombre TEXT, precio REAL, stock INTEGER).",
        "Filas (Registros)" to "Cada línea horizontal es un producto concreto guardado en la tabla.",
        "FK (Clave Foránea)" to "Conecta esta fila con otra tabla (categoria_id = 1 apunta a 'Electrónica')."
    )
    var selectedIdx by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TableChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Diagrama interactivo: Anatomía de una tabla",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Toca una parte para resaltarla en la tabla productos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                parts.forEachIndexed { idx, (label, _) ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(label) }
                    )
                }
            }

            val headers = listOf("id (PK)", "nombre", "categoria_id (FK)", "precio")
            val sampleRows = listOf(
                listOf("1", "Teclado Mecánico", "1", "120.0"),
                listOf("2", "Mouse Ergonómico", "1", "45.0"),
                listOf("4", "Auriculares Studio", "2", "160.0")
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (selectedIdx == 1) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )
                        .padding(vertical = 8.dp, horizontal = 8.dp)
                ) {
                    headers.forEachIndexed { colIdx, col ->
                        val isPkHighlight = selectedIdx == 0 && colIdx == 0
                        val isFkHighlight = selectedIdx == 3 && colIdx == 2
                        val bg = when {
                            isPkHighlight -> MaterialTheme.colorScheme.tertiaryContainer
                            isFkHighlight -> MaterialTheme.colorScheme.secondaryContainer
                            else -> Color.Transparent
                        }
                        Text(
                            text = col,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(if (colIdx == 1) 1.4f else 1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(bg)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                sampleRows.forEachIndexed { rowIdx, row ->
                    val isRowHighlight = selectedIdx == 2 && rowIdx == 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isRowHighlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .padding(vertical = 7.dp, horizontal = 8.dp)
                    ) {
                        row.forEachIndexed { colIdx, cell ->
                            val isPkCell = selectedIdx == 0 && colIdx == 0
                            val isFkCell = selectedIdx == 3 && colIdx == 2
                            val cellBg = when {
                                isPkCell -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                isFkCell -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                else -> Color.Transparent
                            }
                            Text(
                                text = cell,
                                style = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(if (colIdx == 1) 1.4f else 1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(cellBg)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (rowIdx < sampleRows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Text(
                    text = parts[selectedIdx].second,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExecutionOrderDiagram(modifier: Modifier = Modifier) {
    val stages = listOf(
        Triple("1. FROM / JOIN", "Escrito en línea 2", "Primero el motor localiza las tablas y las une en memoria antes de filtrar."),
        Triple("2. WHERE", "Escrito en línea 3", "Descarta filas individuales que no cumplen la condición. Aún no existen los alias de SELECT ni GROUP BY."),
        Triple("3. GROUP BY", "Escrito en línea 4", "Agrupa las filas sobrevivientes en cubos según columnas en común (ej. por categoria_id)."),
        Triple("4. HAVING", "Escrito en línea 5", "Filtra grupos ya agregados (ej. HAVING COUNT(*) > 2)."),
        Triple("5. SELECT", "Escrito en línea 1", "Calcula expresiones, funciones de ventana y asigna los alias AS."),
        Triple("6. ORDER BY / LIMIT", "Escrito al final", "Ordena el resultado final (ya conoce los alias AS) y recorta la cantidad de filas.")
    )
    var activeStage by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text(
                        text = "Orden real de ejecución en SQL",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Aunque escribas SELECT primero, SQLite evalúa las cláusulas en este orden:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stages.forEachIndexed { idx, (label, _, _) ->
                    FilterChip(
                        selected = activeStage == idx,
                        onClick = { activeStage = idx },
                        label = { Text(label) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${stages[activeStage].first} · ${stages[activeStage].second}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = stages[activeStage].third,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

private enum class VennJoinMode(
    val label: String,
    val sqlHint: String,
    val summary: String,
    val highlightLeft: Boolean,
    val highlightIntersection: Boolean,
    val highlightRight: Boolean
) {
    INNER(
        label = "INNER JOIN",
        sqlHint = "FROM clientes c INNER JOIN pedidos p ON c.id = p.cliente_id",
        summary = "Solo devuelve las filas que coinciden en ambas tablas: los 6 clientes que sí tienen al menos un pedido (10 filas combinadas).",
        highlightLeft = false,
        highlightIntersection = true,
        highlightRight = false
    ),
    LEFT(
        label = "LEFT JOIN",
        sqlHint = "FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id",
        summary = "Conserva los 8 clientes (toda la izquierda). Lucía y Diego aparecen igualmente, pero con columnas de pedidos en NULL.",
        highlightLeft = true,
        highlightIntersection = true,
        highlightRight = false
    ),
    LEFT_ONLY(
        label = "LEFT + IS NULL",
        sqlHint = "FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id WHERE p.id IS NULL",
        summary = "Anti-Join: filtra únicamente la media luna izquierda. Encuentra exactamente a Lucía y Diego, quienes nunca han comprado.",
        highlightLeft = true,
        highlightIntersection = false,
        highlightRight = false
    ),
    CROSS(
        label = "CROSS JOIN",
        sqlHint = "FROM clientes c CROSS JOIN departamentos d",
        summary = "Producto cartesiano: combina cada fila izquierda con cada fila derecha (8 clientes × 4 departamentos = 32 pares).",
        highlightLeft = true,
        highlightIntersection = true,
        highlightRight = true
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JoinVennDiagram(modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) }
    val active = VennJoinMode.entries[mode]

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.JoinInner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Diagrama Venn interactivo de JOINs",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Toca cada tipo de unión para ver qué filas conserva",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VennJoinMode.entries.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = mode == idx,
                        onClick = { mode = idx },
                        label = { Text(item.label) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .width(260.dp)
                        .height(136.dp)
                ) {
                    val radius = size.height * 0.42f
                    val leftCenter = Offset(size.width * 0.36f, size.height * 0.5f)
                    val rightCenter = Offset(size.width * 0.64f, size.height * 0.5f)

                    val leftPath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                leftCenter.x - radius,
                                leftCenter.y - radius,
                                leftCenter.x + radius,
                                leftCenter.y + radius
                            )
                        )
                    }
                    val rightPath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                rightCenter.x - radius,
                                rightCenter.y - radius,
                                rightCenter.x + radius,
                                rightCenter.y + radius
                            )
                        )
                    }

                    if (active.highlightLeft) {
                        drawPath(leftPath, color = primary.copy(alpha = 0.28f))
                    }
                    if (active.highlightRight) {
                        drawPath(rightPath, color = tertiary.copy(alpha = 0.28f))
                    }
                    if (!active.highlightIntersection && active.highlightLeft) {
                        clipPath(rightPath) {
                            drawPath(leftPath, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    if (active.highlightIntersection) {
                        clipPath(leftPath) {
                            drawPath(rightPath, color = secondary.copy(alpha = 0.45f))
                        }
                    }

                    drawCircle(
                        color = primary,
                        radius = radius,
                        center = leftCenter,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = outline,
                        radius = radius,
                        center = rightCenter,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                Row(
                    modifier = Modifier
                        .width(252.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "clientes\n(Izquierda)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "pedidos\n(Derecha)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SqlPalette.EditorBg
            ) {
                Text(
                    text = highlightSql(active.sqlHint),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = SqlPalette.EditorText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                )
            }

            Text(
                text = active.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WindowVsGroupByDiagram(modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) } // 0 = GROUP BY, 1 = OVER (PARTITION BY)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SqlPalette.LevelExpert.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountTree,
                    contentDescription = null,
                    tint = SqlPalette.LevelExpert
                )
                Column {
                    Text(
                        text = "GROUP BY vs OVER (PARTITION BY)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Compara cómo colapsan o se preservan las filas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("GROUP BY (Colapsa)") }
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("OVER() (Conserva filas)") }
                )
            }

            if (mode == 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Resultado: 2 filas (1 por departamento)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• Depto 1 (Ingeniería) → media_salario: 5366.67\n• Depto 2 (Ventas) → media_salario: 4533.33",
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "Pierdes el detalle de cada persona individual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Resultado: ¡Conserva todos los empleados!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "• Laura (Depto 1) | 6200 | media_depto: 5366.67\n• Pedro (Depto 1) | 4800 | media_depto: 5366.67\n• Hugo  (Depto 2) | 5500 | media_depto: 4533.33",
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "Ideal para rankings, diferencias contra el promedio y acumulados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DatabaseErdDiagram(
    onTableTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Hub,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(
                    text = "Mapa Relacional (ERD)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Toca cualquier tabla para ejecutar SELECT * FROM ...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Dominio 1 · Tienda Online (E-Commerce)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                ErdRelationRow(
                    leftTable = "categorias",
                    leftKeys = "PK id",
                    relationLabel = "1 : N (categoria_id)",
                    rightTable = "productos",
                    rightKeys = "PK id, FK categoria_id",
                    onTableTap = onTableTap
                )

                ErdRelationRow(
                    leftTable = "clientes",
                    leftKeys = "PK id",
                    relationLabel = "1 : N (cliente_id)",
                    rightTable = "pedidos",
                    rightKeys = "PK id, FK cliente_id",
                    onTableTap = onTableTap
                )

                ErdRelationRow(
                    leftTable = "pedidos",
                    leftKeys = "PK id",
                    relationLabel = "1 : N (pedido_id)",
                    rightTable = "detalle_pedidos",
                    rightKeys = "FK pedido_id, FK producto_id",
                    onTableTap = onTableTap
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Dominio 2 · Recursos Humanos",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )

                ErdRelationRow(
                    leftTable = "departamentos",
                    leftKeys = "PK id",
                    relationLabel = "1 : N (departamento_id)",
                    rightTable = "empleados",
                    rightKeys = "PK id, FK departamento_id",
                    onTableTap = onTableTap
                )

                Surface(
                    onClick = { onTableTap("empleados") },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Auto-relación (Self-JOIN): empleados.jefe_id → empleados.id",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErdRelationRow(
    leftTable: String,
    leftKeys: String,
    relationLabel: String,
    rightTable: String,
    rightKeys: String,
    onTableTap: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ErdTablePill(
            tableName = leftTable,
            keys = leftKeys,
            onClick = { onTableTap(leftTable) },
            modifier = Modifier.weight(1f)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = relationLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = relationLabel.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ErdTablePill(
            tableName = rightTable,
            keys = rightKeys,
            onClick = { onTableTap(rightTable) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ErdTablePill(
    tableName: String,
    keys: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = tableName,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Text(
                text = keys,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
