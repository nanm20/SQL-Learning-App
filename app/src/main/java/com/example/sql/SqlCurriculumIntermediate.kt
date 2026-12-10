package com.example.sql

val intermediateLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l06_aggregates",
        number = 6,
        level = SqlLevel.INTERMEDIATE,
        title = "Funciones de agregación: COUNT, SUM, AVG",
        summary = "Resume cientos de filas en métricas clave como totales, promedios, mínimos y máximos.",
        analogy = "En vez de leer una lista con las notas de 30 alumnos una por una, le preguntas al profesor: '¿Cuántos alumnos hay, cuál es la nota promedio y cuál fue la más alta?'",
        estimatedMinutes = 7,
        xpReward = 80,
        sections = listOf(
            LessonSection(
                title = "Las 5 funciones esenciales",
                body = "Las funciones de agregación colapsan múltiples filas en un solo valor resumen:\n• COUNT(*): cuenta cuántas filas hay.\n• SUM(col): suma los valores numéricos.\n• AVG(col): calcula el promedio.\n• MIN(col) y MAX(col): devuelven el menor y mayor valor.",
                codeSnippet = "SELECT COUNT(*) AS total_productos,\n       ROUND(AVG(precio), 2) AS precio_medio,\n       MAX(precio) AS mas_caro\nFROM productos;"
            ),
            LessonSection(
                title = "COUNT(*) vs COUNT(columna) y COUNT(DISTINCT ...)",
                body = "COUNT(*) cuenta todas las filas aunque tengan campos vacíos. COUNT(email) ignora los valores NULL. Y COUNT(DISTINCT ciudad) cuenta cuántos valores únicos distintos existen.",
                codeSnippet = "SELECT COUNT(*) AS clientes_totales,\n       COUNT(email) AS con_email,\n       COUNT(DISTINCT ciudad) AS ciudades_distintas\nFROM clientes;",
                tip = "Usa ROUND(AVG(col), 2) para redondear promedios a 2 decimales y presentar reportes limpios."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Resumen del catálogo",
                explanation = "Calculamos cantidad, precio mínimo, máximo y promedio en una sola consulta.",
                query = "SELECT COUNT(*) AS productos, MIN(precio) AS minimo, MAX(precio) AS maximo, ROUND(AVG(precio), 2) AS promedio FROM productos;"
            ),
            PracticalExample(
                title = "Contar clientes con email y ciudades únicas",
                explanation = "Observa cómo COUNT(email) devuelve 7 aunque haya 8 clientes (uno tiene NULL).",
                query = "SELECT COUNT(*) AS total_filas, COUNT(email) AS con_email, COUNT(DISTINCT ciudad) AS ciudades FROM clientes;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Calcula la suma total de la columna 'total' de todos los pedidos en la tabla 'pedidos', y dale el alias 'ingresos_totales'.",
            starterQuery = "SELECT ___(total) AS ingresos_totales\nFROM pedidos;",
            solutionQuery = "SELECT SUM(total) AS ingresos_totales FROM pedidos;",
            hint = "Usa la función SUM(total) con el alias AS ingresos_totales.",
            relevantTables = listOf("pedidos")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "En una tabla de 8 clientes donde 1 cliente tiene email = NULL, ¿qué devuelve SELECT COUNT(email) FROM clientes?",
                options = listOf("8", "7", "1", "Error por valor nulo"),
                correctIndex = 1,
                explanation = "COUNT(columna) ignora automáticamente los valores NULL, contando solo los 7 clientes que sí tienen email."
            ),
            QuizQuestion(
                question = "¿Cómo contarías cuántas ciudades distintas aparecen en la tabla clientes?",
                options = listOf(
                    "SELECT COUNT(ciudad) FROM clientes;",
                    "SELECT COUNT(DISTINCT ciudad) FROM clientes;",
                    "SELECT SUM(ciudad) FROM clientes;",
                    "SELECT DISTINCT COUNT(*) FROM clientes;"
                ),
                correctIndex = 1,
                explanation = "DISTINCT dentro de COUNT(DISTINCT columna) elimina repetidos antes de contar."
            ),
            QuizQuestion(
                question = "¿Qué hace AVG(precio) si una fila tuviera precio = NULL?",
                options = listOf(
                    "Trata el NULL como 0 y baja el promedio",
                    "Ignora el NULL y promedia solo entre las filas que sí tienen valor",
                    "Devuelve NULL siempre",
                    "Lanza excepción"
                ),
                correctIndex = 1,
                explanation = "Todas las funciones de agregación estándar (SUM, AVG, MIN, MAX, COUNT(col)) ignoran los valores NULL."
            )
        )
    ),
    SqlLesson(
        id = "l07_group_by_having",
        number = 7,
        level = SqlLevel.INTERMEDIATE,
        title = "GROUP BY, HAVING y orden de ejecución",
        summary = "Divide una tabla en grupos, filtra los grupos resultantes y comprende cómo piensa el motor SQL.",
        analogy = "Imagina separar cartas en montones por palo (corazones, picas, tréboles) para contar cuántas hay en cada montón, y luego quedarte solo con los montones que tienen más de 3 cartas.",
        estimatedMinutes = 9,
        xpReward = 90,
        diagramType = SqlDiagramType.EXECUTION_ORDER,
        sections = listOf(
            LessonSection(
                title = "Cómo funciona GROUP BY",
                body = "GROUP BY agrupa filas que comparten un mismo valor (por ejemplo, la misma ciudad o el mismo departamento_id) y aplica una función como COUNT() o SUM() a cada grupo por separado.",
                codeSnippet = "SELECT ciudad, COUNT(*) AS num_clientes\nFROM clientes\nGROUP BY ciudad;",
                warning = "Regla de oro: toda columna que pongas en SELECT sin una función de agregación debe aparecer también en GROUP BY."
            ),
            LessonSection(
                title = "WHERE vs HAVING: la duda más común",
                body = "WHERE filtra filas INDIVIDUALES ANTES de agrupar. HAVING filtra GRUPOS DESPUÉS de haberlos calculado. Por eso condiciones como COUNT(*) >= 2 siempre van en HAVING, nunca en WHERE.",
                codeSnippet = "SELECT ciudad, COUNT(*) AS num_clientes\nFROM clientes\nGROUP BY ciudad\nHAVING COUNT(*) >= 2;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Gasto total por estado de pedido",
                explanation = "Agrupamos pedidos según su estado y sumamos su importe.",
                query = "SELECT estado, COUNT(*) AS cantidad, SUM(total) AS monto FROM pedidos GROUP BY estado;"
            ),
            PracticalExample(
                title = "Ciudades con al menos 2 clientes",
                explanation = "HAVING filtra los grupos tras contar.",
                query = "SELECT ciudad, COUNT(*) AS total FROM clientes GROUP BY ciudad HAVING COUNT(*) >= 2;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Cuenta cuántos empleados hay en cada 'departamento_id' de la tabla 'empleados' (columnas: departamento_id, total_empleados) y muestra únicamente los departamentos que tengan al menos 2 empleados.",
            starterQuery = "SELECT departamento_id, COUNT(*) AS total_empleados\nFROM empleados\nGROUP BY ___\nHAVING ___;",
            solutionQuery = "SELECT departamento_id, COUNT(*) AS total_empleados FROM empleados GROUP BY departamento_id HAVING COUNT(*) >= 2;",
            hint = "Agrupa por departamento_id y usa HAVING COUNT(*) >= 2.",
            relevantTables = listOf("empleados")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Por qué falla la consulta SELECT ciudad, COUNT(*) FROM clientes WHERE COUNT(*) > 1 GROUP BY ciudad?",
                options = listOf(
                    "Porque falta LIMIT al final",
                    "Porque COUNT(*) no se puede usar en WHERE; debe ir en HAVING después de GROUP BY",
                    "Porque ciudad no puede ir en SELECT",
                    "Porque COUNT(*) solo funciona con números"
                ),
                correctIndex = 1,
                explanation = "WHERE se evalúa antes de formar los grupos. Para filtrar usando resultados agregados se utiliza HAVING."
            ),
            QuizQuestion(
                question = "Según el orden real de ejecución, ¿por qué puedes usar un alias creado en SELECT dentro de ORDER BY, pero NO dentro de WHERE?",
                options = listOf(
                    "Porque WHERE se ejecuta antes que SELECT, mientras ORDER BY se ejecuta después de SELECT",
                    "Porque WHERE solo acepta números",
                    "Porque ORDER BY ignora las tablas",
                    "Es una limitación exclusiva de tablas pequeñas"
                ),
                correctIndex = 0,
                explanation = "Cuando el motor evalúa WHERE todavía no ha calculado las expresiones ni los alias definidos en SELECT."
            ),
            QuizQuestion(
                question = "¿Se pueden combinar WHERE y HAVING en la misma consulta?",
                options = listOf(
                    "No, son mutuamente excluyentes",
                    "Sí: WHERE filtra las filas antes de agrupar, y HAVING filtra los grupos después",
                    "Sí, pero HAVING debe escribirse antes de FROM",
                    "Solo cuando hay más de 3 tablas"
                ),
                correctIndex = 1,
                explanation = "Combinar WHERE y HAVING es muy eficiente porque reduces primero las filas innecesarias antes de agrupar."
            )
        )
    ),
    SqlLesson(
        id = "l08_case_functions",
        number = 8,
        level = SqlLevel.INTERMEDIATE,
        title = "CASE WHEN, COALESCE y funciones de texto/fecha",
        summary = "Crea etiquetas dinámicas, maneja nulos y manipula cadenas o fechas dentro de SQL.",
        analogy = "CASE WHEN es el 'si / entonces / si no' de SQL: te permite clasificar un producto como 'Premium', 'Estándar' o 'Económico' en tiempo real sin tocar la tabla.",
        estimatedMinutes = 8,
        xpReward = 90,
        sections = listOf(
            LessonSection(
                title = "Clasificar con CASE WHEN",
                body = "SQL evalúa cada WHEN en orden de arriba abajo y devuelve el valor del primer bloque verdadero. Si ninguno se cumple, devuelve ELSE. Siempre cierra con END.",
                codeSnippet = "SELECT nombre, precio,\n  CASE\n    WHEN precio >= 200 THEN 'Premium'\n    WHEN precio >= 50 THEN 'Estándar'\n    ELSE 'Económico'\n  END AS gama\nFROM productos;"
            ),
            LessonSection(
                title = "COALESCE, texto (||, SUBSTR) y fechas (STRFTIME)",
                body = "• COALESCE(email, 'Sin correo') sustituye NULL por un valor legible.\n• El operador || une textos (ej. nombre || ' (' || ciudad || ')').\n• SUBSTR(fecha, 1, 7) o STRFTIME('%Y-%m', fecha) extrae año y mes de una fecha ISO 'YYYY-MM-DD'.",
                codeSnippet = "SELECT nombre || ' - ' || ciudad AS etiqueta,\n       COALESCE(email, 'Pendiente') AS contacto\nFROM clientes;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Etiquetar gamas de precios",
                explanation = "Clasificamos el catálogo sin crear columnas extras en la tabla.",
                query = "SELECT nombre, precio, CASE WHEN precio >= 200 THEN 'Premium' WHEN precio >= 50 THEN 'Estándar' ELSE 'Económico' END AS gama FROM productos;"
            ),
            PracticalExample(
                title = "Extraer mes de cada pedido",
                explanation = "STRFTIME('%Y-%m', fecha) agrupa fácilmente fechas por mes.",
                query = "SELECT id, fecha, STRFTIME('%Y-%m', fecha) AS mes, total FROM pedidos;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Muestra el 'nombre' de cada producto y una segunda columna llamada 'estado_stock' usando CASE WHEN: devuelve 'Agotado' si stock = 0, 'Bajo' si stock <= 10, y 'Disponible' en cualquier otro caso.",
            starterQuery = "SELECT nombre,\n  CASE\n    WHEN stock = 0 THEN 'Agotado'\n    ___\n  END AS estado_stock\nFROM productos;",
            solutionQuery = "SELECT nombre, CASE WHEN stock = 0 THEN 'Agotado' WHEN stock <= 10 THEN 'Bajo' ELSE 'Disponible' END AS estado_stock FROM productos;",
            hint = "Completa con: WHEN stock <= 10 THEN 'Bajo' ELSE 'Disponible'.",
            relevantTables = listOf("productos")
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué hace la función COALESCE(email, 'Pendiente') cuando encuentra email = NULL?",
                options = listOf(
                    "Borra esa fila del resultado",
                    "Devuelve 'Pendiente' en lugar de NULL",
                    "Cambia la tabla original permanentemente",
                    "Lanza una advertencia"
                ),
                correctIndex = 1,
                explanation = "COALESCE devuelve el primer argumento que no sea NULL; es ideal para presentar valores por defecto limpios."
            ),
            QuizQuestion(
                question = "En un bloque CASE WHEN stock <= 10 THEN 'Bajo' WHEN stock = 0 THEN 'Agotado', ¿qué devuelve si stock vale 0?",
                options = listOf(
                    "'Agotado'",
                    "'Bajo' (porque se evalúa de arriba abajo y 0 <= 10 es cierto primero)",
                    "NULL",
                    "Error de ambigüedad"
                ),
                correctIndex = 1,
                explanation = "SQL se detiene en el PRIMER WHEN que sea verdadero. Por eso las condiciones más específicas (stock = 0) deben ir antes."
            ),
            QuizQuestion(
                question = "¿Para qué sirve el operador || en SQLite?",
                options = listOf(
                    "Significa OR lógico",
                    "Concatena (une) cadenas de texto",
                    "Divide dos números",
                    "Compara si son distintos"
                ),
                correctIndex = 1,
                explanation = "En SQL estándar y SQLite, || concatena textos, por ejemplo 'Hola ' || nombre."
            )
        )
    ),
    SqlLesson(
        id = "l09_dml_transactions",
        number = 9,
        level = SqlLevel.INTERMEDIATE,
        title = "INSERT, UPDATE, DELETE y Transacciones",
        summary = "Modifica registros de forma segura y agrupa cambios atómicos con BEGIN, COMMIT y ROLLBACK.",
        analogy = "Una transacción bancaria: descontar 100€ de la cuenta A y sumar 100€ a la cuenta B deben ocurrir juntas o ninguna de las dos (ROLLBACK si algo falla a mitad).",
        estimatedMinutes = 8,
        xpReward = 100,
        sections = listOf(
            LessonSection(
                title = "Insertar, actualizar y borrar",
                body = "INSERT INTO añade filas; UPDATE cambia columnas existentes; DELETE elimina filas. Tanto UPDATE como DELETE deben llevar WHERE salvo que quieras afectar toda la tabla.",
                codeSnippet = "UPDATE productos SET precio = 110.0 WHERE id = 1;\nDELETE FROM categorias WHERE id = 99;",
                warning = "Consejo profesional: antes de lanzar un UPDATE o DELETE, ejecuta primero un SELECT con el mismo WHERE para verificar exactamente qué filas tocarás."
            ),
            LessonSection(
                title = "Seguridad con Transacciones (ACID)",
                body = "Al envolver cambios entre BEGIN TRANSACTION y COMMIT, los cambios son todo-o-nada. Si ves que cometiste un error antes de confirmar, ejecutas ROLLBACK y todo vuelve exactamente al estado previo.",
                codeSnippet = "BEGIN TRANSACTION;\nUPDATE productos SET stock = 0 WHERE id = 1;\nROLLBACK;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Insertar un nuevo cliente",
                explanation = "Añadimos un cliente en la consola (puedes usar 'Reiniciar BD' cuando quieras).",
                query = "INSERT INTO clientes (id, nombre, email, ciudad, fecha_registro) VALUES (99, 'Marta Vega', 'marta@correo.com', 'Granada', '2026-06-01');"
            ),
            PracticalExample(
                title = "Probar cambio y revertir con ROLLBACK",
                explanation = "Ejecutamos una transacción que modifica el precio y luego la deshace antes de verificar.",
                query = "BEGIN; UPDATE productos SET precio = 999 WHERE id = 1; ROLLBACK; SELECT id, nombre, precio FROM productos WHERE id = 1;"
            )
        ),
        exercise = SqlExercise(
            prompt = "El producto con id = 5 ('Micrófono USB Podcast') recibió mercancía nueva. Escribe una sentencia UPDATE que cambie su 'stock' a 25.",
            starterQuery = "UPDATE productos\nSET ___\nWHERE ___;",
            solutionQuery = "UPDATE productos SET stock = 25 WHERE id = 5;",
            hint = "Escribe SET stock = 25 y no olvides WHERE id = 5.",
            relevantTables = listOf("productos"),
            isMutationExercise = true,
            verificationQuery = "SELECT id, nombre, stock FROM productos WHERE id = 5;"
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué sucede si ejecutas DELETE FROM pedidos; olvidando la cláusula WHERE?",
                options = listOf(
                    "SQLite cancela la operación por seguridad",
                    "Solo borra el último pedido insertado",
                    "Elimina absolutamente todas las filas de la tabla pedidos",
                    "Borra únicamente las filas con valores NULL"
                ),
                correctIndex = 2,
                explanation = "Sin WHERE, DELETE e UPDATE aplican a todas las filas de la tabla."
            ),
            QuizQuestion(
                question = "¿Qué hace la instrucción ROLLBACK dentro de una transacción?",
                options = listOf(
                    "Guarda permanentemente los cambios en disco",
                    "Deshace todas las modificaciones realizadas desde el último BEGIN",
                    "Ordena la tabla al revés",
                    "Borra la tabla completa"
                ),
                correctIndex = 1,
                explanation = "ROLLBACK revierte todos los cambios no confirmados dentro de la transacción actual."
            ),
            QuizQuestion(
                question = "¿Qué significa que una transacción sea 'atómica'?",
                options = listOf(
                    "Que tarda menos de un milisegundo",
                    "Que se completan todas sus operaciones juntas o no se aplica ninguna",
                    "Que solo modifica una columna",
                    "Que no usa memoria RAM"
                ),
                correctIndex = 1,
                explanation = "Atomicidad (la 'A' de ACID) garantiza que una transacción nunca quede a medias."
            )
        )
    ),
    SqlLesson(
        id = "l10_set_operators",
        number = 10,
        level = SqlLevel.INTERMEDIATE,
        title = "Operadores de conjuntos: UNION, INTERSECT, EXCEPT",
        summary = "Combina, intersecta o resta verticalmente los resultados de dos consultas SELECT distintas.",
        analogy = "Mientras JOIN pega tablas horizontalmente (añade columnas a la derecha), UNION apila listas verticalmente (pone los resultados de una consulta debajo de otra).",
        estimatedMinutes = 8,
        xpReward = 100,
        sections = listOf(
            LessonSection(
                title = "UNION vs UNION ALL",
                body = "Ambas consultas deben tener el MISMO número de columnas. UNION elimina filas duplicadas (hace un trabajo extra de ordenamiento); UNION ALL conserva todas las filas tal cual y es mucho más rápido.",
                codeSnippet = "SELECT nombre, 'Cliente' AS tipo FROM clientes\nUNION ALL\nSELECT nombre, 'Empleado' AS tipo FROM empleados;"
            ),
            LessonSection(
                title = "INTERSECT y EXCEPT",
                body = "• INTERSECT devuelve solo las filas que aparecen en AMBAS consultas.\n• EXCEPT devuelve las filas de la primera consulta que NO aparecen en la segunda (genial para comparar listas o detectar faltantes).",
                codeSnippet = "SELECT id FROM clientes\nEXCEPT\nSELECT DISTINCT cliente_id FROM pedidos;",
                tip = "Los nombres de columna del resultado final siempre se toman del primer SELECT."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Directorio unificado de personas",
                explanation = "Apilamos clientes y empleados en una única lista etiquetada.",
                query = "SELECT nombre, 'Cliente' AS rol FROM clientes UNION ALL SELECT nombre, 'Empleado' AS rol FROM empleados ORDER BY nombre LIMIT 10;"
            ),
            PracticalExample(
                title = "IDs de clientes sin pedidos con EXCEPT",
                explanation = "Restamos al conjunto total de clientes aquellos que sí tienen pedidos.",
                query = "SELECT id FROM clientes EXCEPT SELECT cliente_id FROM pedidos;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Usa EXCEPT para obtener los 'id' de los productos que existen en la tabla 'productos' pero que NUNCA aparecen como 'producto_id' en 'detalle_pedidos', ordenados ascendentemente.",
            starterQuery = "SELECT id FROM productos\n___\nSELECT producto_id FROM detalle_pedidos\nORDER BY id ASC;",
            solutionQuery = "SELECT id FROM productos EXCEPT SELECT producto_id FROM detalle_pedidos ORDER BY id ASC;",
            hint = "Coloca EXCEPT entre ambos SELECT para restar los productos ya vendidos.",
            relevantTables = listOf("productos", "detalle_pedidos"),
            orderMatters = true
        ),
        quizzes = listOf(
            QuizQuestion(
                question = "¿Qué requisito es obligatorio para unir dos consultas con UNION o EXCEPT?",
                options = listOf(
                    "Deben leer exactamente de la misma tabla",
                    "Ambas consultas deben devolver el mismo número de columnas",
                    "Las dos tablas deben tener claves primarias iguales",
                    "Solo se puede usar con textos"
                ),
                correctIndex = 1,
                explanation = "Para apilar o comparar conjuntos verticalmente, ambas consultas deben tener exactamente la misma cantidad de columnas."
            ),
            QuizQuestion(
                question = "¿Por qué UNION ALL suele ser más rápido que UNION?",
                options = listOf(
                    "Porque UNION ALL solo lee las primeras 10 filas",
                    "Porque UNION ALL no pierde tiempo buscando y eliminando duplicados",
                    "Porque UNION ALL ignora la cláusula WHERE",
                    "No hay diferencia de rendimiento"
                ),
                correctIndex = 1,
                explanation = "Si sabes que no habrá duplicados o quieres conservarlos, usa UNION ALL para evitar la dedupicación."
            ),
            QuizQuestion(
                question = "¿Qué devuelve Consulta_A INTERSECT Consulta_B?",
                options = listOf(
                    "Todas las filas de A más todas las de B",
                    "Únicamente las filas presentes simultáneamente en A y en B",
                    "Las filas de A que faltan en B",
                    "Un error si hay más de 2 columnas"
                ),
                correctIndex = 1,
                explanation = "INTERSECT devuelve la intersección matemática: filas idénticas que aparecen en ambos resultados."
            )
        )
    )
)
