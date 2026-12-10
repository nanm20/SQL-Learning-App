package com.example.sql

val advancedLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l11_inner_join",
        number = 11,
        level = SqlLevel.ADVANCED,
        title = "Claves foráneas e INNER JOIN",
        summary = "Conecta tablas relacionadas usando claves primarias y foráneas para consultar datos completos.",
        analogy = "Si 'pedidos' solo guarda cliente_id = 1, no sabes quién compró hasta buscar el id = 1 en 'clientes'. INNER JOIN hace esa búsqueda automática por ti y une ambas fichas.",
        estimatedMinutes = 9,
        xpReward = 110,
        diagramType = SqlDiagramType.JOIN_VENN_INTERACTIVE,
        sections = listOf(
            LessonSection(
                title = "¿Por qué dividir los datos en varias tablas?",
                body = "Guardar el correo y ciudad de 'Ana García' en cada uno de sus 50 pedidos duplicaría información y causaría inconsistencias si cambia de correo. Por eso 'pedidos' guarda 'cliente_id' (Clave Foránea) apuntando al 'id' (Clave Primaria) de 'clientes'.",
                tip = "Usa alias cortos después de cada tabla (como 'p' para productos y 'c' para categorias) para escribir consultas limpias."
            ),
            LessonSection(
                title = "Cómo funciona INNER JOIN",
                body = "INNER JOIN combina filas de dos tablas únicamente cuando encuentran coincidencia en la condición ON. Si un cliente no tiene pedidos, no aparece en un INNER JOIN entre clientes y pedidos.",
                codeSnippet = "SELECT p.nombre AS producto, c.nombre AS categoria, p.precio\nFROM productos p\nINNER JOIN categorias c ON p.categoria_id = c.id;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Productos con el nombre de su categoría",
                explanation = "Cruzamos productos.categoria_id con categorias.id usando alias p y c.",
                query = "SELECT p.nombre AS producto, c.nombre AS categoria, p.precio FROM productos p INNER JOIN categorias c ON p.categoria_id = c.id;"
            ),
            PracticalExample(
                title = "Empleados y su departamento",
                explanation = "Obtenemos el nombre del área junto al salario de cada empleado.",
                query = "SELECT e.nombre AS empleado, d.nombre AS departamento, e.salario FROM empleados e INNER JOIN departamentos d ON e.departamento_id = d.id;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Une 'pedidos' y 'clientes' para mostrar el 'id' del pedido (con alias pedido_id), el 'nombre' del cliente (con alias cliente) y el 'total' del pedido.",
            starterQuery = "SELECT pe.id AS pedido_id, cl.nombre AS cliente, pe.total\nFROM pedidos pe\nINNER JOIN clientes cl ON ___;",
            solutionQuery = "SELECT pe.id AS pedido_id, cl.nombre AS cliente, pe.total FROM pedidos pe INNER JOIN clientes cl ON pe.cliente_id = cl.id;",
            hint = "Relaciona la clave foránea con la clave primaria: pe.cliente_id = cl.id.",
            relevantTables = listOf("pedidos", "clientes")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué hace la cláusula ON dentro de un INNER JOIN?",
                options = listOf(
                    "Activa la base de datos antes de consultar",
                    "Define qué columnas coinciden para emparejar las filas de ambas tablas",
                    "Ordena los resultados alfabéticamente",
                    "Limita la consulta a las primeras 10 filas"
                ),
                correctIndex = 1,
                explanation = "ON indica la condición de unión (normalmente clave_foranea = clave_primaria)."
            ),
            QuizQuestion(
                question = "Si ambas tablas tienen una columna llamada 'nombre' y escribes SELECT nombre FROM productos p JOIN categorias c ..., ¿qué ocurre?",
                options = listOf(
                    "Elige la primera automáticamente",
                    "Error de columna ambigua: debes escribir p.nombre o c.nombre",
                    "Concatena ambos nombres",
                    "Ignora la segunda tabla"
                ),
                correctIndex = 1,
                explanation = "Siempre califica las columnas compartidas con el alias de su tabla (p.nombre, c.nombre) para evitar ambigüedad."
            ),
            QuizQuestion(
                question = "¿Por qué una Clave Foránea mejora la calidad de los datos?",
                options = listOf(
                    "Evita duplicar datos repetidos y mantiene la coherencia en un único lugar",
                    "Hace que las tablas no necesiten ID",
                    "Permite guardar imágenes dentro de textos",
                    "Borra las filas viejas cada mes"
                ),
                correctIndex = 0,
                explanation = "La normalización evita redundancia: si un cliente actualiza su email, solo se cambia en una fila de 'clientes'."
            )
        )
    ),
    SqlLesson(
        id = "l12_left_join",
        number = 12,
        level = SqlLevel.ADVANCED,
        title = "LEFT JOIN y detección de registros sin actividad",
        summary = "Conserva todas las filas de la tabla principal aunque no tengan coincidencias y detecta ausencias.",
        analogy = "Quieres pasar lista a TODOS los estudiantes y anotar cuántas tareas entregó cada uno. Incluso si un estudiante entregó 0 tareas, debe aparecer en la lista.",
        estimatedMinutes = 9,
        xpReward = 120,
        diagramType = SqlDiagramType.JOIN_VENN_INTERACTIVE,
        sections = listOf(
            LessonSection(
                title = "INNER JOIN vs LEFT JOIN",
                body = "INNER JOIN descarta filas sin pareja. En cambio, LEFT JOIN mantiene TODAS las filas de la tabla izquierda (la del FROM). Si no hay pareja en la tabla derecha, SQL rellena esas columnas derechas con NULL.",
                codeSnippet = "SELECT c.nombre, COUNT(p.id) AS total_pedidos\nFROM clientes c\nLEFT JOIN pedidos p ON c.id = p.cliente_id\nGROUP BY c.id, c.nombre;"
            ),
            LessonSection(
                title = "El patrón maestro: LEFT JOIN + IS NULL",
                body = "¿Cómo saber qué clientes NUNCA han comprado nada o qué productos nunca se vendieron? Haces un LEFT JOIN y filtras con WHERE tabla_derecha.id IS NULL.",
                codeSnippet = "SELECT p.nombre\nFROM productos p\nLEFT JOIN detalle_pedidos dp ON p.id = dp.producto_id\nWHERE dp.id IS NULL;",
                tip = "Usa COUNT(p.id) en lugar de COUNT(*) al contar tras un LEFT JOIN; así los clientes sin pedidos marcan 0 en lugar de 1."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Pedidos por cada cliente (incluyendo 0)",
                explanation = "Observa cómo Lucía Herrera y Diego Castro aparecen con 0 pedidos.",
                query = "SELECT c.nombre, COUNT(p.id) AS num_pedidos FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, c.nombre ORDER BY num_pedidos DESC;"
            ),
            PracticalExample(
                title = "Productos nunca vendidos",
                explanation = "Detectamos artículos que jamás aparecieron en detalle_pedidos.",
                query = "SELECT pr.id, pr.nombre FROM productos pr LEFT JOIN detalle_pedidos dp ON pr.id = dp.producto_id WHERE dp.id IS NULL;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Encuentra el 'nombre' de los clientes que nunca han realizado ningún pedido, usando LEFT JOIN entre 'clientes' y 'pedidos'.",
            starterQuery = "SELECT c.nombre\nFROM clientes c\nLEFT JOIN pedidos p ON c.id = p.cliente_id\nWHERE ___;",
            solutionQuery = "SELECT c.nombre FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id WHERE p.id IS NULL;",
            hint = "Si el cliente no tiene pedidos, las columnas de 'p' valen NULL. Filtra con WHERE p.id IS NULL.",
            relevantTables = listOf("clientes", "pedidos")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "Si haces SELECT c.nombre, COUNT(*) FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, ¿qué número aparece para un cliente sin pedidos?",
                options = listOf(
                    "0",
                    "1 (porque COUNT(*) cuenta la fila con columnas NULL)",
                    "NULL",
                    "El cliente no aparece"
                ),
                correctIndex = 1,
                explanation = "COUNT(*) cuenta filas completas aunque p.id sea NULL. Para contar solo pedidos reales usa COUNT(p.id), que sí da 0."
            ),
            QuizQuestion(
                question = "Si pones una condición sobre la tabla derecha en el WHERE (ej. WHERE p.estado = 'Completado') tras un LEFT JOIN, ¿qué pasa con las filas sin pareja?",
                options = listOf(
                    "Se mantienen con NULL",
                    "Se eliminan y el LEFT JOIN se comporta en la práctica como un INNER JOIN",
                    "Se duplican",
                    "Cambia el estado a 'Completado'"
                ),
                correctIndex = 1,
                explanation = "Como p.estado vale NULL para filas sin pedido, NULL = 'Completado' es falso y se descartan. Por eso los filtros de la tabla derecha en LEFT JOIN suelen ir dentro del ON."
            ),
            QuizQuestion(
                question = "¿Qué patrón SQL es clásico para encontrar registros 'huérfanos' o sin actividad?",
                options = listOf(
                    "INNER JOIN ... WHERE id = 0",
                    "LEFT JOIN ... WHERE tabla_derecha.id IS NULL",
                    "CROSS JOIN ... LIMIT 1",
                    "GROUP BY ... HAVING 0"
                ),
                correctIndex = 1,
                explanation = "LEFT JOIN conserva todas las filas izquierdas y WHERE tabla_derecha.id IS NULL selecciona solo las que no encontraron pareja."
            )
        )
    ),
    SqlLesson(
        id = "l13_multi_self_join",
        number = 13,
        level = SqlLevel.ADVANCED,
        title = "Múltiples JOINs, CROSS JOIN y SELF JOIN",
        summary = "Encadena 3 o más tablas en una consulta y une una tabla consigo misma para jerarquías.",
        analogy = "En una empresa, tanto los empleados como sus jefes están en 'empleados'. Un SELF JOIN pone la tabla frente a un espejo: una copia hace de 'empleado' y la otra de 'jefe'.",
        estimatedMinutes = 10,
        xpReward = 120,
        sections = listOf(
            LessonSection(
                title = "Encadenar varios JOIN",
                body = "Puedes unir tantas tablas como necesites agregando un JOIN detrás de otro: por ejemplo clientes -> pedidos -> detalle_pedidos -> productos.",
                codeSnippet = "SELECT c.nombre AS cliente, pr.nombre AS producto, dp.cantidad\nFROM clientes c\nJOIN pedidos pe ON c.id = pe.cliente_id\nJOIN detalle_pedidos dp ON pe.id = dp.pedido_id\nJOIN productos pr ON dp.producto_id = pr.id;"
            ),
            LessonSection(
                title = "SELF JOIN y CROSS JOIN",
                body = "En un SELF JOIN unimos 'empleados e' con 'empleados j' mediante e.jefe_id = j.id. Usamos LEFT JOIN para que los directores sin jefe también aparezcan. Por otro lado, CROSS JOIN genera todas las combinaciones posibles entre dos tablas.",
                codeSnippet = "SELECT e.nombre AS empleado,\n       COALESCE(j.nombre, 'Dirección') AS jefe\nFROM empleados e\nLEFT JOIN empleados j ON e.jefe_id = j.id;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Organigrama de empleados y jefes",
                explanation = "Usamos SELF JOIN con alias 'e' (empleado) y 'j' (jefe).",
                query = "SELECT e.nombre AS empleado, COALESCE(j.nombre, 'Sin jefe') AS jefe FROM empleados e LEFT JOIN empleados j ON e.jefe_id = j.id;"
            ),
            PracticalExample(
                title = "Qué compró cada cliente",
                explanation = "Cadena de 4 tablas unidas en una sola consulta legible.",
                query = "SELECT c.nombre AS cliente, pr.nombre AS producto, dp.cantidad FROM clientes c JOIN pedidos p ON c.id = p.cliente_id JOIN detalle_pedidos dp ON p.id = dp.pedido_id JOIN productos pr ON dp.producto_id = pr.id LIMIT 8;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Calcula cuántas unidades se han vendido de cada producto que sí tuvo ventas: muestra el 'nombre' del producto (alias producto) y la suma de cantidades (SUM(dp.cantidad) AS unidades), ordenados de mayor a menor 'unidades'.",
            starterQuery = "SELECT p.nombre AS producto, SUM(dp.cantidad) AS unidades\nFROM productos p\nINNER JOIN detalle_pedidos dp ON ___\nGROUP BY p.id, p.nombre\nORDER BY ___;",
            solutionQuery = "SELECT p.nombre AS producto, SUM(dp.cantidad) AS unidades FROM productos p INNER JOIN detalle_pedidos dp ON p.id = dp.producto_id GROUP BY p.id, p.nombre ORDER BY unidades DESC;",
            hint = "Une p.id = dp.producto_id y ordena por unidades DESC.",
            relevantTables = listOf("productos", "detalle_pedidos"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Por qué en un SELF JOIN es obligatorio usar alias de tabla distintos (como e y j)?",
                options = listOf(
                    "Porque SQL no permite unir una tabla si su nombre supera 5 letras",
                    "Para distinguir las columnas de la copia 'empleado' de las de la copia 'jefe'",
                    "Porque hace que la consulta sea el doble de rápida",
                    "Solo es obligatorio en PostgreSQL"
                ),
                correctIndex = 1,
                explanation = "Al aparecer la misma tabla dos veces, SQL necesita alias distintos para saber a cuál instancia pertenece cada columna."
            ),
            QuizQuestion(
                question = "Si una tabla de 4 departamentos se combina mediante CROSS JOIN con una tabla de 3 turnos, ¿cuántas filas devuelve?",
                options = listOf("7", "4", "12", "3"),
                correctIndex = 2,
                explanation = "CROSS JOIN realiza el producto cartesiano: 4 x 3 = 12 combinaciones posibles."
            ),
            QuizQuestion(
                question = "Al unir 4 tablas en cadena (A -> B -> C -> D), ¿qué conviene usar en GROUP BY si muestras el nombre del producto?",
                options = listOf(
                    "Agrupar solo por p.id, p.nombre para evitar mezclar productos distintos con igual nombre",
                    "No usar GROUP BY nunca con JOIN",
                    "Usar LIMIT 1",
                    "Agrupar por el total"
                ),
                correctIndex = 0,
                explanation = "Incluir la clave primaria p.id junto a p.nombre en GROUP BY es una buena práctica que garantiza unicidad."
            )
        )
    ),
    SqlLesson(
        id = "l14_subqueries",
        number = 14,
        level = SqlLevel.ADVANCED,
        title = "Subconsultas y operador EXISTS",
        summary = "Anida consultas dentro de otras para comparar contra cálculos dinámicos y verificar existencia.",
        analogy = "Es hacer una pregunta en dos pasos: primero averiguas '¿cuál es el precio promedio?' y automáticamente usas ese número para preguntar '¿qué productos cuestan más que ese promedio?'",
        estimatedMinutes = 9,
        xpReward = 130,
        sections = listOf(
            LessonSection(
                title = "Subconsultas escalares en WHERE y SELECT",
                body = "Una subconsulta es un SELECT entre paréntesis dentro de otra consulta. Si devuelve un solo número (escalar), puedes usar =, > o <. Si devuelve una lista de IDs, puedes usar IN.",
                codeSnippet = "SELECT nombre, precio\nFROM productos\nWHERE precio > (SELECT AVG(precio) FROM productos);"
            ),
            LessonSection(
                title = "EXISTS vs IN",
                body = "EXISTS comprueba simplemente si la subconsulta correlacionada devuelve al menos una fila (verdadero/falso), deteniéndose en la primera coincidencia. Además, NOT EXISTS no sufre trampas con valores NULL como sí ocurre con NOT IN.",
                codeSnippet = "SELECT c.nombre\nFROM clientes c\nWHERE EXISTS (\n  SELECT 1 FROM pedidos p\n  WHERE p.cliente_id = c.id AND p.total > 300\n);",
                tip = "Usa SELECT 1 dentro de EXISTS: como solo importa si existe fila o no, no hace falta traer columnas."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Productos por encima del precio promedio",
                explanation = "La subconsulta calcula el promedio automáticamente sin escribir un número fijo.",
                query = "SELECT nombre, precio FROM productos WHERE precio > (SELECT AVG(precio) FROM productos) ORDER BY precio DESC;"
            ),
            PracticalExample(
                title = "Clientes con compras grandes (> 300)",
                explanation = "EXISTS comprueba si el cliente tiene al menos un pedido superior a 300.",
                query = "SELECT c.nombre, c.ciudad FROM clientes c WHERE EXISTS (SELECT 1 FROM pedidos p WHERE p.cliente_id = c.id AND p.total > 300);"
            )
        ),
        exercise = SqlExercise(
            prompt = "Obtén el 'nombre' y el 'salario' de todos los empleados que ganan más que el salario promedio de toda la empresa, ordenados de mayor a menor salario.",
            starterQuery = "SELECT nombre, salario\nFROM empleados\nWHERE salario > (___)\nORDER BY salario DESC;",
            solutionQuery = "SELECT nombre, salario FROM empleados WHERE salario > (SELECT AVG(salario) FROM empleados) ORDER BY salario DESC;",
            hint = "Dentro de los paréntesis escribe: SELECT AVG(salario) FROM empleados",
            relevantTables = listOf("empleados"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué ventaja importante tiene NOT EXISTS frente a NOT IN?",
                options = listOf(
                    "NOT EXISTS no devuelve resultados vacíos inesperados si la subconsulta contiene algún NULL",
                    "NOT IN solo funciona con números enteros",
                    "NOT EXISTS ordena automáticamente los resultados",
                    "No existe diferencia"
                ),
                correctIndex = 0,
                explanation = "Si una subconsulta con NOT IN devuelve un solo NULL, toda la condición resulta desconocida y devuelve 0 filas. NOT EXISTS es inmune a ello."
            ),
            QuizQuestion(
                question = "¿Qué ocurre si usas WHERE salario = (SELECT salario FROM empleados) y la subconsulta devuelve 9 filas?",
                options = listOf(
                    "Compara contra la primera fila",
                    "Falla porque el operador '=' espera un único valor escalar; para listas se usa IN",
                    "Suma todos los salarios",
                    "Devuelve toda la tabla"
                ),
                correctIndex = 1,
                explanation = "Los operadores =, > y < requieren subconsultas escalares (1 fila, 1 columna). Para múltiples valores usa IN."
            ),
            QuizQuestion(
                question = "¿Qué significa 'subconsulta correlacionada'?",
                options = listOf(
                    "Una consulta escrita en otro idioma",
                    "Una subconsulta interna que hace referencia a una columna de la consulta externa (ej. p.cliente_id = c.id)",
                    "Una consulta con más de 3 JOINs",
                    "Una tabla guardada en caché"
                ),
                correctIndex = 1,
                explanation = "En una subconsulta correlacionada, la subconsulta depende de los valores de cada fila evaluada en la consulta exterior."
            )
        )
    ),
    SqlLesson(
        id = "l15_views_derived",
        number = 15,
        level = SqlLevel.ADVANCED,
        title = "Vistas (CREATE VIEW) y tablas derivadas",
        summary = "Encapsula consultas complejas como si fueran tablas reutilizables para simplificar reportes.",
        analogy = "Una Vista es como un acceso directo inteligente: en lugar de reescribir un JOIN de 4 tablas cada mañana, guardas la consulta bajo el nombre 'vista_ventas' y la consultas con un simple SELECT.",
        estimatedMinutes = 8,
        xpReward = 130,
        sections = listOf(
            LessonSection(
                title = "Tablas derivadas en FROM",
                body = "Puedes colocar un SELECT entre paréntesis dentro del FROM (con un alias obligatorio) y tratar su salida como una tabla al vuelo.",
                codeSnippet = "SELECT ciudad, total_clientes\nFROM (\n  SELECT ciudad, COUNT(*) AS total_clientes\n  FROM clientes\n  GROUP BY ciudad\n) resumen\nWHERE total_clientes >= 2;"
            ),
            LessonSection(
                title = "Crear Vistas reutilizables con CREATE VIEW",
                body = "Una Vista guarda la definición de una consulta en el diccionario de la base de datos. Cada vez que consultas la vista, ejecuta la consulta subyacente mostrando siempre los datos actualizados en vivo.",
                codeSnippet = "CREATE VIEW IF NOT EXISTS vista_catalogo AS\nSELECT p.id, p.nombre AS producto, c.nombre AS categoria, p.precio\nFROM productos p\nJOIN categorias c ON p.categoria_id = c.id;",
                tip = "Las vistas también sirven para seguridad: puedes dar acceso a una vista sin exponer columnas sensibles como salarios o correos."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Crear una vista y consultarla",
                explanation = "Definimos vista_catalogo y luego leemos los productos ordenados.",
                query = "CREATE VIEW IF NOT EXISTS vista_catalogo AS SELECT p.id, p.nombre AS producto, c.nombre AS categoria, p.precio FROM productos p JOIN categorias c ON p.categoria_id = c.id; SELECT * FROM vista_catalogo WHERE precio > 100;"
            ),
            PracticalExample(
                title = "Tabla derivada en FROM",
                explanation = "Filtramos departamentos según su masa salarial calculada.",
                query = "SELECT departamento_id, masa_salarial FROM (SELECT departamento_id, SUM(salario) AS masa_salarial FROM empleados GROUP BY departamento_id) d WHERE masa_salarial > 10000;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Crea una vista llamada 'vista_pedidos_clientes' que devuelva el 'id' del pedido (alias pedido_id), el 'nombre' del cliente (alias cliente) y el 'total' del pedido uniendo pedidos y clientes.",
            starterQuery = "CREATE VIEW vista_pedidos_clientes AS\nSELECT p.id AS pedido_id, c.nombre AS cliente, p.total\nFROM pedidos p\nJOIN clientes c ON ___;",
            solutionQuery = "CREATE VIEW vista_pedidos_clientes AS SELECT p.id AS pedido_id, c.nombre AS cliente, p.total FROM pedidos p JOIN clientes c ON p.cliente_id = c.id;",
            hint = "Completa la condición de unión: p.cliente_id = c.id.",
            relevantTables = listOf("pedidos", "clientes"),
            isMutationExercise = true,
            verificationQuery = "SELECT pedido_id, cliente, total FROM vista_pedidos_clientes ORDER BY pedido_id ASC;"
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Almacena una Vista estándar una copia física duplicada de las filas?",
                options = listOf(
                    "Sí, ocupa el doble de espacio en disco",
                    "No, solo guarda la definición SQL y lee los datos actualizados en tiempo real",
                    "Solo durante 10 minutos",
                    "Sí, pero solo las primeras 100 filas"
                ),
                correctIndex = 1,
                explanation = "Una vista normal es virtual: si actualizas la tabla base, la vista refleja los cambios inmediatamente."
            ),
            QuizQuestion(
                question = "¿Qué es obligatorio ponerle a una tabla derivada (subconsulta en el FROM)?",
                options = listOf(
                    "Un índice",
                    "Un alias (por ejemplo ) resumen)",
                    "Un LIMIT 10",
                    "Una transacción BEGIN"
                ),
                correctIndex = 1,
                explanation = "La consulta exterior necesita un alias para poder referenciar esa subconsulta como si fuese una tabla."
            ),
            QuizQuestion(
                question = "¿Qué ventaja de seguridad ofrecen las vistas en una empresa?",
                options = listOf(
                    "Aceleran el Wi-Fi",
                    "Permiten exponer solo columnas no sensibles ocultando datos privados como salarios o emails",
                    "Desactivan las claves primarias",
                    "Convierten todo a texto"
                ),
                correctIndex = 1,
                explanation = "Puedes otorgar permisos de lectura solo sobre una vista filtrada sin dar acceso directo a la tabla completa."
            )
        )
    )
)
