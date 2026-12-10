package com.example.sql

val expertLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l13_cte_with",
        number = 13,
        level = SqlLevel.EXPERT,
        title = "CTEs (WITH): consultas limpias y modulares",
        summary = "Organiza análisis complejos por pasos usando Common Table Expressions.",
        analogy = "En vez de meter una caja dentro de otra caja dentro de otra caja (subconsultas anidadas difíciles de leer), preparas los ingredientes en cuencos etiquetados arriba de la mesa (WITH) y al final los mezclas.",
        estimatedMinutes = 9,
        xpReward = 140,
        sections = listOf(
            LessonSection(
                title = "¿Qué es un CTE?",
                body = "Una Common Table Expression (CTE) se define al inicio con WITH nombre_cte AS (...) y actúa como una tabla temporal exclusiva para esa consulta. Hace que el código sea muchísimo más fácil de leer, depurar y mantener.",
                codeSnippet = "WITH gasto_por_cliente AS (\n  SELECT cliente_id, SUM(total) AS gasto_total\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.gasto_total\nFROM clientes c\nJOIN gasto_por_cliente g ON c.id = g.cliente_id\nORDER BY g.gasto_total DESC;"
            ),
            LessonSection(
                title = "Encadenar múltiples CTEs",
                body = "Puedes definir varios pasos separados por comas usando un único WITH al principio. Incluso el segundo CTE puede leer los resultados del primer CTE.",
                codeSnippet = "WITH ventas_depto AS (\n  SELECT departamento_id, AVG(salario) AS media\n  FROM empleados\n  GROUP BY departamento_id\n)\nSELECT d.nombre, ROUND(v.media, 2) AS salario_medio\nFROM departamentos d\nJOIN ventas_depto v ON d.id = v.departamento_id;",
                tip = "Los CTEs son la práctica estándar en análisis de datos, ciencia de datos e ingeniería de software moderna."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ranking de gasto por cliente con CTE",
                explanation = "Calculamos primero el total por cliente y luego unimos con sus nombres.",
                query = "WITH gasto_cliente AS (SELECT cliente_id, SUM(total) AS gasto_total FROM pedidos GROUP BY cliente_id) SELECT c.nombre, g.gasto_total FROM clientes c JOIN gasto_cliente g ON c.id = g.cliente_id ORDER BY g.gasto_total DESC;"
            ),
            PracticalExample(
                title = "Salario promedio por departamento",
                explanation = "Separamos la agregación del cruce con departamentos.",
                query = "WITH medias AS (SELECT departamento_id, ROUND(AVG(salario), 2) AS media_salarial FROM empleados GROUP BY departamento_id) SELECT d.nombre, m.media_salarial FROM departamentos d JOIN medias m ON d.id = m.departamento_id ORDER BY m.media_salarial DESC;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Usando un CTE (WITH), calcula el gasto total por 'cliente_id' en 'pedidos' y luego muestra el 'nombre' del cliente y su 'gasto_total' únicamente para clientes cuyo gasto_total supere 400 (ordenados de mayor a menor gasto).",
            starterQuery = "WITH gastos AS (\n  SELECT cliente_id, SUM(total) AS gasto_total\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.gasto_total\nFROM clientes c\nJOIN gastos g ON ___\nWHERE ___\nORDER BY g.gasto_total DESC;",
            solutionQuery = "WITH gastos AS (SELECT cliente_id, SUM(total) AS gasto_total FROM pedidos GROUP BY cliente_id) SELECT c.nombre, g.gasto_total FROM clientes c JOIN gastos g ON c.id = g.cliente_id WHERE g.gasto_total > 400 ORDER BY g.gasto_total DESC;",
            hint = "Une c.id = g.cliente_id y filtra con WHERE g.gasto_total > 400.",
            relevantTables = listOf("pedidos", "clientes"),
            orderMatters = true
        ),
        quiz = QuizQuestion(
            question = "¿Cuánto tiempo existe la tabla temporal definida con WITH nombre AS (...)?",
            options = listOf(
                "Se guarda en el disco permanentemente hasta usar DROP",
                "Solo dura durante la ejecución de esa única consulta",
                "Dura 24 horas en memoria",
                "Se comparte entre todos los usuarios de la base de datos"
            ),
            correctIndex = 1,
            explanation = "Un CTE solo existe en el contexto de la consulta donde fue definido; no crea tablas físicas en la base de datos."
        )
    ),
    SqlLesson(
        id = "l14_window_ranking",
        number = 14,
        level = SqlLevel.EXPERT,
        title = "Funciones de ventana: OVER, PARTITION BY y rankings",
        summary = "Calcula rankings y comparativas por grupo SIN colapsar ni perder las filas individuales.",
        analogy = "GROUP BY aplasta a todo un departamento en una sola fila resumen. En cambio, OVER (PARTITION BY departamento) le pone a cada empleado una medalla indicando su puesto dentro de su propio departamento, conservando todos los empleados visibles.",
        estimatedMinutes = 11,
        xpReward = 150,
        sections = listOf(
            LessonSection(
                title = "La magia de OVER() y PARTITION BY",
                body = "Una función de ventana mira un conjunto de filas ('ventana') relacionadas con la fila actual. PARTITION BY divide los datos en grupos (como GROUP BY), pero sin reducir el número de filas de salida.",
                codeSnippet = "SELECT nombre, departamento_id, salario,\n  RANK() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS puesto\nFROM empleados;"
            ),
            LessonSection(
                title = "ROW_NUMBER vs RANK vs DENSE_RANK",
                body = "• ROW_NUMBER(): asigna 1, 2, 3, 4 sin empates.\n• RANK(): si dos empatan en 1º, el siguiente salta a 3º (1, 1, 3).\n• DENSE_RANK(): si dos empatan en 1º, el siguiente es 2º (1, 1, 2).",
                tip = "Para obtener el empleado mejor pagado de cada departamento, envuelve el ROW_NUMBER() en un CTE y filtra WHERE ranking = 1."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ranking salarial por departamento",
                explanation = "Cada departamento reinicia la numeración del puesto salarial desde 1.",
                query = "SELECT nombre, departamento_id, salario, RANK() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS puesto_depto FROM empleados;"
            ),
            PracticalExample(
                title = "Top 1 mejor pagado de cada departamento",
                explanation = "Combinamos CTE + ROW_NUMBER() para quedarnos con el #1 de cada área.",
                query = "WITH ranked AS (SELECT nombre, departamento_id, salario, ROW_NUMBER() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS rn FROM empleados) SELECT nombre, departamento_id, salario FROM ranked WHERE rn = 1;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Muestra 'nombre', 'departamento_id', 'salario' y el número de posición usando ROW_NUMBER() ordenado por 'salario DESC' dentro de cada 'departamento_id', con el alias 'ranking'.",
            starterQuery = "SELECT nombre, departamento_id, salario,\n  ROW_NUMBER() OVER (___) AS ranking\nFROM empleados;",
            solutionQuery = "SELECT nombre, departamento_id, salario, ROW_NUMBER() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS ranking FROM empleados;",
            hint = "Dentro de OVER(...) escribe: PARTITION BY departamento_id ORDER BY salario DESC",
            relevantTables = listOf("empleados"),
            orderMatters = false
        ),
        quiz = QuizQuestion(
            question = "¿Cuál es la diferencia principal entre GROUP BY y una función de ventana con OVER (PARTITION BY ...)?",
            options = listOf(
                "OVER solo funciona con fechas",
                "GROUP BY colapsa cada grupo en una sola fila; OVER mantiene todas las filas individuales visibles",
                "GROUP BY no permite usar SUM()",
                "OVER modifica los datos originales de la tabla"
            ),
            correctIndex = 1,
            explanation = "Las funciones de ventana permiten agregar o rankear sobre grupos manteniendo cada fila individual intacta en el resultado."
        )
    ),
    SqlLesson(
        id = "l15_window_running_lag",
        number = 15,
        level = SqlLevel.EXPERT,
        title = "Totales acumulados y LAG / LEAD",
        summary = "Calcula sumas progresivas y compara cualquier fila con la fila anterior o siguiente.",
        analogy = "Es como mirar tu extracto bancario: además del monto de cada movimiento, ves el saldo acumulado hasta ese día y cuánto gastaste en comparación con el movimiento anterior.",
        estimatedMinutes = 10,
        xpReward = 150,
        sections = listOf(
            LessonSection(
                title = "Suma acumulada (Running Total)",
                body = "Cuando pones ORDER BY dentro de SUM(total) OVER (ORDER BY fecha, id), SQL suma progresivamente desde la primera fila hasta la fila actual.",
                codeSnippet = "SELECT id, fecha, total,\n  SUM(total) OVER (ORDER BY fecha, id) AS acumulado\nFROM pedidos;"
            ),
            LessonSection(
                title = "Viajar entre filas con LAG y LEAD",
                body = "LAG(columna) mira el valor de la fila ANTERIOR según el orden indicado; LEAD(columna) mira la fila SIGUIENTE. Así puedes calcular variaciones entre pedidos consecutivos sin hacer auto-joins.",
                codeSnippet = "SELECT id, fecha, total,\n  LAG(total) OVER (ORDER BY fecha, id) AS pedido_anterior\nFROM pedidos;",
                tip = "En la primera fila, LAG() devuelve NULL porque no hay nada antes. Puedes pasar un valor por defecto como tercer argumento: LAG(total, 1, 0)."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ingresos acumulados cronológicamente",
                explanation = "Observa cómo la columna acumulado va creciendo con cada nuevo pedido.",
                query = "SELECT id, fecha, total, SUM(total) OVER (ORDER BY fecha, id) AS acumulado FROM pedidos;"
            ),
            PracticalExample(
                title = "Diferencia respecto al pedido anterior",
                explanation = "Restamos LAG(total) al total actual para medir variación.",
                query = "SELECT id, fecha, total, LAG(total) OVER (ORDER BY fecha, id) AS anterior, total - LAG(total) OVER (ORDER BY fecha, id) AS diferencia FROM pedidos;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Lista 'id', 'fecha' y 'total' de la tabla 'pedidos', junto con el total del pedido anterior cronológicamente usando LAG(total) OVER (ORDER BY fecha, id) con el alias 'pedido_anterior'.",
            starterQuery = "SELECT id, fecha, total,\n  ___ OVER (ORDER BY fecha, id) AS pedido_anterior\nFROM pedidos;",
            solutionQuery = "SELECT id, fecha, total, LAG(total) OVER (ORDER BY fecha, id) AS pedido_anterior FROM pedidos;",
            hint = "Usa LAG(total) justo antes de OVER (ORDER BY fecha, id).",
            relevantTables = listOf("pedidos"),
            orderMatters = true
        ),
        quiz = QuizQuestion(
            question = "¿Qué función de ventana usarías para comparar las ventas de cada mes contra las ventas del mes SIGUIENTE?",
            options = listOf(
                "LAG()",
                "LEAD()",
                "DENSE_RANK()",
                "COALESCE()"
            ),
            correctIndex = 1,
            explanation = "LAG() mira filas anteriores y LEAD() mira filas posteriores dentro de la ventana ordenada."
        )
    ),
    SqlLesson(
        id = "l16_indexes_explain",
        number = 16,
        level = SqlLevel.EXPERT,
        title = "Índices, EXPLAIN QUERY PLAN y optimización",
        summary = "Entiende cómo busca el motor SQL por dentro y cómo evitar consultas lentas en producción.",
        analogy = "Buscar una palabra en un libro sin índice te obliga a leer página por página desde la 1 hasta la 500 (SCAN). Un índice al final del libro te lleva directo a la página exacta en un segundo (SEARCH).",
        estimatedMinutes = 9,
        xpReward = 160,
        sections = listOf(
            LessonSection(
                title = "SCAN TABLE vs SEARCH USING INDEX",
                body = "Cuando ejecutas EXPLAIN QUERY PLAN antes de una consulta, el motor te revela su estrategia:\n• SCAN tabla: lee toda la tabla fila por fila (lento en tablas grandes).\n• SEARCH tabla USING INDEX ...: salta directo usando un índice B-Tree (rápidísimo).",
                codeSnippet = "EXPLAIN QUERY PLAN\nSELECT * FROM pedidos WHERE cliente_id = 1;"
            ),
            LessonSection(
                title = "Reglas de oro de rendimiento",
                body = "1. Crea índices sobre columnas usadas frecuentemente en WHERE y JOIN.\n2. Evita aplicar funciones sobre columnas indexadas en WHERE (ej. WHERE LOWER(email) = ... anula el índice).\n3. Un LIKE '%texto' con comodín al inicio obliga a recorrer toda la tabla; 'texto%' sí aprovecha índices.",
                codeSnippet = "CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos(cliente_id);",
                warning = "No crees índices en todas las columnas sin criterio: aceleran la lectura (SELECT), pero hacen un poco más lentas las escrituras (INSERT/UPDATE/DELETE) porque deben actualizarse."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Inspeccionar el plan de ejecución",
                explanation = "Observa cómo SQLite explica qué tabla escanea o busca.",
                query = "EXPLAIN QUERY PLAN SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1 ORDER BY fecha DESC;"
            ),
            PracticalExample(
                title = "Consulta selectiva sin SELECT *",
                explanation = "Pedir solo las columnas necesarias reduce memoria y lectura en disco.",
                query = "SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1 ORDER BY fecha DESC;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Para cerrar el curso con buenas prácticas de rendimiento: escribe una consulta que obtenga únicamente 'id', 'fecha' y 'total' (sin SELECT *) de los pedidos del cliente con cliente_id = 1, ordenados por fecha más reciente primero (fecha DESC).",
            starterQuery = "SELECT ___\nFROM pedidos\nWHERE ___\nORDER BY ___;",
            solutionQuery = "SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1 ORDER BY fecha DESC;",
            hint = "Selecciona id, fecha, total; filtra WHERE cliente_id = 1 y ordena con ORDER BY fecha DESC.",
            relevantTables = listOf("pedidos"),
            orderMatters = true
        ),
        quiz = QuizQuestion(
            question = "¿Cuál de estos filtros suele impedir que la base de datos aproveche un índice B-Tree normal en la columna 'nombre'?",
            options = listOf(
                "WHERE nombre = 'Ana García'",
                "WHERE nombre LIKE 'Ana%'",
                "WHERE nombre LIKE '%García'",
                "WHERE id = 5"
            ),
            correctIndex = 2,
            explanation = "Cuando el comodín '%' está al principio ('%García'), el motor no sabe por qué letra empezar en el índice alfabético y debe escanear la tabla."
        )
    )
)
