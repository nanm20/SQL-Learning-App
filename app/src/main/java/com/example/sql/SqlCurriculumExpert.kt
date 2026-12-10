package com.example.sql

val expertLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l16_cte_recursive",
        number = 16,
        level = SqlLevel.EXPERT,
        title = "CTEs (WITH) y CTEs Recursivos",
        summary = "Organiza consultas por pasos legibles y recorre jerarquías o secuencias con WITH RECURSIVE.",
        analogy = "En vez de meter una caja dentro de otra caja, preparas los ingredientes en cuencos etiquetados arriba de la mesa (WITH). Y con WITH RECURSIVE, puedes escalar un árbol genealógico o de jefes piso por piso automáticamente.",
        estimatedMinutes = 10,
        xpReward = 140,
        sections = listOf(
            LessonSection(
                title = "CTEs encadenados para claridad total",
                body = "Una Common Table Expression (CTE) se define con WITH nombre AS (...) y funciona como una tabla temporal exclusiva de esa consulta. Puedes definir varios pasos separados por comas.",
                codeSnippet = "WITH gasto_cliente AS (\n  SELECT cliente_id, SUM(total) AS gasto_total\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.gasto_total\nFROM clientes c\nJOIN gasto_cliente g ON c.id = g.cliente_id\nORDER BY g.gasto_total DESC;"
            ),
            LessonSection(
                title = "CTEs Recursivos: recorrer jerarquías",
                body = "WITH RECURSIVE tiene dos partes unidas por UNION ALL: un caso base (ej. la directora sin jefe, jefe_id IS NULL) y un paso recursivo que se une con el propio CTE para bajar nivel a nivel hasta no encontrar más subordinados.",
                codeSnippet = "WITH RECURSIVE jerarquia AS (\n  SELECT id, nombre, jefe_id, 1 AS nivel\n  FROM empleados WHERE jefe_id IS NULL\n  UNION ALL\n  SELECT e.id, e.nombre, e.jefe_id, j.nivel + 1\n  FROM empleados e\n  JOIN jerarquia j ON e.jefe_id = j.id\n)\nSELECT nombre, nivel FROM jerarquia;",
                tip = "Pon siempre una condición que termine (o LIMIT) en CTEs recursivos para evitar bucles infinitos."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ranking de gasto por cliente con CTE",
                explanation = "Calculamos primero el total por cliente y luego unimos con sus nombres.",
                query = "WITH gasto_cliente AS (SELECT cliente_id, SUM(total) AS gasto_total FROM pedidos GROUP BY cliente_id) SELECT c.nombre, g.gasto_total FROM clientes c JOIN gasto_cliente g ON c.id = g.cliente_id ORDER BY g.gasto_total DESC;"
            ),
            PracticalExample(
                title = "Árbol jerárquico completo con WITH RECURSIVE",
                explanation = "Calculamos automáticamente si cada persona es Nivel 1 (Dirección) o Nivel 2 (Equipo).",
                query = "WITH RECURSIVE jerarquia AS (SELECT id, nombre, jefe_id, 1 AS nivel FROM empleados WHERE jefe_id IS NULL UNION ALL SELECT e.id, e.nombre, e.jefe_id, j.nivel + 1 FROM empleados e JOIN jerarquia j ON e.jefe_id = j.id) SELECT nombre, nivel FROM jerarquia ORDER BY nivel, nombre;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Usando un CTE (WITH), calcula el gasto total por 'cliente_id' en 'pedidos' y muestra el 'nombre' del cliente y su 'gasto_total' únicamente para clientes cuyo gasto_total supere 400 (ordenados de mayor a menor gasto).",
            starterQuery = "WITH gastos AS (\n  SELECT cliente_id, SUM(total) AS gasto_total\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.gasto_total\nFROM clientes c\nJOIN gastos g ON ___\nWHERE ___\nORDER BY g.gasto_total DESC;",
            solutionQuery = "WITH gastos AS (SELECT cliente_id, SUM(total) AS gasto_total FROM pedidos GROUP BY cliente_id) SELECT c.nombre, g.gasto_total FROM clientes c JOIN gastos g ON c.id = g.cliente_id WHERE g.gasto_total > 400 ORDER BY g.gasto_total DESC;",
            hint = "Une c.id = g.cliente_id y filtra con WHERE g.gasto_total > 400.",
            relevantTables = listOf("pedidos", "clientes"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Cuánto tiempo existe la tabla temporal definida con WITH nombre AS (...)?",
                options = listOf(
                    "Se guarda en el disco permanentemente",
                    "Solo dura durante la ejecución de esa única consulta",
                    "Dura 24 horas en memoria",
                    "Se comparte entre todos los usuarios"
                ),
                correctIndex = 1,
                explanation = "Un CTE solo existe dentro de esa consulta; no crea objetos físicos en la base de datos."
            ),
            QuizQuestion(
                question = "¿Qué dos partes necesita un CTE recursivo (WITH RECURSIVE)?",
                options = listOf(
                    "Un INSERT y un DELETE",
                    "Un caso base (ancla) y un paso recursivo unidos con UNION o UNION ALL",
                    "Dos tablas con LEFT JOIN",
                    "Un GROUP BY y un HAVING"
                ),
                correctIndex = 1,
                explanation = "El caso ancla arranca la recursión y el miembro recursivo se referencia a sí mismo hasta quedarse sin nuevas filas."
            ),
            QuizQuestion(
                question = "¿Por qué los equipos profesionales prefieren CTEs frente a subconsultas muy anidadas?",
                options = listOf(
                    "Porque el código se lee de arriba abajo paso a paso y es mucho más fácil de mantener",
                    "Porque las subconsultas están prohibidas en SQL moderno",
                    "Porque los CTEs ignoran los valores NULL",
                    "Porque permiten saltarse la cláusula FROM"
                ),
                correctIndex = 0,
                explanation = "La modularidad de los CTEs convierte consultas complejas en bloques con nombres descriptivos."
            )
        )
    ),
    SqlLesson(
        id = "l17_window_ranking",
        number = 17,
        level = SqlLevel.EXPERT,
        title = "Funciones de ventana: OVER, PARTITION BY y rankings",
        summary = "Calcula rankings y comparativas por grupo SIN colapsar ni perder las filas individuales.",
        analogy = "GROUP BY aplasta todo un departamento en una sola fila resumen. En cambio, OVER (PARTITION BY departamento) pone a cada empleado una medalla indicando su puesto dentro de su departamento conservando todas las filas visibles.",
        estimatedMinutes = 11,
        xpReward = 150,
        diagramType = SqlDiagramType.WINDOW_VS_GROUP_BY,
        sections = listOf(
            LessonSection(
                title = "La magia de OVER() y PARTITION BY",
                body = "Una función de ventana mira un conjunto de filas ('ventana') relacionadas con la fila actual. PARTITION BY divide los datos en particiones (como GROUP BY), pero sin reducir el número de filas de salida.",
                codeSnippet = "SELECT nombre, departamento_id, salario,\n  RANK() OVER (PARTITION BY departamento_id ORDER BY salario DESC) AS puesto\nFROM empleados;"
            ),
            LessonSection(
                title = "ROW_NUMBER vs RANK vs DENSE_RANK",
                body = "• ROW_NUMBER(): asigna 1, 2, 3, 4 sin empates.\n• RANK(): si dos empatan en 1º, el siguiente salta a 3º (1, 1, 3).\n• DENSE_RANK(): si dos empatan en 1º, el siguiente es 2º (1, 1, 2).",
                tip = "Para obtener el Top 1 mejor pagado de cada departamento, envuelve el ROW_NUMBER() en un CTE y filtra WHERE ranking = 1."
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
        quizzes = listOf(
            QuizQuestion(
                question = "¿Cuál es la diferencia principal entre GROUP BY y OVER (PARTITION BY ...)?",
                options = listOf(
                    "OVER solo funciona con fechas",
                    "GROUP BY colapsa cada grupo en una sola fila; OVER mantiene todas las filas individuales visibles",
                    "GROUP BY no permite usar SUM()",
                    "OVER modifica los datos originales"
                ),
                correctIndex = 1,
                explanation = "Las funciones de ventana agregan o rankean sobre grupos conservando intacta cada fila individual."
            ),
            QuizQuestion(
                question = "Si dos empleados empatan en 1er lugar de salario, ¿qué puesto asigna DENSE_RANK() al siguiente empleado?",
                options = listOf("3", "2", "1", "NULL"),
                correctIndex = 1,
                explanation = "RANK() salta al 3 (1, 1, 3), mientras que DENSE_RANK() no deja huecos y asigna el 2 (1, 1, 2)."
            ),
            QuizQuestion(
                question = "¿Por qué no puedes escribir WHERE ROW_NUMBER() OVER (...) = 1 directamente?",
                options = listOf(
                    "Porque las funciones de ventana se calculan en la fase SELECT, después de WHERE; debes envolverla en un CTE o subconsulta",
                    "Porque ROW_NUMBER() solo empieza en 0",
                    "Porque WHERE no acepta '='",
                    "Sí se puede sin CTE"
                ),
                correctIndex = 0,
                explanation = "Siguiendo el orden de ejecución SQL, WHERE ocurre antes que SELECT. Usar un CTE te permite filtrar por el resultado de la ventana."
            )
        )
    ),
    SqlLesson(
        id = "l18_window_frames_lag",
        number = 18,
        level = SqlLevel.EXPERT,
        title = "Ventanas móviles (ROWS BETWEEN), LAG y LEAD",
        summary = "Calcula promedios móviles, acumulados progresivos y compara filas vecinas.",
        analogy = "Es como mirar tu extracto bancario: además de cada movimiento, ves el saldo acumulado hasta ese día, el promedio de tus últimos 3 gastos y cuánto varió respecto al gasto anterior.",
        estimatedMinutes = 10,
        xpReward = 150,
        sections = listOf(
            LessonSection(
                title = "Suma acumulada y marcos ROWS BETWEEN",
                body = "Al poner ORDER BY en SUM(total) OVER (ORDER BY fecha, id), SQL suma desde el inicio hasta la fila actual. Con ROWS BETWEEN 2 PRECEDING AND CURRENT ROW calculas una ventana móvil exacta de los últimos 3 registros.",
                codeSnippet = "SELECT id, fecha, total,\n  SUM(total) OVER (ORDER BY fecha, id) AS acumulado,\n  ROUND(AVG(total) OVER (ORDER BY fecha, id ROWS BETWEEN 2 PRECEDING AND CURRENT ROW), 2) AS media_movil_3\nFROM pedidos;"
            ),
            LessonSection(
                title = "Viajar entre filas con LAG y LEAD",
                body = "LAG(columna) mira el valor de la fila ANTERIOR según el orden indicado; LEAD(columna) mira la fila SIGUIENTE. Así calculas diferencias entre pedidos consecutivos sin hacer auto-joins.",
                codeSnippet = "SELECT id, fecha, total,\n  LAG(total) OVER (ORDER BY fecha, id) AS pedido_anterior\nFROM pedidos;",
                tip = "Puedes pasar un valor por defecto en LAG cuando no existe fila previa: LAG(total, 1, 0)."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ingresos acumulados y promedio móvil",
                explanation = "Calculamos acumulado total y media móvil de las últimas 3 compras.",
                query = "SELECT id, fecha, total, SUM(total) OVER (ORDER BY fecha, id) AS acumulado, ROUND(AVG(total) OVER (ORDER BY fecha, id ROWS BETWEEN 2 PRECEDING AND CURRENT ROW), 2) AS media_3 FROM pedidos;"
            ),
            PracticalExample(
                title = "Comparar cada pedido contra el anterior",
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
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué función usarías para comparar las ventas de cada mes contra las ventas del mes SIGUIENTE?",
                options = listOf("LAG()", "LEAD()", "DENSE_RANK()", "COALESCE()"),
                correctIndex = 1,
                explanation = "LAG() mira filas anteriores y LEAD() mira filas posteriores dentro de la ventana ordenada."
            ),
            QuizQuestion(
                question = "¿Qué filas incluye ROWS BETWEEN 2 PRECEDING AND CURRENT ROW?",
                options = listOf(
                    "Solo las 2 primeras filas de toda la tabla",
                    "Las 2 filas inmediatamente anteriores más la fila actual (3 filas en total)",
                    "Las 2 filas siguientes",
                    "Todas las filas del año"
                ),
                correctIndex = 1,
                explanation = "Es una ventana deslizante de tamaño 3 ideal para medias móviles en series temporales."
            ),
            QuizQuestion(
                question = "¿Qué devuelve LAG(total) en la primera fila de la ventana?",
                options = listOf("0", "NULL (salvo que indiques un valor por defecto como 3er argumento)", "El último valor", "Error"),
                correctIndex = 1,
                explanation = "Al no haber fila previa antes de la primera, LAG devuelve NULL por defecto."
            )
        )
    ),
    SqlLesson(
        id = "l19_pivoting_analytics",
        number = 19,
        level = SqlLevel.EXPERT,
        title = "Pivoteo condicional y analítica avanzada",
        summary = "Transforma filas en columnas estilo tabla dinámica (SUM + CASE WHEN) para dashboards ejecutivos.",
        analogy = "En vez de ver una lista vertical larga con estados repetidos ('Completado', 'Pendiente', 'Enviado'), conviertes cada estado en su propia columna para ver todo de un vistazo.",
        estimatedMinutes = 9,
        xpReward = 155,
        sections = listOf(
            LessonSection(
                title = "Agregación condicional (Pivot Table en SQL)",
                body = "Combinando SUM() o COUNT() con CASE WHEN ... THEN 1 ELSE 0 END dentro de un GROUP BY, creas tablas cruzadas sin depender de extensiones propietarias.",
                codeSnippet = "SELECT cliente_id,\n  SUM(CASE WHEN estado = 'Completado' THEN 1 ELSE 0 END) AS completados,\n  SUM(CASE WHEN estado = 'Enviado' THEN 1 ELSE 0 END) AS enviados,\n  SUM(CASE WHEN estado = 'Pendiente' THEN 1 ELSE 0 END) AS pendientes\nFROM pedidos\nGROUP BY cliente_id;"
            ),
            LessonSection(
                title = "Calcular porcentajes sobre el total con OVER()",
                body = "Uniendo SUM(total) de GROUP BY con SUM(SUM(total)) OVER () calculas en una sola consulta qué porcentaje de los ingresos representa cada categoría o estado.",
                codeSnippet = "SELECT estado, SUM(total) AS ventas,\n  ROUND(SUM(total) * 100.0 / SUM(SUM(total)) OVER (), 1) AS porcentaje\nFROM pedidos\nGROUP BY estado;",
                tip = "Multiplica por 100.0 (con decimal .0) para evitar división entera en SQLite."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Tabla cruzada de pedidos por cliente y estado",
                explanation = "Cada estado se convierte en una columna numérica.",
                query = "SELECT c.nombre, SUM(CASE WHEN p.estado = 'Completado' THEN 1 ELSE 0 END) AS completados, SUM(CASE WHEN p.estado = 'Enviado' THEN 1 ELSE 0 END) AS enviados, SUM(CASE WHEN p.estado = 'Pendiente' THEN 1 ELSE 0 END) AS pendientes FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, c.nombre;"
            ),
            PracticalExample(
                title = "Porcentaje de ingresos por estado",
                explanation = "Dividimos cada grupo entre el gran total usando OVER().",
                query = "SELECT estado, SUM(total) AS monto, ROUND(SUM(total) * 100.0 / SUM(SUM(total)) OVER (), 1) AS pct_total FROM pedidos GROUP BY estado;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Crea un resumen por 'departamento_id' de la tabla 'empleados' con tres columnas: 'departamento_id', 'seniors' (cantidad de empleados con salario >= 5000) y 'juniors' (cantidad con salario < 5000), ordenado por departamento_id ASC.",
            starterQuery = "SELECT departamento_id,\n  SUM(CASE WHEN salario >= 5000 THEN 1 ELSE 0 END) AS seniors,\n  ___ AS juniors\nFROM empleados\nGROUP BY departamento_id\nORDER BY departamento_id ASC;",
            solutionQuery = "SELECT departamento_id, SUM(CASE WHEN salario >= 5000 THEN 1 ELSE 0 END) AS seniors, SUM(CASE WHEN salario < 5000 THEN 1 ELSE 0 END) AS juniors FROM empleados GROUP BY departamento_id ORDER BY departamento_id ASC;",
            hint = "Completa con: SUM(CASE WHEN salario < 5000 THEN 1 ELSE 0 END)",
            relevantTables = listOf("empleados"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Por qué en SQLite escribimos 100.0 en vez de 100 al calcular porcentajes como 25 * 100.0 / 200?",
                options = listOf(
                    "Porque 25 / 200 sin decimales realizaría división entera y devolvería 0",
                    "Porque 100 está reservado para LIMIT",
                    "Para redondear hacia arriba",
                    "Solo es estético"
                ),
                correctIndex = 0,
                explanation = "En SQLite y otros motores, dividir dos enteros produce un entero truncado; incluir un decimal (.0) fuerza división real."
            ),
            QuizQuestion(
                question = "¿Cómo se implementa un pivoteo (filas a columnas) portable en cualquier motor SQL?",
                options = listOf(
                    "Con SUM(CASE WHEN condicion THEN valor ELSE 0 END) junto a GROUP BY",
                    "Con ORDER BY PIVOT",
                    "Con CROSS JOIN",
                    "Con DISTINCT *"
                ),
                correctIndex = 0,
                explanation = "La agregación condicional con CASE WHEN funciona de forma estándar en SQLite, PostgreSQL, MySQL y SQL Server."
            ),
            QuizQuestion(
                question = "Si usas COUNT(CASE WHEN estado = 'Pendiente' THEN 1 END) sin ELSE, ¿qué ocurre?",
                options = listOf(
                    "Falla por sintaxis",
                    "El CASE devuelve NULL cuando no cumple y COUNT() ignora el NULL, dando el conteo exacto",
                    "Cuenta todas las filas",
                    "Devuelve siempre 1"
                ),
                correctIndex = 1,
                explanation = "Sin ELSE, CASE devuelve NULL y COUNT() lo ignora. Con SUM() en cambio, ELSE 0 es preferible para evitar un resultado NULL si ninguna fila coincide."
            )
        )
    ),
    SqlLesson(
        id = "l20_indexes_explain",
        number = 20,
        level = SqlLevel.EXPERT,
        title = "Índices, EXPLAIN QUERY PLAN y optimización",
        summary = "Entiende cómo busca el motor SQL por dentro y cómo acelerar consultas en producción.",
        analogy = "Buscar una palabra en un libro sin índice te obliga a leer página por página (SCAN). Un índice al final del libro te lleva directo a la página exacta en un segundo (SEARCH).",
        estimatedMinutes = 9,
        xpReward = 160,
        sections = listOf(
            LessonSection(
                title = "SCAN TABLE vs SEARCH USING INDEX",
                body = "Cuando antepones EXPLAIN QUERY PLAN a una consulta, el motor revela su plan:\n• SCAN tabla: lee toda la tabla fila por fila.\n• SEARCH tabla USING INDEX ...: salta directo usando un árbol B-Tree.",
                codeSnippet = "EXPLAIN QUERY PLAN\nSELECT id, fecha, total FROM pedidos WHERE cliente_id = 1;"
            ),
            LessonSection(
                title = "Índices compuestos y anti-patrones",
                body = "1. Crea índices sobre columnas muy usadas en WHERE y JOIN.\n2. El orden en índices compuestos importa: INDEX(ciudad, fecha) acelera filtros por ciudad o (ciudad + fecha), pero no por fecha sola.\n3. Evita envolver columnas indexadas en funciones dentro del WHERE (ej. LOWER(email) = ...) o usar LIKE '%texto' con comodín al principio.",
                codeSnippet = "CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos(cliente_id);",
                warning = "No indexes todas las columnas sin criterio: cada índice acelera lecturas (SELECT), pero ralentiza un poco escrituras (INSERT/UPDATE/DELETE) porque también debe actualizarse."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Inspeccionar el plan de ejecución",
                explanation = "Observa cómo SQLite explica qué tabla escanea o busca.",
                query = "EXPLAIN QUERY PLAN SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1 ORDER BY fecha DESC;"
            ),
            PracticalExample(
                title = "Crear índice y volver a inspeccionar",
                explanation = "Tras crear idx_pedidos_cliente, SQLite cambia de SCAN a SEARCH USING INDEX.",
                query = "CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos(cliente_id); EXPLAIN QUERY PLAN SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Cierra el curso aplicando buenas prácticas: escribe una consulta que obtenga únicamente 'id', 'fecha' y 'total' (sin SELECT *) de los pedidos del cliente con cliente_id = 1, ordenados por fecha más reciente primero (fecha DESC).",
            starterQuery = "SELECT ___\nFROM pedidos\nWHERE ___\nORDER BY ___;",
            solutionQuery = "SELECT id, fecha, total FROM pedidos WHERE cliente_id = 1 ORDER BY fecha DESC;",
            hint = "Selecciona id, fecha, total; filtra WHERE cliente_id = 1 y ordena con ORDER BY fecha DESC.",
            relevantTables = listOf("pedidos"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Cuál de estos filtros suele impedir que la base de datos aproveche un índice B-Tree en 'nombre'?",
                options = listOf(
                    "WHERE nombre = 'Ana García'",
                    "WHERE nombre LIKE 'Ana%'",
                    "WHERE nombre LIKE '%García'",
                    "WHERE id = 5"
                ),
                correctIndex = 2,
                explanation = "Cuando el comodín '%' está al principio ('%García'), el motor no sabe por qué letra empezar en el índice y debe recorrer toda la tabla."
            ),
            QuizQuestion(
                question = "¿Qué desventaja tiene crear demasiados índices innecesarios en una tabla?",
                options = listOf(
                    "Hace más lentas las operaciones INSERT, UPDATE y DELETE y ocupa más almacenamiento",
                    "Hace que SELECT devuelva filas duplicadas",
                    "Borra las claves foráneas",
                    "No tiene ninguna desventaja"
                ),
                correctIndex = 0,
                explanation = "Cada escritura en la tabla exige actualizar todos sus índices asociados; por eso se indexan solo columnas clave de consulta."
            ),
            QuizQuestion(
                question = "En EXPLAIN QUERY PLAN, ¿qué indica 'SEARCH pedidos USING INDEX'?",
                options = listOf(
                    "Que hubo un error en la tabla",
                    "Que el motor usó un índice para localizar rápidamente las filas sin escanear toda la tabla",
                    "Que leyó toda la tabla desde la fila 1 hasta el final",
                    "Que la consulta devolvió 0 filas"
                ),
                correctIndex = 1,
                explanation = "SEARCH USING INDEX es la señal de que tu consulta está aprovechando un acceso indexado rápido."
            )
        )
    )
)
