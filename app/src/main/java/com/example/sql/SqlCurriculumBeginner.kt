package com.example.sql

val beginnerLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l01_intro",
        number = 1,
        level = SqlLevel.BEGINNER,
        title = "¿Qué es SQL y cómo leer una tabla?",
        summary = "Entiende qué es una base de datos relacional y ejecuta tu primera consulta SELECT.",
        analogy = "Imagina una hoja de cálculo gigante y súper ordenada: cada pestaña es una tabla (como 'productos' o 'clientes'), cada columna es un atributo (nombre, precio) y cada fila es un registro individual.",
        estimatedMinutes = 5,
        xpReward = 50,
        sections = listOf(
            LessonSection(
                title = "El idioma para conversar con los datos",
                body = "SQL significa Structured Query Language (Lenguaje de Consulta Estructurado). No es un lenguaje para diseñar pantallas, sino para hacer preguntas precisas a una base de datos y obtener respuestas al instante.",
                tip = "Las palabras clave de SQL como SELECT y FROM no distinguen mayúsculas de minúsculas, pero escribirlas en MAYÚSCULAS hace que tu código sea mucho más fácil de leer."
            ),
            LessonSection(
                title = "Anatomía de tu primera consulta",
                body = "Toda lectura básica tiene dos piezas fundamentales: qué columnas quieres ver (SELECT) y de qué tabla provienen (FROM). El asterisco (*) es un comodín que significa 'todas las columnas'.",
                codeSnippet = "SELECT * FROM productos;",
                warning = "En proyectos reales con millones de filas, evita abusar de SELECT * porque trae datos que quizá no necesitas. Úsalo para explorar tablas pequeñas o en pruebas."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ver todos los productos",
                explanation = "El asterisco (*) le pide a SQL todas las columnas de la tabla productos.",
                query = "SELECT * FROM productos;"
            ),
            PracticalExample(
                title = "Ver todas las categorías",
                explanation = "Cambiando el nombre después de FROM exploramos otra tabla distinta.",
                query = "SELECT * FROM categorias;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Explora la lista completa de personas registradas: escribe una consulta que devuelva TODAS las columnas de la tabla 'clientes'.",
            starterQuery = "SELECT * FROM ",
            solutionQuery = "SELECT * FROM clientes;",
            hint = "Solo escribe el nombre de la tabla 'clientes' después de FROM y termina con punto y coma (;).",
            relevantTables = listOf("clientes")
        ),
        quiz = QuizQuestion(
            question = "¿Qué representa el asterisco (*) en una consulta como SELECT * FROM clientes?",
            options = listOf(
                "Que queremos contar cuántas filas tiene la tabla",
                "Que queremos seleccionar todas las columnas de la tabla",
                "Que queremos ordenar los datos alfabéticamente",
                "Que queremos borrar los registros repetidos"
            ),
            correctIndex = 1,
            explanation = "El asterisco (*) actúa como comodín para incluir todas las columnas disponibles de la tabla indicada en FROM."
        )
    ),
    SqlLesson(
        id = "l02_select_alias",
        number = 2,
        level = SqlLevel.BEGINNER,
        title = "SELECT específico, cálculos y alias (AS)",
        summary = "Elige solo las columnas que necesitas, haz cálculos al vuelo y renombra encabezados.",
        analogy = "Cuando pides un informe de gastos no necesitas que te impriman el código interno del sistema ni la fecha de creación; solo pides 'Concepto' y 'Monto' con títulos claros.",
        estimatedMinutes = 6,
        xpReward = 60,
        sections = listOf(
            LessonSection(
                title = "Elegir columnas concretas",
                body = "Para pedir columnas específicas, escríbelas separadas por comas entre SELECT y FROM. El orden en que las pongas será el orden exacto en la tabla resultante.",
                codeSnippet = "SELECT nombre, precio FROM productos;"
            ),
            LessonSection(
                title = "Renombrar con AS y calcular valores",
                body = "La palabra clave AS permite ponerle un apodo (alias) más claro a una columna en el resultado. Además, puedes operar números directamente (+, -, *, /), por ejemplo para calcular descuentos o impuestos.",
                codeSnippet = "SELECT nombre AS producto, precio * 0.9 AS con_descuento\nFROM productos;",
                tip = "Los cálculos en SELECT NO modifican los datos guardados en la base de datos; solo transforman cómo se muestran en tu resultado."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Solo nombre y precio",
                explanation = "Omitimos id, categoria_id y stock para enfocarnos en el catálogo.",
                query = "SELECT nombre, precio FROM productos;"
            ),
            PracticalExample(
                title = "Calcular precio con IVA (21%)",
                explanation = "Multiplicamos precio por 1.21 y le damos un alias legible.",
                query = "SELECT nombre AS producto, precio, ROUND(precio * 1.21, 2) AS precio_iva FROM productos;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Muestra únicamente el 'nombre' y la 'ciudad' de todos los 'clientes', pero renombra la columna 'nombre' usando el alias 'cliente'.",
            starterQuery = "SELECT nombre AS ___, ciudad\nFROM clientes;",
            solutionQuery = "SELECT nombre AS cliente, ciudad FROM clientes;",
            hint = "Reemplaza ___ por cliente para que las columnas resultantes sean exactamente (cliente, ciudad).",
            relevantTables = listOf("clientes")
        ),
        quiz = QuizQuestion(
            question = "Si ejecutas SELECT nombre, precio * 2 AS doble FROM productos, ¿qué ocurre con los precios guardados en la tabla?",
            options = listOf(
                "Se duplican permanentemente en la base de datos",
                "Solo se muestran multiplicados en el resultado, la tabla queda intacta",
                "Da error porque SELECT no permite multiplicar",
                "Se borra la columna original precio"
            ),
            correctIndex = 1,
            explanation = "SELECT es una operación de lectura: las expresiones aritméticas solo calculan valores temporales para presentarlos en la salida."
        )
    ),
    SqlLesson(
        id = "l03_where",
        number = 3,
        level = SqlLevel.BEGINNER,
        title = "Filtrar datos con WHERE y operadores",
        summary = "Aprende a quedarte solo con las filas que cumplen tus condiciones usando AND, OR, LIKE e IS NULL.",
        analogy = "WHERE funciona como el filtro de una tienda en línea: 'muéstrame solo auriculares que cuesten menos de 100 y tengan stock disponible'.",
        estimatedMinutes = 8,
        xpReward = 70,
        sections = listOf(
            LessonSection(
                title = "Comparaciones y texto",
                body = "Con WHERE evalúas cada fila una por una. Puedes usar =, != (o <>), >, <, >=, <=. Los textos siempre van entre comillas simples ('Madrid'), mientras los números van sin comillas.",
                codeSnippet = "SELECT nombre, ciudad FROM clientes\nWHERE ciudad = 'Madrid';"
            ),
            LessonSection(
                title = "Combinar condiciones: AND, OR, BETWEEN, IN y LIKE",
                body = "AND exige que se cumplan ambas condiciones; OR acepta que se cumpla al menos una. BETWEEN A AND B verifica rangos inclusivos, IN ('A', 'B') compara contra una lista, y LIKE '%texto%' busca coincidencias parciales.",
                codeSnippet = "SELECT nombre, precio FROM productos\nWHERE precio BETWEEN 30 AND 150\n  AND nombre LIKE '%USB%';"
            ),
            LessonSection(
                title = "El misterio de NULL",
                body = "En SQL, NULL no es cero ni texto vacío: significa 'dato desconocido o ausente'. Nunca puedes comparar con '= NULL'. Siempre debes usar IS NULL o IS NOT NULL.",
                codeSnippet = "SELECT nombre FROM clientes WHERE email IS NULL;",
                warning = "Escribir WHERE email = NULL siempre devuelve 0 filas porque en lógica SQL lo desconocido nunca es igual a nada."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Productos caros con stock",
                explanation = "Combinamos dos condiciones numéricas usando AND.",
                query = "SELECT nombre, precio, stock FROM productos WHERE precio > 100 AND stock > 0;"
            ),
            PracticalExample(
                title = "Clientes sin correo registrado",
                explanation = "Usamos IS NULL para detectar datos faltantes.",
                query = "SELECT id, nombre, ciudad FROM clientes WHERE email IS NULL;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Obtén el 'nombre' y el 'precio' de los productos que cuesten 50 o menos (precio <= 50) y que además tengan inventario disponible (stock > 0).",
            starterQuery = "SELECT nombre, precio\nFROM productos\nWHERE ",
            solutionQuery = "SELECT nombre, precio FROM productos WHERE precio <= 50 AND stock > 0;",
            hint = "Usa AND para unir las dos condiciones: precio <= 50 AND stock > 0.",
            relevantTables = listOf("productos")
        ),
        quiz = QuizQuestion(
            question = "¿Cuál es la forma correcta de encontrar filas donde la columna 'email' no tiene ningún valor?",
            options = listOf(
                "WHERE email = NULL",
                "WHERE email == ''",
                "WHERE email IS NULL",
                "WHERE email NOT EXISTS"
            ),
            correctIndex = 2,
            explanation = "En SQL los valores ausentes (NULL) se comprueban exclusivamente con IS NULL o IS NOT NULL."
        )
    ),
    SqlLesson(
        id = "l04_order_limit_distinct",
        number = 4,
        level = SqlLevel.BEGINNER,
        title = "ORDER BY, LIMIT y DISTINCT",
        summary = "Ordena resultados de mayor a menor, toma los primeros N registros y elimina duplicados.",
        analogy = "Después de filtrar los resultados, quieres ordenarlos 'del más caro al más barato', ver solo el 'Top 3' o saber simplemente en qué ciudades distintas tienes clientes sin repetir nombres.",
        estimatedMinutes = 6,
        xpReward = 70,
        sections = listOf(
            LessonSection(
                title = "Ordenar resultados con ORDER BY",
                body = "Por defecto una tabla no garantiza ningún orden. Con ORDER BY columna ASC ordenas ascendente (A-Z, menor a mayor) y con DESC descendente (Z-A, mayor a menor). Incluso puedes ordenar por más de una columna.",
                codeSnippet = "SELECT nombre, precio FROM productos\nORDER BY precio DESC, nombre ASC;"
            ),
            LessonSection(
                title = "Limitar filas con LIMIT y quitar repetidos con DISTINCT",
                body = "LIMIT N recorta la salida a las primeras N filas (ideal para rankings Top 3 o Top 10). SELECT DISTINCT elimina filas duplicadas del resultado.",
                codeSnippet = "SELECT DISTINCT ciudad FROM clientes\nORDER BY ciudad ASC;",
                tip = "El orden lógico de escritura es siempre: SELECT -> FROM -> WHERE -> ORDER BY -> LIMIT."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ciudades únicas de clientes",
                explanation = "DISTINCT evita que 'Madrid' y 'Barcelona' aparezcan repetidas.",
                query = "SELECT DISTINCT ciudad FROM clientes ORDER BY ciudad ASC;"
            ),
            PracticalExample(
                title = "Los 5 productos más baratos",
                explanation = "Ordenamos ascendente por precio y cortamos en 5.",
                query = "SELECT nombre, precio FROM productos ORDER BY precio ASC LIMIT 5;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Obtén el 'nombre' y el 'precio' de los 3 productos más caros, ordenados de mayor a menor precio.",
            starterQuery = "SELECT nombre, precio\nFROM productos\nORDER BY ___\nLIMIT ___;",
            solutionQuery = "SELECT nombre, precio FROM productos ORDER BY precio DESC LIMIT 3;",
            hint = "Ordena por precio DESC y limita el resultado a 3 filas con LIMIT 3.",
            relevantTables = listOf("productos"),
            orderMatters = true
        ),
        quiz = QuizQuestion(
            question = "¿En qué orden debes escribir las cláusulas en una consulta SQL?",
            options = listOf(
                "SELECT -> WHERE -> FROM -> ORDER BY -> LIMIT",
                "FROM -> SELECT -> LIMIT -> WHERE -> ORDER BY",
                "SELECT -> FROM -> WHERE -> ORDER BY -> LIMIT",
                "SELECT -> FROM -> ORDER BY -> WHERE -> LIMIT"
            ),
            correctIndex = 2,
            explanation = "La sintaxis estándar de SQL sigue estrictamente: SELECT, FROM, WHERE, ORDER BY y al final LIMIT."
        )
    )
)
