package com.example.sql

val intermediateLessons: List<SqlLesson> = listOf(
    SqlLesson(
        id = "l05_aggregates",
        number = 5,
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
                title = "COUNT(*) vs COUNT(columna)",
                body = "COUNT(*) cuenta todas las filas aunque tengan campos vacíos. En cambio, COUNT(email) ignora los valores NULL. Es un truco muy útil para saber cuántos datos realmente están rellenos.",
                codeSnippet = "SELECT COUNT(*) AS clientes_totales,\n       COUNT(email) AS clientes_con_email\nFROM clientes;",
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
                title = "Contar clientes con email",
                explanation = "Observa cómo COUNT(email) devuelve 7 aunque haya 8 clientes (uno tiene NULL).",
                query = "SELECT COUNT(*) AS total_filas, COUNT(email) AS con_email FROM clientes;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Calcula la suma total de la columna 'total' de todos los pedidos en la tabla 'pedidos', y dale el alias 'ingresos_totales'.",
            starterQuery = "SELECT ___(total) AS ingresos_totales\nFROM pedidos;",
            solutionQuery = "SELECT SUM(total) AS ingresos_totales FROM pedidos;",
            hint = "Usa la función SUM(total) con el alias AS ingresos_totales.",
            relevantTables = listOf("pedidos")
        ),
        quiz = QuizQuestion(
            question = "En una tabla de 8 clientes donde 1 cliente tiene email = NULL, ¿qué devuelve SELECT COUNT(email) FROM clientes?",
            options = listOf(
                "8",
                "7",
                "1",
                "Error por valor nulo"
            ),
            correctIndex = 1,
            explanation = "COUNT(columna) ignora automáticamente los valores NULL, contando solo los 7 clientes que sí tienen email."
        )
    ),
    SqlLesson(
        id = "l06_group_by_having",
        number = 6,
        level = SqlLevel.INTERMEDIATE,
        title = "GROUP BY y HAVING: agrupar y filtrar grupos",
        summary = "Divide una tabla en cubetas por categoría o ciudad y filtra los grupos resultantes.",
        analogy = "Imagina separar cartas de una baraja en montones por palo (corazones, picas, tréboles) para contar cuántas hay en cada montón, y luego quedarte solo con los montones que tienen más de 3 cartas.",
        estimatedMinutes = 9,
        xpReward = 90,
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
        quiz = QuizQuestion(
            question = "¿Por qué falla la consulta SELECT ciudad, COUNT(*) FROM clientes WHERE COUNT(*) > 1 GROUP BY ciudad?",
            options = listOf(
                "Porque falta LIMIT al final",
                "Porque COUNT(*) no se puede usar en WHERE; debe ir en HAVING después de GROUP BY",
                "Porque ciudad no puede ir en SELECT",
                "Porque COUNT(*) solo funciona con números"
            ),
            correctIndex = 1,
            explanation = "WHERE se evalúa fila por fila antes de formar los grupos. Para filtrar usando resultados agregados se utiliza HAVING."
        )
    ),
    SqlLesson(
        id = "l07_case_functions",
        number = 7,
        level = SqlLevel.INTERMEDIATE,
        title = "Lógica condicional con CASE WHEN y COALESCE",
        summary = "Crea etiquetas dinámicas dentro de tus consultas y maneja valores nulos con elegancia.",
        analogy = "CASE WHEN es el 'si / entonces / si no' de SQL: te permite clasificar un producto como 'Premium', 'Estándar' o 'Económico' según su precio en tiempo real.",
        estimatedMinutes = 8,
        xpReward = 90,
        sections = listOf(
            LessonSection(
                title = "Clasificar con CASE WHEN",
                body = "SQL evalúa cada WHEN en orden de arriba abajo y devuelve el valor del primer bloque verdadero. Si ninguno se cumple, devuelve lo indicado en ELSE. Siempre cierra el bloque con END.",
                codeSnippet = "SELECT nombre, precio,\n  CASE\n    WHEN precio >= 200 THEN 'Premium'\n    WHEN precio >= 50 THEN 'Estándar'\n    ELSE 'Económico'\n  END AS gama\nFROM productos;"
            ),
            LessonSection(
                title = "COALESCE y funciones útiles de texto",
                body = "COALESCE(email, 'Sin correo') reemplaza cualquier NULL por un texto por defecto. También puedes transformar texto con UPPER() (mayúsculas), LOWER() (minúsculas) o LENGTH() (longitud).",
                codeSnippet = "SELECT nombre, COALESCE(email, 'No registrado') AS contacto\nFROM clientes;"
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Etiquetar gamas de precios",
                explanation = "Clasificamos el catálogo sin crear columnas extras en la tabla.",
                query = "SELECT nombre, precio, CASE WHEN precio >= 200 THEN 'Premium' WHEN precio >= 50 THEN 'Estándar' ELSE 'Económico' END AS gama FROM productos;"
            ),
            PracticalExample(
                title = "Limpiar correos nulos",
                explanation = "COALESCE sustituye NULL por una etiqueta amigable.",
                query = "SELECT nombre, COALESCE(email, 'Sin email') AS email_seguro FROM clientes;"
            )
        ),
        exercise = SqlExercise(
            prompt = "Muestra el 'nombre' de cada producto y una segunda columna llamada 'estado_stock' usando CASE WHEN: devuelve 'Agotado' si stock = 0, 'Bajo' si stock <= 10, y 'Disponible' en cualquier otro caso.",
            starterQuery = "SELECT nombre,\n  CASE\n    WHEN stock = 0 THEN 'Agotado'\n    ___\n  END AS estado_stock\nFROM productos;",
            solutionQuery = "SELECT nombre, CASE WHEN stock = 0 THEN 'Agotado' WHEN stock <= 10 THEN 'Bajo' ELSE 'Disponible' END AS estado_stock FROM productos;",
            hint = "Completa con: WHEN stock <= 10 THEN 'Bajo' ELSE 'Disponible'.",
            relevantTables = listOf("productos")
        ),
        quiz = QuizQuestion(
            question = "¿Qué hace la función COALESCE(email, 'Pendiente') cuando encuentra una fila con email = NULL?",
            options = listOf(
                "Borra esa fila del resultado",
                "Devuelve 'Pendiente' en lugar de NULL",
                "Cambia la tabla original permanentemente",
                "Lanza una advertencia de sintaxis"
            ),
            correctIndex = 1,
            explanation = "COALESCE devuelve el primer argumento que no sea NULL; es ideal para mostrar valores por defecto legibles."
        )
    ),
    SqlLesson(
        id = "l08_dml_mutations",
        number = 8,
        level = SqlLevel.INTERMEDIATE,
        title = "Modificar datos: INSERT, UPDATE y DELETE",
        summary = "Aprende a insertar registros nuevos, actualizar valores existentes y borrar filas de forma segura.",
        analogy = "Hasta ahora solo leímos un libro (SELECT). Con INSERT, UPDATE y DELETE pasamos a escribir en él: añadir una página, corregir una cifra o arrancar un borrador.",
        estimatedMinutes = 8,
        xpReward = 100,
        sections = listOf(
            LessonSection(
                title = "Añadir registros con INSERT INTO",
                body = "Indica la tabla, las columnas entre paréntesis y luego VALUES con los valores en el mismo orden exacto.",
                codeSnippet = "INSERT INTO categorias (id, nombre, descripcion)\nVALUES (6, 'Gaming', 'Periféricos para videojuegos');"
            ),
            LessonSection(
                title = "Actualizar con UPDATE y borrar con DELETE",
                body = "UPDATE cambia columnas existentes usando SET. DELETE elimina filas. Ambos deben llevar casi siempre una cláusula WHERE para afectar solo a las filas deseadas.",
                codeSnippet = "UPDATE productos SET precio = 110.0 WHERE id = 1;\nDELETE FROM categorias WHERE id = 6;",
                warning = "¡PELIGRO CLÁSICO! Si ejecutas UPDATE o DELETE olvidando el WHERE, modificarás o borrarás TODAS las filas de la tabla. Consejo profesional: haz primero un SELECT con el mismo WHERE para comprobar qué filas tocarás."
            )
        ),
        examples = listOf(
            PracticalExample(
                title = "Insertar un nuevo cliente",
                explanation = "Añadimos un cliente en la consola de pruebas (siempre puedes pulsar 'Reiniciar BD' después).",
                query = "INSERT INTO clientes (id, nombre, email, ciudad, fecha_registro) VALUES (99, 'Marta Vega', 'marta@correo.com', 'Granada', '2026-06-01');"
            ),
            PracticalExample(
                title = "Subir stock de un producto",
                explanation = "Usamos WHERE id = 8 para actualizar únicamente el Hub USB-C.",
                query = "UPDATE productos SET stock = 12 WHERE id = 8;"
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
        quiz = QuizQuestion(
            question = "¿Qué sucede si ejecutas DELETE FROM pedidos; olvidando la cláusula WHERE?",
            options = listOf(
                "SQLite cancela la operación por seguridad",
                "Solo borra el último pedido insertado",
                "Elimina absolutamente todas las filas de la tabla pedidos",
                "Borra únicamente las filas con valores NULL"
            ),
            correctIndex = 2,
            explanation = "Sin WHERE, DELETE e UPDATE aplican a todas y cada una de las filas de la tabla. Verifica siempre con un SELECT previo."
        )
    )
)
