package com.example.sql

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import kotlin.math.abs

class SqlSandboxEngine(context: Context) {

    private val helper = SandboxDbHelper(context.applicationContext)

    fun executePlaygroundQuery(rawSql: String): QueryExecutionResult {
        val cleaned = cleanSql(rawSql)
        val statements = splitStatements(cleaned)
        if (statements.isEmpty()) {
            return QueryExecutionResult.ErrorResult(
                friendlyTitle = "Consulta vacía",
                friendlyExplanation = "Escribe una consulta SQL como SELECT * FROM productos; antes de ejecutar.",
                rawError = "Empty query"
            )
        }
        return executeStatements(helper.writableDatabase, statements)
    }

    fun resetPlaygroundDatabase() {
        val db = helper.writableDatabase
        try {
            if (db.inTransaction()) {
                db.execSQL("ROLLBACK")
            }
        } catch (_: Exception) {
        }
        db.beginTransaction()
        try {
            dropAllTablesAndViews(db)
            createAndSeedAllTables(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getTableSchemas(): List<TableSchemaInfo> {
        val db = helper.readableDatabase
        val descriptions = mapOf(
            "categorias" to "Categorías del catálogo de tienda",
            "productos" to "Artículos en venta con precio y stock",
            "clientes" to "Personas registradas y su ciudad",
            "pedidos" to "Órdenes de compra realizadas por clientes",
            "detalle_pedidos" to "Líneas de productos dentro de cada pedido",
            "departamentos" to "Áreas internas de la empresa",
            "empleados" to "Personal, salario y jerarquía de jefatura"
        )
        val fkHints = mapOf(
            "productos.categoria_id" to "categorias.id",
            "pedidos.cliente_id" to "clientes.id",
            "detalle_pedidos.pedido_id" to "pedidos.id",
            "detalle_pedidos.producto_id" to "productos.id",
            "empleados.departamento_id" to "departamentos.id",
            "empleados.jefe_id" to "empleados.id"
        )
        val coreOrder = listOf(
            "productos",
            "categorias",
            "clientes",
            "pedidos",
            "detalle_pedidos",
            "empleados",
            "departamentos"
        )

        val discovered = mutableListOf<Pair<String, Boolean>>()
        db.rawQuery(
            "SELECT name, type FROM sqlite_master WHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%'",
            null
        ).use { cursor ->
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            val typeIdx = cursor.getColumnIndexOrThrow("type")
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIdx)
                val isView = cursor.getString(typeIdx).equals("view", ignoreCase = true)
                discovered.add(name to isView)
            }
        }

        val sorted = discovered.sortedWith(
            compareBy<Pair<String, Boolean>> { (name, _) ->
                val idx = coreOrder.indexOf(name)
                if (idx >= 0) idx else coreOrder.size
            }.thenBy { it.first }
        )

        return sorted.mapNotNull { (tableName, isView) ->
            try {
                val columns = mutableListOf<TableColumnInfo>()
                val escapedName = tableName.replace("\"", "\"\"")
                db.rawQuery("PRAGMA table_info(\"$escapedName\")", null).use { cursor ->
                    val nameIdx = cursor.getColumnIndexOrThrow("name")
                    val typeIdx = cursor.getColumnIndexOrThrow("type")
                    val pkIdx = cursor.getColumnIndexOrThrow("pk")
                    while (cursor.moveToNext()) {
                        val colName = cursor.getString(nameIdx)
                        val colType = cursor.getString(typeIdx).ifBlank { "ANY" }
                        val isPk = cursor.getInt(pkIdx) > 0
                        columns.add(
                            TableColumnInfo(
                                name = colName,
                                type = colType,
                                isPrimaryKey = isPk,
                                foreignKeyHint = fkHints["$tableName.$colName"]
                            )
                        )
                    }
                }
                var count = 0
                db.rawQuery("SELECT COUNT(*) FROM \"$escapedName\"", null).use { c ->
                    if (c.moveToFirst()) count = c.getInt(0)
                }
                val desc = descriptions[tableName] ?: if (isView) {
                    "Vista virtual creada con CREATE VIEW"
                } else {
                    "Tabla personalizada creada en consola"
                }
                TableSchemaInfo(
                    tableName = tableName,
                    description = desc,
                    columns = columns,
                    rowCount = count,
                    isView = isView
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    fun evaluateExercise(userSql: String, exercise: SqlExercise): ExerciseEvaluationResult {
        val cleanedUser = cleanSql(userSql)
        val userStatements = splitStatements(cleanedUser)
        if (userStatements.isEmpty()) {
            return ExerciseEvaluationResult(
                passed = false,
                feedback = "Escribe tu consulta SQL para comprobar el ejercicio.",
                executionResult = QueryExecutionResult.ErrorResult(
                    friendlyTitle = "Sin código SQL",
                    friendlyExplanation = "El editor está vacío. Usa las pistas o la guía de tablas si necesitas inspiración.",
                    rawError = "Empty query"
                )
            )
        }

        val userDb = SQLiteDatabase.create(null)
        val expectedDb = SQLiteDatabase.create(null)

        try {
            createAndSeedAllTables(userDb)
            createAndSeedAllTables(expectedDb)

            if (exercise.isMutationExercise) {
                val userExec = executeStatements(userDb, userStatements)
                if (userExec is QueryExecutionResult.ErrorResult) {
                    return ExerciseEvaluationResult(
                        passed = false,
                        feedback = "Hay un error en tu sentencia SQL. Revisa el mensaje de ayuda abajo.",
                        executionResult = userExec
                    )
                }
                if (userExec is QueryExecutionResult.TableResult) {
                    return ExerciseEvaluationResult(
                        passed = false,
                        feedback = "Este reto requiere crear o modificar datos (CREATE, INSERT, UPDATE o DELETE), no solo consultar con SELECT.",
                        executionResult = userExec
                    )
                }

                val expectedStatements = splitStatements(cleanSql(exercise.solutionQuery))
                executeStatements(expectedDb, expectedStatements)

                val verifySql = exercise.verificationQuery ?: "SELECT 1"
                val userVerify = executeStatements(userDb, splitStatements(verifySql))
                val expectedVerify = executeStatements(expectedDb, splitStatements(verifySql))

                if (userVerify is QueryExecutionResult.TableResult &&
                    expectedVerify is QueryExecutionResult.TableResult
                ) {
                    val comparison = compareTableResults(userVerify, expectedVerify, orderMatters = true)
                    return ExerciseEvaluationResult(
                        passed = comparison.first,
                        feedback = if (comparison.first) {
                            "¡Excelente! La estructura o modificación se aplicó correctamente en la base de datos."
                        } else {
                            "La sentencia se ejecutó, pero el estado final en la base de datos no coincide con el reto. Revisa las columnas, restricciones o el WHERE."
                        },
                        executionResult = userVerify
                    )
                }
                if (userVerify is QueryExecutionResult.ErrorResult) {
                    return ExerciseEvaluationResult(
                        passed = false,
                        feedback = "La estructura esperada todavía no existe o tiene otro nombre. Revisa el nombre exacto de la tabla, vista o columnas.",
                        executionResult = userVerify
                    )
                }
                return ExerciseEvaluationResult(false, "No se pudo verificar el resultado.", userExec)
            } else {
                val userResult = executeStatements(userDb, userStatements)
                if (userResult is QueryExecutionResult.ErrorResult) {
                    return ExerciseEvaluationResult(
                        passed = false,
                        feedback = "Tu consulta tuvo un error al ejecutarse. Lee la explicación para corregirlo.",
                        executionResult = userResult
                    )
                }
                if (userResult !is QueryExecutionResult.TableResult) {
                    return ExerciseEvaluationResult(
                        passed = false,
                        feedback = "Este ejercicio espera una consulta SELECT o WITH que devuelva una tabla de resultados.",
                        executionResult = userResult
                    )
                }

                val expectedStatements = splitStatements(cleanSql(exercise.solutionQuery))
                val expectedResult = executeStatements(expectedDb, expectedStatements)
                if (expectedResult !is QueryExecutionResult.TableResult) {
                    return ExerciseEvaluationResult(false, "Error interno de verificación.", userResult)
                }

                val (matched, reason) = compareTableResults(
                    actual = userResult,
                    expected = expectedResult,
                    orderMatters = exercise.orderMatters
                )
                return ExerciseEvaluationResult(
                    passed = matched,
                    feedback = reason,
                    executionResult = userResult
                )
            }
        } finally {
            userDb.close()
            expectedDb.close()
        }
    }

    private fun compareTableResults(
        actual: QueryExecutionResult.TableResult,
        expected: QueryExecutionResult.TableResult,
        orderMatters: Boolean
    ): Pair<Boolean, String> {
        val actualCols = actual.columns.map { it.trim().lowercase() }
        val expectedCols = expected.columns.map { it.trim().lowercase() }

        if (actualCols != expectedCols) {
            val expectedJoined = expected.columns.joinToString(", ")
            val actualJoined = actual.columns.joinToString(", ")
            return false to "Columnas distintas: tu consulta devolvió ($actualJoined), pero se esperaban ($expectedJoined). Revisa qué columnas seleccionas o sus alias AS."
        }

        if (actual.rows.size != expected.rows.size) {
            return false to "Tu consulta devolvió ${actual.rows.size} fila(s), pero el ejercicio espera ${expected.rows.size} fila(s). Revisa tus filtros WHERE, JOIN o GROUP BY."
        }

        val normalizedActual = actual.rows.map { row -> row.map(::normalizeCell) }
        val normalizedExpected = expected.rows.map { row -> row.map(::normalizeCell) }

        val isMatch = if (orderMatters) {
            normalizedActual == normalizedExpected
        } else {
            normalizedActual.sortedBy { it.joinToString("|") } ==
                normalizedExpected.sortedBy { it.joinToString("|") }
        }

        return if (isMatch) {
            true to "¡Perfecto! Tu consulta devolvió exactamente las ${actual.rows.size} fila(s) esperadas."
        } else if (orderMatters && normalizedActual.sortedBy { it.joinToString("|") } == normalizedExpected.sortedBy { it.joinToString("|") }) {
            false to "Tienes los datos correctos, pero el orden no coincide. Revisa tu cláusula ORDER BY (ASC o DESC)."
        } else {
            false to "La cantidad de filas y columnas coincide, pero los valores no son los esperados. Revisa las condiciones o cálculos."
        }
    }

    private fun normalizeCell(value: String?): String {
        if (value == null) return "<NULL>"
        val trimmed = value.trim()
        val num = trimmed.toDoubleOrNull()
        return if (num != null) {
            if (abs(num - num.toLong()) < 1e-6) num.toLong().toString()
            else String.format("%.2f", num)
        } else {
            trimmed
        }
    }

    private fun executeStatements(
        db: SQLiteDatabase,
        statements: List<String>
    ): QueryExecutionResult {
        val totalStart = System.currentTimeMillis()
        var lastResult: QueryExecutionResult? = null
        var totalAffected = 0

        for (stmt in statements) {
            val single = executeOnDatabase(db, stmt)
            when (single) {
                is QueryExecutionResult.ErrorResult -> return single
                is QueryExecutionResult.MutationResult -> {
                    totalAffected += single.rowsAffected
                    lastResult = single
                }
                is QueryExecutionResult.TableResult -> {
                    lastResult = single
                }
            }
        }

        val totalElapsed = (System.currentTimeMillis() - totalStart).coerceAtLeast(1L)
        return when (val final = lastResult) {
            is QueryExecutionResult.TableResult -> final.copy(executionTimeMs = totalElapsed)
            is QueryExecutionResult.MutationResult -> {
                val msg = if (statements.size > 1) {
                    "${statements.size} sentencias ejecutadas correctamente."
                } else {
                    final.message
                }
                QueryExecutionResult.MutationResult(
                    message = msg,
                    rowsAffected = totalAffected,
                    executionTimeMs = totalElapsed
                )
            }
            else -> QueryExecutionResult.ErrorResult(
                friendlyTitle = "Sin resultados",
                friendlyExplanation = "No se ejecutó ninguna sentencia SQL.",
                rawError = "No statements executed"
            )
        }
    }

    private fun executeOnDatabase(db: SQLiteDatabase, sql: String): QueryExecutionResult {
        val start = System.currentTimeMillis()
        val upper = sql.trimStart().uppercase()
        val isQuery = upper.startsWith("SELECT") ||
            upper.startsWith("WITH") ||
            upper.startsWith("EXPLAIN") ||
            upper.startsWith("PRAGMA") ||
            upper.startsWith("VALUES")

        val isDdlOrTx = upper.startsWith("CREATE") ||
            upper.startsWith("DROP") ||
            upper.startsWith("ALTER") ||
            upper.startsWith("BEGIN") ||
            upper.startsWith("COMMIT") ||
            upper.startsWith("ROLLBACK") ||
            upper.startsWith("SAVEPOINT") ||
            upper.startsWith("RELEASE") ||
            upper.startsWith("VACUUM") ||
            upper.startsWith("ANALYZE")

        return try {
            when {
                isQuery -> {
                    db.rawQuery(sql, null).use { cursor ->
                        val columns = cursor.columnNames.toList()
                        val rows = mutableListOf<List<String?>>()
                        var rowLimit = 0
                        while (cursor.moveToNext() && rowLimit < 200) {
                            val row = (0 until cursor.columnCount).map { colIdx ->
                                readCursorValue(cursor, colIdx)
                            }
                            rows.add(row)
                            rowLimit++
                        }
                        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                        QueryExecutionResult.TableResult(columns, rows, elapsed)
                    }
                }
                isDdlOrTx -> {
                    db.execSQL(sql)
                    val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                    val message = when {
                        upper.startsWith("CREATE VIEW") -> "Vista creada correctamente."
                        upper.startsWith("CREATE INDEX") -> "Índice creado correctamente."
                        upper.startsWith("CREATE TABLE") -> "Tabla creada correctamente."
                        upper.startsWith("DROP") -> "Objeto eliminado correctamente."
                        upper.startsWith("BEGIN") -> "Transacción iniciada."
                        upper.startsWith("COMMIT") -> "Transacción confirmada (COMMIT)."
                        upper.startsWith("ROLLBACK") -> "Cambios revertidos (ROLLBACK)."
                        else -> "Sentencia DDL/Transacción ejecutada."
                    }
                    QueryExecutionResult.MutationResult(
                        message = message,
                        rowsAffected = 0,
                        executionTimeMs = elapsed
                    )
                }
                else -> {
                    db.compileStatement(sql).use { stmt ->
                        val affected = if (upper.startsWith("INSERT") || upper.startsWith("REPLACE")) {
                            val rowId = stmt.executeInsert()
                            if (rowId != -1L) 1 else 0
                        } else if (upper.startsWith("UPDATE") || upper.startsWith("DELETE")) {
                            stmt.executeUpdateDelete()
                        } else {
                            stmt.execute()
                            0
                        }
                        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                        val verb = when {
                            upper.startsWith("INSERT") -> "Registro(s) insertado(s)"
                            upper.startsWith("UPDATE") -> "Fila(s) actualizada(s)"
                            upper.startsWith("DELETE") -> "Fila(s) eliminada(s)"
                            else -> "Sentencia ejecutada"
                        }
                        QueryExecutionResult.MutationResult(
                            message = "$verb correctamente.",
                            rowsAffected = affected,
                            executionTimeMs = elapsed
                        )
                    }
                }
            }
        } catch (e: SQLiteException) {
            translateSqliteError(e.message ?: "Error SQL")
        } catch (e: Exception) {
            QueryExecutionResult.ErrorResult(
                friendlyTitle = "No se pudo ejecutar",
                friendlyExplanation = "Revisa la estructura de tu consulta SQL.",
                rawError = e.message ?: "Error desconocido"
            )
        }
    }

    private fun readCursorValue(cursor: Cursor, colIdx: Int): String? {
        return when (cursor.getType(colIdx)) {
            Cursor.FIELD_TYPE_NULL -> null
            Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(colIdx).toString()
            Cursor.FIELD_TYPE_FLOAT -> {
                val d = cursor.getDouble(colIdx)
                if (abs(d - d.toLong()) < 1e-6) d.toLong().toString()
                else String.format("%.2f", d)
            }
            Cursor.FIELD_TYPE_STRING -> cursor.getString(colIdx)
            Cursor.FIELD_TYPE_BLOB -> "<BINARIO>"
            else -> cursor.getString(colIdx)
        }
    }

    private fun translateSqliteError(raw: String): QueryExecutionResult.ErrorResult {
        val lower = raw.lowercase()
        val (title, explanation) = when {
            lower.contains("no such table:") -> {
                val name = raw.substringAfter("no such table:").substringBefore(" (").trim()
                "Tabla no encontrada: $name" to
                    "La tabla '$name' no existe. Abre el esquema para confirmar el nombre exacto (por ejemplo: productos, clientes, pedidos, empleados)."
            }
            lower.contains("no such column:") -> {
                val name = raw.substringAfter("no such column:").substringBefore(" (").trim()
                "Columna desconocida: $name" to
                    "No existe la columna '$name' en esa tabla. Verifica la ortografía o recuerda usar comillas simples ('texto') para valores de texto."
            }
            lower.contains("ambiguous column name:") -> {
                val name = raw.substringAfter("ambiguous column name:").substringBefore(" (").trim()
                "Columna ambigua: $name" to
                    "Varias tablas en tu JOIN tienen una columna llamada '$name'. Indica a qué tabla pertenece usando un alias (ej. p.$name o c.$name)."
            }
            lower.contains("already exists") -> {
                "El objeto ya existe" to
                    "Ya existe una tabla, vista o índice con ese nombre. Usa CREATE ... IF NOT EXISTS o reinicia la base de datos."
            }
            lower.contains("misuse of aggregate") -> {
                "Uso incorrecto de agregación" to
                    "Las funciones como COUNT(), SUM() o AVG() no pueden ir en WHERE. Si quieres filtrar grupos ya calculados, usa HAVING después de GROUP BY."
            }
            lower.contains("near \"over\": syntax error") -> {
                "Versión de SQLite sin funciones de ventana" to
                    "Este dispositivo usa una versión antigua de SQLite que no soporta cláusulas OVER()."
            }
            lower.contains("syntax error") -> {
                "Error de sintaxis SQL" to
                    "Revisa el orden de tus cláusulas (SELECT ... FROM ... WHERE ... GROUP BY ... ORDER BY), comas faltantes o paréntesis sin cerrar."
            }
            lower.contains("check constraint failed") -> {
                "Restricción CHECK incumplida" to
                    "Uno de los valores viola una regla CHECK definida en la tabla."
            }
            lower.contains("constraint failed") || lower.contains("unique") -> {
                "Restricción de integridad" to
                    "Intentaste insertar un ID/valor único duplicado o violar una restricción NOT NULL / CHECK."
            }
            lower.contains("no transaction is active") -> {
                "Sin transacción activa" to
                    "Ejecutaste COMMIT o ROLLBACK sin haber iniciado antes una transacción con BEGIN."
            }
            else -> {
                "Error al ejecutar SQL" to
                    "Revisa los nombres de tablas, columnas y palabras clave de tu consulta."
            }
        }
        return QueryExecutionResult.ErrorResult(title, explanation, raw)
    }

    private fun cleanSql(sql: String): String {
        return sql.lines()
            .filterNot { it.trimStart().startsWith("--") }
            .joinToString("\n")
            .trim()
    }

    private fun splitStatements(sql: String): List<String> {
        val result = mutableListOf<String>()
        var inSingleQuote = false
        val sb = StringBuilder()
        for (ch in sql) {
            if (ch == '\'') inSingleQuote = !inSingleQuote
            if (ch == ';' && !inSingleQuote) {
                val trimmed = sb.toString().trim()
                if (trimmed.isNotEmpty()) result.add(trimmed)
                sb.clear()
            } else {
                sb.append(ch)
            }
        }
        val tail = sb.toString().trim()
        if (tail.isNotEmpty()) result.add(tail)
        return result
    }

    private class SandboxDbHelper(context: Context) :
        SQLiteOpenHelper(context, "sql_maestro_sandbox.db", null, 2) {
        override fun onCreate(db: SQLiteDatabase) {
            createAndSeedAllTables(db)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            dropAllTablesAndViews(db)
            onCreate(db)
        }
    }

    companion object {
        private fun dropAllTablesAndViews(db: SQLiteDatabase) {
            val views = mutableListOf<String>()
            val tables = mutableListOf<String>()
            db.rawQuery(
                "SELECT name, type FROM sqlite_master WHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%'",
                null
            ).use { cursor ->
                val nameIdx = cursor.getColumnIndexOrThrow("name")
                val typeIdx = cursor.getColumnIndexOrThrow("type")
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIdx)
                    val type = cursor.getString(typeIdx)
                    if (type.equals("view", ignoreCase = true)) views.add(name)
                    else tables.add(name)
                }
            }
            views.forEach { v -> db.execSQL("DROP VIEW IF EXISTS \"${v.replace("\"", "\"\"")}\"") }
            tables.forEach { t -> db.execSQL("DROP TABLE IF EXISTS \"${t.replace("\"", "\"\"")}\"") }
        }

