package com.example.sql

object SqlChallengesCatalog {
    val challenges: List<SqlChallenge> = listOf(
        SqlChallenge(
            id = "ch01_stock_critico",
            title = "Auditoría de inventario crítico",
            companyContext = "Operaciones necesita detectar productos agotados o con stock <= 10 junto al nombre de su categoría para reponer hoy mismo.",
            difficulty = ChallengeDifficulty.JUNIOR,
            xpReward = 120,
            tags = listOf("INNER JOIN", "WHERE", "ORDER BY"),
            exercise = SqlExercise(
                prompt = "Muestra 'producto' (nombre del producto), 'categoria' (nombre de la categoría) y 'stock' de todos los productos cuyo stock sea menor o igual a 10, ordenados de menor a mayor stock y luego alfabéticamente por producto.",
                starterQuery = "SELECT p.nombre AS producto, c.nombre AS categoria, p.stock\nFROM productos p\nJOIN categorias c ON ___\nWHERE ___\nORDER BY p.stock ASC, p.nombre ASC;",
                solutionQuery = "SELECT p.nombre AS producto, c.nombre AS categoria, p.stock FROM productos p JOIN categorias c ON p.categoria_id = c.id WHERE p.stock <= 10 ORDER BY p.stock ASC, p.nombre ASC;",
                hint = "Une p.categoria_id = c.id y filtra WHERE p.stock <= 10.",
                relevantTables = listOf("productos", "categorias"),
                orderMatters = true
            )
        ),
        SqlChallenge(
            id = "ch02_clientes_sin_compra",
            title = "Campaña de reactivación",
            companyContext = "Marketing quiere contactar a los clientes registrados que jamás han completado ningún pedido.",
            difficulty = ChallengeDifficulty.JUNIOR,
            xpReward = 130,
            tags = listOf("LEFT JOIN", "IS NULL", "COALESCE"),
            exercise = SqlExercise(
                prompt = "Obtén el 'nombre', la 'ciudad' y el 'contacto' (usando COALESCE(email, 'Sin correo')) de los clientes que no tienen ningún pedido en 'pedidos', ordenados por nombre ASC.",
                starterQuery = "SELECT c.nombre, c.ciudad, COALESCE(c.email, 'Sin correo') AS contacto\nFROM clientes c\nLEFT JOIN pedidos p ON ___\nWHERE ___\nORDER BY c.nombre ASC;",
                solutionQuery = "SELECT c.nombre, c.ciudad, COALESCE(c.email, 'Sin correo') AS contacto FROM clientes c LEFT JOIN pedidos p ON c.id = p.cliente_id WHERE p.id IS NULL ORDER BY c.nombre ASC;",
                hint = "Usa LEFT JOIN pedidos p ON c.id = p.cliente_id y filtra WHERE p.id IS NULL.",
                relevantTables = listOf("clientes", "pedidos"),
                orderMatters = true
            )
        ),
        SqlChallenge(
            id = "ch03_vip_sobre_promedio",
            title = "Clientes VIP sobre el promedio",
            companyContext = "Dirección comercial busca premiar a los clientes cuyo gasto total acumulado supera el gasto promedio por cliente comprador.",
            difficulty = ChallengeDifficulty.MID,
            xpReward = 170,
            tags = listOf("WITH (CTE)", "GROUP BY", "Subconsulta"),
            exercise = SqlExercise(
                prompt = "Usando un CTE, calcula el gasto total por cliente y muestra 'nombre' y 'gasto_total' de aquellos clientes cuyo gasto_total sea mayor al promedio de gasto_total entre los compradores, ordenados de mayor a menor gasto.",
                starterQuery = "WITH gastos AS (\n  SELECT cliente_id, SUM(total) AS gasto_total\n  FROM pedidos\n  GROUP BY cliente_id\n)\nSELECT c.nombre, g.gasto_total\nFROM clientes c\nJOIN gastos g ON c.id = g.cliente_id\nWHERE g.gasto_total > (___)\nORDER BY g.gasto_total DESC;",
                solutionQuery = "WITH gastos AS (SELECT cliente_id, SUM(total) AS gasto_total FROM pedidos GROUP BY cliente_id) SELECT c.nombre, g.gasto_total FROM clientes c JOIN gastos g ON c.id = g.cliente_id WHERE g.gasto_total > (SELECT AVG(gasto_total) FROM gastos) ORDER BY g.gasto_total DESC;",
                hint = "Dentro del WHERE compara contra (SELECT AVG(gasto_total) FROM gastos).",
                relevantTables = listOf("clientes", "pedidos"),
                orderMatters = true
            )
        ),
        SqlChallenge(
            id = "ch04_pivot_estados",
            title = "Tablero cruzado (Pivot) de pedidos",
            companyContext = "El dashboard de soporte necesita una fila por cada cliente que haya comprado, desglosando cuántos pedidos tiene Completados, Enviados y Pendientes.",
            difficulty = ChallengeDifficulty.MID,
            xpReward = 180,
            tags = listOf("CASE WHEN", "GROUP BY", "Pivot"),
            exercise = SqlExercise(
                prompt = "Para cada cliente con al menos un pedido, muestra 'cliente' (c.nombre), 'completados', 'enviados' y 'pendientes' contando los pedidos de cada estado, ordenado por 'cliente' ASC.",
                starterQuery = "SELECT c.nombre AS cliente,\n  SUM(CASE WHEN p.estado = 'Completado' THEN 1 ELSE 0 END) AS completados,\n  ___ AS enviados,\n  ___ AS pendientes\nFROM clientes c\nINNER JOIN pedidos p ON c.id = p.cliente_id\nGROUP BY c.id, c.nombre\nORDER BY c.nombre ASC;",
                solutionQuery = "SELECT c.nombre AS cliente, SUM(CASE WHEN p.estado = 'Completado' THEN 1 ELSE 0 END) AS completados, SUM(CASE WHEN p.estado = 'Enviado' THEN 1 ELSE 0 END) AS enviados, SUM(CASE WHEN p.estado = 'Pendiente' THEN 1 ELSE 0 END) AS pendientes FROM clientes c INNER JOIN pedidos p ON c.id = p.cliente_id GROUP BY c.id, c.nombre ORDER BY c.nombre ASC;",
                hint = "Usa el mismo patrón SUM(CASE WHEN p.estado = '...' THEN 1 ELSE 0 END) para Enviado y Pendiente.",
                relevantTables = listOf("clientes", "pedidos"),
                orderMatters = true
            )
        ),
        SqlChallenge(
            id = "ch05_brecha_salarial",
            title = "Análisis de brecha salarial por área",
            companyContext = "Recursos Humanos quiere comparar el salario de cada empleado contra el promedio de su propio departamento sin perder el detalle individual.",
            difficulty = ChallengeDifficulty.SENIOR,
            xpReward = 220,
            tags = listOf("OVER", "PARTITION BY", "ROUND"),
            exercise = SqlExercise(
                prompt = "Muestra 'empleado' (e.nombre), 'departamento' (d.nombre), 'salario' (e.salario) y 'diferencia_media' calculada como ROUND(e.salario - AVG(e.salario) OVER (PARTITION BY e.departamento_id), 2), ordenado por d.nombre ASC, e.salario DESC.",
                starterQuery = "SELECT e.nombre AS empleado,\n  d.nombre AS departamento,\n  e.salario,\n  ROUND(e.salario - AVG(e.salario) OVER (___), 2) AS diferencia_media\nFROM empleados e\nJOIN departamentos d ON e.departamento_id = d.id\nORDER BY d.nombre ASC, e.salario DESC;",
                solutionQuery = "SELECT e.nombre AS empleado, d.nombre AS departamento, e.salario, ROUND(e.salario - AVG(e.salario) OVER (PARTITION BY e.departamento_id), 2) AS diferencia_media FROM empleados e JOIN departamentos d ON e.departamento_id = d.id ORDER BY d.nombre ASC, e.salario DESC;",
                hint = "Dentro de OVER(...) usa PARTITION BY e.departamento_id.",
                relevantTables = listOf("empleados", "departamentos"),
                orderMatters = true
            )
        ),
        SqlChallenge(
            id = "ch06_ingresos_mensuales_lag",
            title = "Crecimiento mensual con CTE y LAG()",
            companyContext = "Finanzas solicita un reporte mes a mes con la facturación mensual y el monto del mes inmediatamente anterior.",
            difficulty = ChallengeDifficulty.SENIOR,
            xpReward = 250,
            tags = listOf("WITH", "STRFTIME", "LAG()"),
            exercise = SqlExercise(
                prompt = "Agrupa 'pedidos' por mes usando STRFTIME('%Y-%m', fecha) AS mes dentro de un CTE para obtener 'ingresos' (SUM(total)), y luego muestra 'mes', 'ingresos' y 'mes_anterior' usando LAG(ingresos) OVER (ORDER BY mes ASC), ordenado por mes ASC.",
                starterQuery = "WITH mensual AS (\n  SELECT STRFTIME('%Y-%m', fecha) AS mes, SUM(total) AS ingresos\n  FROM pedidos\n  GROUP BY STRFTIME('%Y-%m', fecha)\n)\nSELECT mes, ingresos,\n  ___ AS mes_anterior\nFROM mensual\nORDER BY mes ASC;",
                solutionQuery = "WITH mensual AS (SELECT STRFTIME('%Y-%m', fecha) AS mes, SUM(total) AS ingresos FROM pedidos GROUP BY STRFTIME('%Y-%m', fecha)) SELECT mes, ingresos, LAG(ingresos) OVER (ORDER BY mes ASC) AS mes_anterior FROM mensual ORDER BY mes ASC;",
                hint = "Usa LAG(ingresos) OVER (ORDER BY mes ASC) para obtener los ingresos del mes previo.",
                relevantTables = listOf("pedidos"),
                orderMatters = true
            )
        )
    )

    fun challengeById(id: String): SqlChallenge? = challenges.find { it.id == id }
}
