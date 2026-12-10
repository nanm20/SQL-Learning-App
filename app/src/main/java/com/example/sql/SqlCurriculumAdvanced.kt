package com.example.sql

val advancedLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l09_inner_join",
        number = 9,
        level = SqlLevel.ADVANCED,
        title = "Claves foráneas e INNER JOIN",
        summary = "Conecta tablas relacionadas usando claves primarias y foráneas para consultar datos completos.",
        analogy = "Si 'pedidos' solo guarda el número cliente_id = 1, no sabes quién compró hasta buscar el id = 1 en la libreta de 'clientes'. INNER JOIN hace esa búsqueda automática por ti y une ambas fichas.",
        estimatedMinutes = 9,
        xpReward = 110,
        sections = listOf(
            LessonSection(
                title = "¿Por qué dividir los datos en varias tablas?",
                body = "Guardar la dirección y el correo de 'Ana García' en cada uno de sus 50 pedidos desperdiciaría espacio y causaría inconsistencias si cambia de correo. Por eso 'pedidos' solo guarda 'cliente_id' (Clave Foránea) apuntando al 'id' (Clave Primaria) de 'clientes'.",
                tip = "Usa alias cortos de una letra después de cada tabla (como 'p' para productos y 'c' para categorias) para escribir consultas limpias."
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
        quiz = QuizQuestion(
            question = "¿Qué hace la cláusula ON dentro de un INNER JOIN?",
            options = listOf(
                "Activa la base de datos antes de consultar",
                "Define qué columnas coinciden para emparejar las filas de ambas tablas",
                "Ordena los resultados alfabéticamente",
                "Limita la consulta a las primeras 10 filas"
            ),
            correctIndex = 1,
            explanation = "ON indica la condición de unión (normalmente clave_foranea = clave_primaria) para saber qué fila de la tabla A corresponde con qué fila de la tabla B."
        )
    ),
    SqlLesson(
        id = "l10_left_join",
        number = 10,
        level = SqlLevel.ADVANCED,
        title = "LEFT JOIN y detección de registros sin actividad",
        summary = "Conserva todas las filas de la tabla principal aunque no tengan coincidencias y detecta ausencias.",
        analogy = "Quieres pasar lista a TODOS los estudiantes de la clase y anotar cuántas tareas entregó cada uno. Incluso si un estudiante entregó 0 tareas, debe aparecer en la lista.",
        estimatedMinutes = 9,
        xpReward = 120,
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
        quiz = QuizQuestion(
            question = "Si haces SELECT c.nombre, COUNT(*) FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, qué número aparece para un cliente sin pedidos?",
            options = listOf(
                "0",
                "1 (porque COUNT(*) cuenta la fila con columnas NULL)",
                "NULL",
                "El cliente no aparece"
            ),
            correctIndex = 1,
            explanation = "COUNT(*) cuenta filas completas aunque p.id sea NULL. Para contar solo pedidos reales usa COUNT(p.id), que sí da 0."
        )
    ),
    SqlLesson(
        id = "l11_multi_self_join",
        number = 11,
        level = SqlLevel.ADVANCED,
        title = "Múltiples JOINs y SELF JOIN",
        summary = "Encadena 3 o más tablas en una consulta y une una tabla consigo misma para jerarquías.",
        analogy = "En una empresa, tanto los empleados como sus jefes están en la misma tabla 'empleados'. Un SELF JOIN simplemente pone la tabla dos veces frente a frente: una vez con el sombrero de 'empleado' y otra con el de 'jefe'.",
        estimatedMinutes = 10,
        xpReward = 120,
        sections = listOf(
            LessonSection(
                title = "Encadenar varios JOIN",
                body = "Puedes unir tantas tablas como necesites agregando un JOIN detrás de otro: por ejemplo clientes -> pedidos -> detalle_pedidos -> productos.",
                codeSnippet = "SELECT c.nombre AS cliente, pr.nombre AS producto, dp.cantidad\nFROM clientes c\nJOIN pedidos pe ON c.id = pe.cliente_id\nJOIN detalle_pedidos dp ON pe.id = dp.pedido_id\nJOIN productos pr ON dp.producto_id = pr.id;"
            ),
            LessonSection(
                title = "SELF JOIN para árboles y jerarquías",
                body = "Para mostrar el nombre del jefe de cada empleado, unimos 'empleados e' con 'empleados j' mediante e.jefe_id = j.id. Usamos LEFT JOIN para que los directores sin jefe (jefe_id IS NULL) también salgan.",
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
        quiz = QuizQuestion(
            question = "¿Por qué en un SELF JOIN es obligatorio usar alias de tabla distintos (como e y j)?",
            options = listOf(
                "Porque SQL no permite unir una tabla si su nombre supera 5 letras",
                "Para distinguir las columnas de la copia 'empleado' de las de la copia 'jefe'",
                "Porque hace que la consulta sea el doble de rápida",
                "Solo es obligatorio en PostgreSQL, no en SQLite"
            ),
            correctIndex = 1,
            explanation = "Al aparecer la misma tabla dos veces en FROM/JOIN, SQL necesita alias diferentes para saber a cuál instancia pertenece cada columna."
        )
    ),
    SqlLesson(
        id = "l12_subqueries",
        number = 12,
        level = SqlLevel.ADVANCED,
        title = "Subconsultas y operador EXISTS",
        summary = "Anida consultas dentro de otras para comparar contra cálculos dinámicos y verificar existencia.",
        analogy = "Es hacer una pregunta en dos pasos: primero averiguas '¿cuál es el precio promedio?' y automáticamente usas ese número para preguntar '¿qué productos cuestan más que ese promedio?'",
        estimatedMinutes = 9,
        xpReward = 130,
        sections = listOf(
            LessonSection(
                title = "Subconsultas en WHERE",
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
        quiz = QuizQuestion(
            question = "¿Qué ventaja importante tiene NOT EXISTS frente a NOT IN?",
            options = listOf(
                "NOT EXISTS no falla ni devuelve resultados vacíos si la subconsulta contiene algún valor NULL",
                "NOT IN solo funciona con números enteros",
                "NOT EXISTS ordena automáticamente los resultados",
                "No existe ninguna diferencia entre ambos"
            ),
            correctIndex = 0,
            explanation = "Si una subconsulta con NOT IN devuelve un solo NULL, toda la expresión se vuelve desconocida y devuelve 0 filas. NOT EXISTS es inmune a ese problema."
        )
    )
)