        private fun createAndSeedAllTables(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE categorias (
                    id INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    descripcion TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE productos (
                    id INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    categoria_id INTEGER NOT NULL,
                    precio REAL NOT NULL,
                    stock INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE clientes (
                    id INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    email TEXT,
                    ciudad TEXT NOT NULL,
                    fecha_registro TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE pedidos (
                    id INTEGER PRIMARY KEY,
                    cliente_id INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    estado TEXT NOT NULL,
                    total REAL NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE detalle_pedidos (
                    id INTEGER PRIMARY KEY,
                    pedido_id INTEGER NOT NULL,
                    producto_id INTEGER NOT NULL,
                    cantidad INTEGER NOT NULL,
                    precio_unitario REAL NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE departamentos (
                    id INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    presupuesto REAL NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE empleados (
                    id INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    departamento_id INTEGER NOT NULL,
                    jefe_id INTEGER,
                    salario REAL NOT NULL,
                    fecha_ingreso TEXT NOT NULL
                )
                """.trimIndent()
            )

            // Seed categorias
            db.execSQL(
                """
                INSERT INTO categorias (id, nombre, descripcion) VALUES
                (1, 'Electrónica', 'Computadoras, monitores y periféricos'),
                (2, 'Audio', 'Auriculares, micrófonos y altavoces'),
                (3, 'Oficina', 'Sillas, escritorios y organización'),
                (4, 'Accesorios', 'Cables, adaptadores y fundas'),
                (5, 'Hogar Inteligente', 'Iluminación y sensores conectados')
                """.trimIndent()
            )

            // Seed productos (12 items)
            db.execSQL(
                """
                INSERT INTO productos (id, nombre, categoria_id, precio, stock) VALUES
                (1, 'Teclado Mecánico Pro', 1, 120.0, 18),
                (2, 'Mouse Ergonómico', 1, 45.0, 32),
                (3, 'Monitor 27 Pulgadas 4K', 1, 380.0, 7),
                (4, 'Auriculares Studio', 2, 160.0, 14),
                (5, 'Micrófono USB Podcast', 2, 85.0, 4),
                (6, 'Silla Ergonómica Mesh', 3, 290.0, 6),
                (7, 'Lámpara LED Escritorio', 3, 35.0, 22),
                (8, 'Hub USB-C 7 en 1', 4, 49.0, 0),
                (9, 'Cable HDMI 2.1 2m', 4, 19.0, 50),
                (10, 'Funda Laptop 15"', 4, 28.0, 15),
                (11, 'Bombilla WiFi RGB', 5, 24.0, 40),
                (12, 'Altavoz Bluetooth Mini', 2, 55.0, 9)
                """.trimIndent()
            )

            // Seed clientes (8 items; Lucía & Diego have no orders, Sofía has NULL email)
            db.execSQL(
                """
                INSERT INTO clientes (id, nombre, email, ciudad, fecha_registro) VALUES
                (1, 'Ana García', 'ana@correo.com', 'Madrid', '2025-01-12'),
                (2, 'Carlos Ruiz', 'carlos@correo.com', 'Barcelona', '2025-02-04'),
                (3, 'Elena Torres', 'elena@correo.com', 'Madrid', '2025-03-19'),
                (4, 'Mateo López', 'mateo@correo.com', 'Valencia', '2025-04-22'),
                (5, 'Sofía Navarro', NULL, 'Barcelona', '2025-05-08'),
                (6, 'Javier Morales', 'javier@correo.com', 'Sevilla', '2025-06-15'),
                (7, 'Lucía Herrera', 'lucia@correo.com', 'Madrid', '2025-07-01'),
                (8, 'Diego Castro', 'diego@correo.com', 'Bilbao', '2025-08-10')
                """.trimIndent()
            )

            // Seed pedidos (10 orders)
            db.execSQL(
                """
                INSERT INTO pedidos (id, cliente_id, fecha, estado, total) VALUES
                (101, 1, '2026-01-10', 'Completado', 165.0),
                (102, 2, '2026-01-15', 'Completado', 380.0),
                (103, 1, '2026-02-02', 'Completado', 450.0),
                (104, 3, '2026-02-14', 'Completado', 120.0),
                (105, 4, '2026-03-01', 'Enviado', 290.0),
                (106, 2, '2026-03-18', 'Completado', 209.0),
                (107, 5, '2026-04-05', 'Pendiente', 85.0),
                (108, 6, '2026-04-20', 'Completado', 540.0),
                (109, 1, '2026-05-03', 'Completado', 83.0),
                (110, 3, '2026-05-19', 'Enviado', 160.0)
                """.trimIndent()
            )

            // Seed detalle_pedidos
            db.execSQL(
                """
                INSERT INTO detalle_pedidos (id, pedido_id, producto_id, cantidad, precio_unitario) VALUES
                (1, 101, 1, 1, 120.0),
                (2, 101, 2, 1, 45.0),
                (3, 102, 3, 1, 380.0),
                (4, 103, 6, 1, 290.0),
                (5, 103, 4, 1, 160.0),
                (6, 104, 1, 1, 120.0),
                (7, 105, 6, 1, 290.0),
                (8, 106, 4, 1, 160.0),
                (9, 106, 8, 1, 49.0),
                (10, 107, 5, 1, 85.0),
                (11, 108, 3, 1, 380.0),
                (12, 108, 4, 1, 160.0),
                (13, 109, 7, 1, 35.0),
                (14, 109, 11, 2, 24.0),
                (15, 110, 4, 1, 160.0)
                """.trimIndent()
            )

            // Seed departamentos
            db.execSQL(
                """
                INSERT INTO departamentos (id, nombre, presupuesto) VALUES
                (1, 'Ingeniería', 180000.0),
                (2, 'Ventas', 110000.0),
                (3, 'Marketing', 85000.0),
                (4, 'Soporte', 65000.0)
                """.trimIndent()
            )

            // Seed empleados
            db.execSQL(
                """
                INSERT INTO empleados (id, nombre, departamento_id, jefe_id, salario, fecha_ingreso) VALUES
                (1, 'Laura Méndez', 1, NULL, 6200.0, '2022-03-01'),
                (2, 'Pedro Salinas', 1, 1, 4800.0, '2023-01-15'),
                (3, 'Clara Vega', 1, 1, 5100.0, '2022-09-10'),
                (4, 'Hugo Paredes', 2, NULL, 5500.0, '2021-11-20'),
                (5, 'Nuria Blanco', 2, 4, 3900.0, '2023-06-01'),
                (6, 'Tomás Gil', 2, 4, 4200.0, '2024-02-12'),
                (7, 'Valeria Cruz', 3, NULL, 4700.0, '2022-05-18'),
                (8, 'Andrés León', 3, 7, 3600.0, '2024-04-03'),
                (9, 'Irene Soto', 4, NULL, 3400.0, '2023-08-25')
                """.trimIndent()
            )
        }
    }
}
