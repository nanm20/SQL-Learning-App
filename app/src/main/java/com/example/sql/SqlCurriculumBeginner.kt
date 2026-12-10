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
        diagramType = SqlDiagramType.TABLE_ANATOMY,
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
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué representa el asterisco (*) en una consulta como SELECT * FROM clientes?",
                options = listOf(
                    "Contar cuántas filas tiene la tabla",
                    "Seleccionar todas las columnas de la tabla",
                    "Ordenar los datos alfabéticamente",
                    "Borrar los registros repetidos"
                ),
                correctIndex = 1,
                explanation = "El asterisco (*) actúa como comodín para incluir todas las columnas disponibles de la tabla indicada en FROM."
            ),
            QuizQuestion(
                question = "En una base de datos relacional, ¿qué representa cada FILA de una tabla como 'clientes'?",
                options = listOf(
                    "Un atributo común a todos",
                    "Un registro individual (una persona concreta)",
                    "El nombre de la base de datos",
                    "Una operación matemática"
                ),
                correctIndex = 1,
                explanation = "Cada fila (o registro) representa un elemento individual, mientras que cada columna describe un atributo de ese elemento."
            ),
            QuizQuestion(
                question = "¿Para qué sirve la Clave Primaria (Primary Key, por ejemplo 'id')?",
                options = listOf(
                    "Para cifrar las contraseñas",
                    "Para identificar de forma única e irrepetible cada fila",
                    "Para ordenar el texto en negrita",
                    "Para conectar a internet"
                ),
                correctIndex = 1,
                explanation = "La clave primaria garantiza que cada fila pueda distinguirse sin ambigüedad, incluso si dos clientes se llaman igual."
            )
        )
    ),
    SqlLesson(
        id = "l02_select_alias",
        number = 2,
        level = SqlLevel.BEGINNER,
        title = "SELECT específico, cálculos y alias (AS)",
        summary = "Elige solo las columnas que necesitas, haz cálculos al vuelo y renombra encabezados.",
        analogy = "Cuando pides un informe de gastos no necesitas que te impriman el código interno del sistema; solo pides 'Concepto' y 'Monto' con títulos claros.",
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
                body = "La palabra clave AS permite ponerle un apodo (alias) más claro a una columna en el resultado. Además, puedes operar números directamente (+, -, *, /) o concatenar textos.",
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
            ),
            PracticalExample(
                title = "Valor total en inventario por producto",
                explanation = "Multiplicamos precio por stock para conocer cuánto dinero hay almacenado.",
                query = "SELECT nombre, precio * stock AS valor_inventario FROM productos;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Muestra únicamente el 'nombre' y la 'ciudad' de todos los 'clientes', pero renombra la columna 'nombre' usando el alias 'cliente'.",
            starterQuery = "SELECT nombre AS ___, ciudad\nFROM clientes;",
            solutionQuery = "SELECT nombre AS cliente, ciudad FROM clientes;",
            hint = "Reemplaza ___ por cliente para que las columnas resultantes sean exactamente (cliente, ciudad).",
            relevantTables = listOf("clientes")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "Si ejecutas SELECT nombre, precio * 2 AS doble FROM productos, ¿qué ocurre con los precios guardados en la tabla?",
                options = listOf(
                    "Se duplican permanentemente en la base de datos",
                    "Solo se muestran multiplicados en el resultado, la tabla queda intacta",
                    "Da error porque SELECT no permite multiplicar",
                    "Se borra la columna original precio"
                ),
                correctIndex = 1,
                explanation = "SELECT es una operación de lectura: las expresiones aritméticas solo calculan valores temporales para la salida."
            ),
            QuizQuestion(
                question = "¿Qué hace la palabra clave AS en SELECT nombre AS cliente?",
                options = listOf(
                    "Cambia permanentemente el nombre de la columna en la tabla",
                    "Asigna un nombre temporal (alias) a la columna solo en el resultado",
                    "Filtra los clientes por nombre",
                    "Convierte el texto a mayúsculas"
                ),
                correctIndex = 1,
                explanation = "AS define un alias de presentación para hacer los resultados de tu consulta más claros."
            ),
            QuizQuestion(
                question = "Si pones un alias con espacios, por ejemplo 'precio final', ¿cómo debes escribirlo?",
                options = listOf(
                    "AS precio final",
                    "AS \"precio final\"",
                    "AS (precio final)",
                    "No se pueden usar espacios nunca"
                ),
                correctIndex = 1,
                explanation = "Los alias con espacios o caracteres especiales van entre comillas dobles, aunque en código profesional se suele preferir snake_case (precio_final)."
            )
        )
    ),
    SqlLesson(
        id = "l03_where",
        number = 3,
        level = SqlLevel.BEGINNER,
        title = "Filtrar datos con WHERE y operadores",
        summary = "Quédate solo con las filas que cumplen tus condiciones usando AND, OR, LIKE e IS NULL.",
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
                codeSnippet = "SELECT nombre, precio FROM productos\nWHERE precio BETWEEN 30 AND 150\n  AND nombre LIKE '%USB%';",
                tip = "Si mezclas AND y OR en un mismo WHERE, usa paréntesis (cond1 OR cond2) AND cond3 porque AND tiene prioridad sobre OR."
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
                title = "Clientes de Madrid o Barcelona",
                explanation = "IN evita escribir múltiples condiciones OR repetitivas.",
                query = "SELECT nombre, ciudad FROM clientes WHERE ciudad IN ('Madrid', 'Barcelona');"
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
        quizzes = listOf(
            QuizQuestion(
                question = "¿Cuál es la forma correcta de encontrar filas donde 'email' está vacío (NULL)?",
                options = listOf(
                    "WHERE email = NULL",
                    "WHERE email == ''",
                    "WHERE email IS NULL",
                    "WHERE email NOT EXISTS"
                ),
                correctIndex = 2,
                explanation = "Los valores NULL se comprueban exclusivamente con IS NULL o IS NOT NULL."
            ),
            QuizQuestion(
                question = "¿Qué busca el patrón LIKE 'Teclado%'?",
                options = listOf(
                    "Cualquier texto que contenga la palabra Teclado en el medio",
                    "Textos que empiecen exactamente por 'Teclado'",
                    "Textos que terminen por 'Teclado'",
                    "Solo el texto exacto 'Teclado%'"
                ),
                correctIndex = 1,
                explanation = "El comodín '%' representa cero o más caracteres; al final ('Teclado%') coincide con todo lo que empiece por 'Teclado'."
            ),
            QuizQuestion(
                question = "¿Por qué es buena idea usar paréntesis al mezclar AND y OR?",
                options = listOf(
                    "Porque AND se evalúa antes que OR y sin paréntesis la lógica puede cambiar",
                    "Porque SQL exige paréntesis en todo WHERE",
                    "Para que la consulta sea insensible a mayúsculas",
                    "Para evitar errores con números decimales"
                ),
                correctIndex = 0,
                explanation = "AND tiene mayor precedencia que OR; usar paréntesis garantiza que el motor agrupe las condiciones exactamente como tú quieres."
            )
        )
    ),
    SqlLesson(
        id = "l04_order_limit_distinct",
        number = 4,
        level = SqlLevel.BEGINNER,
        title = "ORDER BY, LIMIT, OFFSET y DISTINCT",
        summary = "Ordena resultados, pagina con OFFSET, toma el Top N y elimina duplicados.",
        analogy = "Después de filtrar resultados, quieres ordenarlos 'del más caro al más barato', ver los 3 primeros, saltar a la página 2 o saber en qué ciudades distintas tienes clientes.",
        estimatedMinutes = 6,
        xpReward = 70,
        sections = listOf(
            LessonSection(
                title = "Ordenar resultados con ORDER BY",
                body = "Por defecto una tabla no garantiza ningún orden. Con ORDER BY columna ASC ordenas ascendente (A-Z, menor a mayor) y con DESC descendente (Z-A, mayor a menor). Puedes ordenar por múltiples columnas en cascada.",
                codeSnippet = "SELECT nombre, precio FROM productos\nORDER BY precio DESC, nombre ASC;"
            ),
            LessonSection(
                title = "Paginación con LIMIT + OFFSET y DISTINCT",
                body = "LIMIT N recorta la salida a N filas. Si añades OFFSET M, saltas las primeras M filas (ideal para paginación: página 2 sería LIMIT 5 OFFSET 5). SELECT DISTINCT elimina combinaciones repetidas.",
                codeSnippet = "SELECT DISTINCT ciudad FROM clientes\nORDER BY ciudad ASC;",
                tip = "El orden lógico de escritura es siempre: SELECT -> FROM -> WHERE -> ORDER BY -> LIMIT -> OFFSET."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Ciudades únicas de clientes",
                explanation = "DISTINCT evita que 'Madrid' y 'Barcelona' aparezcan repetidas.",
                query = "SELECT DISTINCT ciudad FROM clientes ORDER BY ciudad ASC;"
            ),
            PracticalExample(
                title = "Página 2 de productos por precio",
                explanation = "Mostramos 3 productos saltando los 3 primeros más baratos.",
                query = "SELECT nombre, precio FROM productos ORDER BY precio ASC LIMIT 3 OFFSET 3;"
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
        quizzes = listOf(
            QuizQuestion(
                question = "¿En qué orden debes escribir las cláusulas en una consulta básica?",
                options = listOf(
                    "SELECT -> WHERE -> FROM -> ORDER BY -> LIMIT",
                    "FROM -> SELECT -> LIMIT -> WHERE -> ORDER BY",
                    "SELECT -> FROM -> WHERE -> ORDER BY -> LIMIT",
                    "SELECT -> FROM -> ORDER BY -> WHERE -> LIMIT"
                ),
                correctIndex = 2,
                explanation = "La sintaxis SQL sigue estrictamente: SELECT, FROM, WHERE, ORDER BY y al final LIMIT."
            ),
            QuizQuestion(
                question = "Si tienes 20 productos y quieres mostrar la página 3 con 5 productos por página, ¿qué usarías?",
                options = listOf(
                    "LIMIT 5 OFFSET 10",
                    "LIMIT 10 OFFSET 5",
                    "LIMIT 3 OFFSET 5",
                    "DISTINCT 5"
                ),
                correctIndex = 0,
                explanation = "Página 1 usa OFFSET 0, página 2 usa OFFSET 5 y página 3 salta los primeros 10 elementos (OFFSET 10) mostrando 5 (LIMIT 5)."
            ),
            QuizQuestion(
                question = "Si no especificas ASC ni DESC en ORDER BY precio, ¿qué orden usa SQL por defecto?",
                options = listOf(
                    "DESC (mayor a menor)",
                    "ASC (menor a mayor)",
                    "Orden aleatorio",
                    "Da error de sintaxis"
                ),
                correctIndex = 1,
                explanation = "ASC es el orden predeterminado cuando se omite la dirección en ORDER BY."
            )
        )
    ),
    SqlLesson(
        id = "l05_create_table_ddl",
        number = 5,
        level = SqlLevel.BEGINNER,
        title = "Crear tablas (CREATE TABLE) y restricciones",
        summary = "Aprende DDL: define columnas, tipos de datos y reglas como PRIMARY KEY, NOT NULL, UNIQUE y CHECK.",
        analogy = "Crear una tabla es diseñar el formulario maestro antes de llenarlo: decides qué campos son obligatorios, cuáles son números y cuáles no pueden repetirse jamás.",
        estimatedMinutes = 8,
        xpReward = 80,
        sections = listOf(
            LessonSection(
                title = "Tipos de datos y estructura DDL",
                body = "DDL (Data Definition Language) crea y modifica la estructura de la base de datos. Con CREATE TABLE defines el nombre de la tabla y cada columna junto a su tipo: INTEGER (enteros), REAL (decimales), TEXT (cadenas).",
                codeSnippet = "CREATE TABLE IF NOT EXISTS proveedores (\n  id INTEGER PRIMARY KEY,\n  nombre TEXT NOT NULL,\n  email TEXT UNIQUE\n);"
            ),
            LessonSection(
                title = "Restricciones que protegen tus datos",
                body = "• PRIMARY KEY: identificador único.\n• NOT NULL: prohíbe dejar la celda vacía.\n• UNIQUE: impide valores duplicados (ej. correo).\n• CHECK (condición): valida reglas de negocio (ej. CHECK (precio > 0)).\n• DEFAULT valor: asigna un valor inicial si no se indica uno.",
                codeSnippet = "CREATE TABLE IF NOT EXISTS cupones (\n  codigo TEXT PRIMARY KEY,\n  descuento INTEGER NOT NULL CHECK (descuento BETWEEN 1 AND 90),\n  activo INTEGER DEFAULT 1\n);",
                tip = "Añadir IF NOT EXISTS evita errores si el script de creación se ejecuta más de una vez."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Crear tabla de reseñas",
                explanation = "Creamos una tabla con validación CHECK para puntuaciones de 1 a 5.",
                query = "CREATE TABLE IF NOT EXISTS resenas (id INTEGER PRIMARY KEY, producto_id INTEGER NOT NULL, puntos INTEGER CHECK (puntos BETWEEN 1 AND 5), comentario TEXT);"
            ),
            PracticalExample(
                title = "Consultar las tablas existentes",
                explanation = "sqlite_master guarda el catálogo interno de tablas y vistas creadas.",
                query = "SELECT name, type FROM sqlite_master WHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%';"
            )
        ),
        exercise = SqlExercise(
            prompt = "Crea una tabla llamada 'sucursales' con tres columnas: 'id' (INTEGER PRIMARY KEY), 'ciudad' (TEXT NOT NULL) y 'telefono' (TEXT UNIQUE).",
            starterQuery = "CREATE TABLE sucursales (\n  id INTEGER PRIMARY KEY,\n  ___\n);",
            solutionQuery = "CREATE TABLE sucursales (id INTEGER PRIMARY KEY, ciudad TEXT NOT NULL, telefono TEXT UNIQUE);",
            hint = "Completa las columnas: ciudad TEXT NOT NULL, telefono TEXT UNIQUE",
            relevantTables = listOf("clientes"),
            isMutationExercise = true,
            verificationQuery = "SELECT name, type FROM sqlite_master WHERE type = 'table' AND name = 'sucursales';"
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué restricción usarías para asegurar que la columna 'precio' nunca acepte números negativos ni cero?",
                options = listOf(
                    "UNIQUE (precio)",
                    "CHECK (precio > 0)",
                    "PRIMARY KEY (precio)",
                    "DEFAULT 0"
                ),
                correctIndex = 1,
                explanation = "CHECK valida automáticamente una condición booleana antes de permitir cualquier INSERT o UPDATE."
            ),
            QuizQuestion(
                question = "¿Para qué sirve escribir CREATE TABLE IF NOT EXISTS?",
                options = listOf(
                    "Para borrar la tabla anterior si ya existía",
                    "Para crear la tabla solo si aún no existe, evitando errores",
                    "Para copiar datos de otra tabla",
                    "Para crear una tabla temporal que se borra al instante"
                ),
                correctIndex = 1,
                explanation = "IF NOT EXISTS hace que la sentencia sea idempotente: no falla si la tabla ya había sido creada."
            ),
            QuizQuestion(
                question = "¿Cuál es la diferencia entre NOT NULL y UNIQUE?",
                options = listOf(
                    "NOT NULL impide celdas vacías; UNIQUE impide valores repetidos entre filas",
                    "Ambos significan exactamente lo mismo",
                    "UNIQUE solo funciona en números enteros",
                    "NOT NULL convierte los ceros en texto"
                ),
                correctIndex = 0,
                explanation = "Una columna UNIQUE podría aceptar NULL salvo que también lleve NOT NULL; son dos reglas complementarias."
            )
        )
    )
)
