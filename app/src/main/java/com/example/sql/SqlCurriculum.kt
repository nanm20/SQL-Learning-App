package com.example.sql

object SqlCurriculum {
    val allLessons: List<SqlLesson> =
        beginnerLessons + intermediateLessons + advancedLessons + expertLessons

    fun lessonById(id: String): SqlLesson? = allLessons.find { it.id == id }

    fun nextLessonAfter(id: String): SqlLesson? {
        val index = allLessons.indexOfFirst { it.id == id }
        return if (index in 0 until allLessons.lastIndex) allLessons[index + 1] else null
    }

    val referenceItems: List<SqlReferenceItem> = listOf(
        SqlReferenceItem(
            id = "ref_select",
            keyword = "SELECT / FROM",
            category = "Consultas",
            syntax = "SELECT col1, col2 AS alias FROM tabla;",
            description = "Elige qué columnas mostrar (o * para todas) y desde qué tabla leer.",
            exampleQuery = "SELECT nombre AS producto, precio FROM productos;"
        ),
        SqlReferenceItem(
            id = "ref_distinct",
            keyword = "SELECT DISTINCT",
            category = "Consultas",
            syntax = "SELECT DISTINCT columna FROM tabla;",
            description = "Elimina valores duplicados en el resultado final.",
            exampleQuery = "SELECT DISTINCT ciudad FROM clientes ORDER BY ciudad;"
        ),
        SqlReferenceItem(
            id = "ref_ddl",
            keyword = "CREATE TABLE / VIEW",
            category = "Estructura",
            syntax = "CREATE TABLE nombre (id INTEGER PRIMARY KEY, ...);",
            description = "Define nuevas tablas con restricciones (NOT NULL, UNIQUE, CHECK) o vistas reutilizables.",
            exampleQuery = "CREATE TABLE IF NOT EXISTS notas (id INTEGER PRIMARY KEY, texto TEXT NOT NULL);"
        ),
        SqlReferenceItem(
            id = "ref_where",
            keyword = "WHERE",
            category = "Filtros",
            syntax = "SELECT ... FROM tabla WHERE condicion;",
            description = "Filtra filas antes de agrupar u ordenar. Soporta =, <>, >, <, AND, OR, BETWEEN, IN y LIKE.",
            exampleQuery = "SELECT nombre, precio FROM productos WHERE precio BETWEEN 30 AND 150;"
        ),
        SqlReferenceItem(
            id = "ref_null",
            keyword = "IS NULL / COALESCE",
            category = "Filtros",
            syntax = "WHERE col IS NULL\nCOALESCE(col, 'valor_defecto')",
            description = "Comprueba valores vacíos o los reemplaza con un valor legible en la salida.",
            exampleQuery = "SELECT nombre, COALESCE(email, 'Sin correo') AS contacto FROM clientes;"
        ),
        SqlReferenceItem(
            id = "ref_order",
            keyword = "ORDER BY / LIMIT / OFFSET",
            category = "Orden",
            syntax = "ORDER BY col1 DESC, col2 ASC LIMIT 5 OFFSET 0;",
            description = "Ordena los resultados, recorta filas y permite paginar resultados con OFFSET.",
            exampleQuery = "SELECT nombre, precio FROM productos ORDER BY precio DESC LIMIT 5;"
        ),
        SqlReferenceItem(
            id = "ref_agg",
            keyword = "COUNT / SUM / AVG",
            category = "Agregación",
            syntax = "SELECT COUNT(*), SUM(col), AVG(col) FROM tabla;",
            description = "Resume varias filas en métricas estadísticas. COUNT(col) ignora nulos.",
            exampleQuery = "SELECT COUNT(*) AS pedidos, SUM(total) AS ventas, ROUND(AVG(total), 2) AS ticket_medio FROM pedidos;"
        ),
        SqlReferenceItem(
            id = "ref_groupby",
            keyword = "GROUP BY / HAVING",
            category = "Agregación",
            syntax = "GROUP BY col HAVING COUNT(*) >= 2;",
            description = "Agrupa filas por categoría y filtra los grupos ya agregados con HAVING.",
            exampleQuery = "SELECT ciudad, COUNT(*) AS total FROM clientes GROUP BY ciudad HAVING COUNT(*) >= 2;"
        ),
        SqlReferenceItem(
            id = "ref_case",
            keyword = "CASE WHEN / Pivot",
            category = "Lógica",
            syntax = "SUM(CASE WHEN cond THEN 1 ELSE 0 END)",
            description = "Evalúa condiciones si/entonces por fila o crea columnas dinámicas estilo tabla cruzada.",
            exampleQuery = "SELECT nombre, CASE WHEN stock = 0 THEN 'Agotado' ELSE 'En stock' END AS estado FROM productos;"
        ),
        SqlReferenceItem(
            id = "ref_union",
            keyword = "UNION / INTERSECT / EXCEPT",
            category = "Conjuntos",
            syntax = "SELECT col FROM a EXCEPT SELECT col FROM b;",
            description = "Apila resultados verticalmente (UNION ALL), busca coincidencias (INTERSECT) o resta conjuntos (EXCEPT).",
            exampleQuery = "SELECT id FROM clientes EXCEPT SELECT cliente_id FROM pedidos;"
        ),
        SqlReferenceItem(
            id = "ref_inner_join",
            keyword = "INNER JOIN",
            category = "Uniones (JOIN)",
            syntax = "FROM tabla_a a INNER JOIN tabla_b b ON a.fk = b.id;",
            description = "Combina filas de dos tablas únicamente cuando hay coincidencia en la clave.",
            exampleQuery = "SELECT p.nombre AS producto, c.nombre AS categoria FROM productos p INNER JOIN categorias c ON p.categoria_id = c.id;"
        ),
        SqlReferenceItem(
            id = "ref_left_join",
            keyword = "LEFT JOIN",
            category = "Uniones (JOIN)",
            syntax = "FROM tabla_a a LEFT JOIN tabla_b b ON a.id = b.fk;",
            description = "Conserva todas las filas de la tabla izquierda aunque no tengan pareja en la derecha.",
            exampleQuery = "SELECT c.nombre, COUNT(p.id) AS pedidos FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, c.nombre;"
        ),
        SqlReferenceItem(
            id = "ref_subquery",
            keyword = "Subconsultas / EXISTS",
            category = "Avanzado",
            syntax = "WHERE col > (SELECT AVG(col) FROM tabla)",
            description = "Usa el resultado de una consulta interna como filtro o condición de existencia.",
            exampleQuery = "SELECT nombre, salario FROM empleados WHERE salario > (SELECT AVG(salario) FROM empleados);"
        ),
        SqlReferenceItem(
            id = "ref_cte",
            keyword = "WITH / WITH RECURSIVE",
            category = "Avanzado",
            syntax = "WITH resumen AS (SELECT ...) SELECT * FROM resumen;",
            description = "Define bloques temporales legibles o recorre jerarquías árbol por árbol recursivamente.",
            exampleQuery = "WITH ventas AS (SELECT cliente_id, SUM(total) AS suma FROM pedidos GROUP BY cliente_id) SELECT c.nombre, v.suma FROM clientes c JOIN ventas v ON c.id = v.cliente_id ORDER BY v.suma DESC;"
        ),
        SqlReferenceItem(
            id = "ref_window",
            keyword = "OVER / ROW_NUMBER / LAG",
            category = "Ventanas",
            syntax = "RANK() OVER (PARTITION BY dept ORDER BY sal DESC)",
            description = "Calcula rankings, medias móviles (ROWS BETWEEN) y comparaciones entre filas sin colapsar los registros.",
            exampleQuery = "SELECT nombre, departamento_id, salario, ROW_NUMBER() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS puesto FROM empleados;"
        ),
        SqlReferenceItem(
            id = "ref_dml",
            keyword = "INSERT / UPDATE / ROLLBACK",
            category = "Modificación",
            syntax = "BEGIN; UPDATE tabla SET col = val WHERE id = 1; ROLLBACK;",
            description = "Inserta, modifica o elimina registros protegidos por transacciones atómicas.",
            exampleQuery = "UPDATE productos SET stock = stock + 5 WHERE id = 8;"
        ),
        SqlReferenceItem(
            id = "ref_explain",
            keyword = "EXPLAIN QUERY PLAN",
            category = "Rendimiento",
            syntax = "EXPLAIN QUERY PLAN SELECT ...;",
            description = "Muestra si el motor recorre toda la tabla (SCAN) o usa un índice (SEARCH).",
            exampleQuery = "EXPLAIN QUERY PLAN SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1;"
        )
    )
}
