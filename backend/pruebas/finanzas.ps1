$resumen = Api finanzas GET /api/finanzas/resumen 200 $residente.token
if ($resumen.ingresos -ne 300000 -or $resumen.gastos -ne 160000 -or $resumen.balance -ne 140000) {
    throw 'Totales de semilla incorrectos o modificados por un pago.'
}
$ingresos = @(Api finanzas GET /api/ingresos 200 $directiva.token)
$gastos = @(Api finanzas GET /api/gastos 200 $tesoreria.token)
$categorias = @(Api finanzas GET /api/finanzas/gastos-por-categoria 200 $directiva.token)
if ($ingresos.Count -ne 3 -or $gastos.Count -ne 6 -or $categorias.Count -ne 6 -or
    $categorias[0].categoria -ne 'SERVICIOS_BASICOS' -or $categorias[0].total -ne 40000) {
    throw 'Semilla o agrupación incorrectas.'
}
$null = Api finanzas GET /api/finanzas/resumen 403 $admin.token
$null = Api finanzas GET /api/ingresos 403 $residente.token
$null = Api finanzas GET /api/gastos 403 $residente.token
$null = Api finanzas GET /api/finanzas/gastos-por-categoria 403 $residente.token
$datos = @{ descripcion = 'Arriendo adicional'; monto = 1000; fecha = '2026-11-10' }
$null = Api finanzas POST /api/ingresos 403 $directiva.token $datos
$null = Api finanzas POST /api/ingresos 201 $tesoreria.token $datos
foreach ($monto in @(0, -1, '1000', 10.25)) {
    $datos.monto = $monto
    $null = Api finanzas POST /api/ingresos 400 $tesoreria.token $datos
}
$datos.monto = 250000
$datos.categoria = 'LIMPIEZA'
$datos.fecha = '2099-01-01'
$null = Api finanzas POST /api/gastos 400 $tesoreria.token $datos
$datos.fecha = '2026-02-30'
$null = Api finanzas POST /api/gastos 400 $tesoreria.token $datos
$datos.fecha = '2026-11-11'
$datos.categoria = 'INVALIDA'
$null = Api finanzas POST /api/gastos 400 $tesoreria.token $datos
$datos.categoria = 1
$null = Api finanzas POST /api/gastos 400 $tesoreria.token $datos
$datos.categoria = 'LIMPIEZA'
$null = Api finanzas POST /api/gastos 201 $tesoreria.token $datos
$resumen = Api finanzas GET /api/finanzas/resumen 200 $residente.token
if ($resumen.ingresos -ne 301000 -or $resumen.gastos -ne 410000 -or $resumen.balance -ne -109000) {
    throw 'Los movimientos o el balance negativo no se reflejaron.'
}
Detener finanzas
Arrancar finanzas
$resumen = Api finanzas GET /api/finanzas/resumen 200 $directiva.token
if ($resumen.balance -ne -109000) { throw 'Los movimientos no persistieron tras el reinicio.' }

Detener finanzas
$env:MONGODB_FINANZAS_URI = "mongodb://127.0.0.1:27187/zaror_test_finanzas_${etiqueta}_vacia?replicaSet=rs0"
MongoPrueba $env:MONGODB_FINANZAS_URI 'if (!db.createCollection("ingresos").ok) throw Error("fallo createCollection"); if (!db.createCollection("gastos").ok) throw Error("fallo createCollection");'
Arrancar finanzas
$vacio = Api finanzas GET /api/finanzas/resumen 200 $directiva.token
$gruposVacios = @(Api finanzas GET /api/finanzas/gastos-por-categoria 200 $directiva.token)
if ($vacio.ingresos -ne 0 -or $vacio.gastos -ne 0 -or $vacio.balance -ne 0 -or $gruposVacios.Count) {
    throw 'La base vacía no devuelve totales cero y categorías vacías.'
}
Detener finanzas
$env:ZAROR_RECUPERAR_FINANZAS = 'true'
try {
    Arrancar finanzas
    $recuperado = Api finanzas GET /api/finanzas/resumen 200 $directiva.token
    if ($recuperado.balance -ne 140000) { throw 'La recuperación explícita no cargó la semilla.' }
} finally {
    $env:ZAROR_RECUPERAR_FINANZAS = 'false'
}
$maximo = @{ descripcion = 'Límite Int64'; monto = [long]::MaxValue; fecha = '2026-11-10' }
$null = Api finanzas POST /api/ingresos 201 $tesoreria.token $maximo
$null = Api finanzas GET /api/finanzas/resumen 500 $tesoreria.token