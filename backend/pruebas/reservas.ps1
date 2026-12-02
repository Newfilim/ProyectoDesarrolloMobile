Arrancar reservas
$espacios = @(Api reservas GET /api/espacios 200 $residente.token)
if ($espacios.Count -ne 3) { throw 'La semilla debe contener tres espacios.' }
$quincho = ($espacios | Where-Object nombre -eq 'Quincho').id
$piscina = ($espacios | Where-Object nombre -eq 'Piscina').id
$sala = ($espacios | Where-Object nombre -eq 'Sala multiuso').id
$fecha = [DateTime]::UtcNow.AddDays(14)
while ($fecha.DayOfWeek -ne 'Friday') { $fecha = $fecha.AddDays(1) }
$dia = $fecha.ToString('yyyy-MM-dd')
$disponibilidad = Api reservas GET "/api/espacios/$quincho/disponibilidad?fecha=$dia" 200 $residente.token
if ($disponibilidad.bloques.Count -ne 18) { throw 'El viernes debe tener 18 bloques.' }
$deshabilitado = Api reservas GET "/api/espacios/$sala/disponibilidad?fecha=$dia" 200 $admin.token
if ($deshabilitado.habilitado -or @($deshabilitado.bloques | Where-Object disponible).Count) { throw 'Sala disponible por error.' }
$ayer = $fecha.AddDays(-30).ToString('yyyy-MM-dd')
$pasado = Api reservas GET "/api/espacios/$quincho/disponibilidad?fecha=$ayer" 200 $residente.token
if (@($pasado.bloques | Where-Object disponible).Count) { throw 'Fecha pasada disponible.' }
$null = Api reservas GET "/api/espacios/$quincho/disponibilidad?fecha=$dia" 403 $tesoreria.token
$null = Api reservas GET "/api/espacios/$quincho/disponibilidad?fecha=2026-02-30" 400 $residente.token

function Solicitud($espacio, $desde, $hasta) {
    @{ espacioId = $espacio; fechaOperativa = $dia; inicio = $disponibilidad.bloques[$desde].inicio
        fin = $disponibilidad.bloques[$hasta].fin }
}

$null = Api reservas POST /api/reservas 409 $residente.token (Solicitud $sala 0 0)
$manipulada = Solicitud $quincho 0 0
$manipulada.usuarioId = $admin.usuario.id
$null = Api reservas POST /api/reservas 400 $residente.token $manipulada
$null = Api reservas POST /api/reservas 403 $admin.token (Solicitud $quincho 0 0)
$primera = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 1 2)
$null = Api reservas POST /api/reservas 409 $residente.token (Solicitud $quincho 0 1)
$adyacente = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 0 0)
$null = Api reservas POST /api/reservas 201 $residente.token (Solicitud $piscina 1 2)
$null = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 16 17)
$null = Api reservas PATCH "/api/espacios/$quincho/estado" 200 $admin.token @{ habilitado = $false }
$null = Api reservas POST /api/reservas 409 $residente.token (Solicitud $quincho 3 3)
$null = Api reservas GET "/api/reservas/$($primera.id)" 200 $residente.token
$null = Api reservas PATCH "/api/espacios/$quincho/estado" 200 $admin.token @{ habilitado = $true }

Add-Type -AssemblyName System.Net.Http
$http = [Net.Http.HttpClient]::new()
function Enviar($ruta, $metodo, $token, $contenido) {
    $url = "http://127.0.0.1:$($puertos.reservas)$ruta"
    $req = [Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::new($metodo), $url)
    if ($token) { $req.Headers.Authorization = [Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer', $token) }
    if ($contenido) { $req.Content = $contenido }
    $http.SendAsync($req)
}

function JsonHttp($datos) {
    [Net.Http.StringContent]::new(($datos | ConvertTo-Json -Compress), [Text.Encoding]::UTF8, 'application/json')
}

function Carrera($uno, $dos) {
    $estados = @([int]$uno.GetAwaiter().GetResult().StatusCode, [int]$dos.GetAwaiter().GetResult().StatusCode)
    $script:pruebas += 2
    ($estados | Sort-Object) -join ','
}

try {
    $una = Enviar /api/reservas POST $residente.token (JsonHttp (Solicitud $quincho 3 3))
    $otra = Enviar /api/reservas POST $residente.token (JsonHttp (Solicitud $quincho 3 3))
    if ((Carrera $una $otra) -ne '201,409') { throw 'Falló la exclusión de reservas concurrentes.' }
    MongoPrueba $env:MONGODB_RESERVAS_URI 'const i=db.bloques_reservados.getIndexes().find(i=>i.key.espacioId===1&&i.key.inicio===1); if(!i?.unique) throw Error("índice único ausente"); const huérfanos=db.bloques_reservados.aggregate([{$lookup:{from:"reservas",localField:"reservaId",foreignField:"_id",as:"reserva"}},{$match:{reserva:{$size:0}}}]).toArray(); if(huérfanos.length) throw Error("bloques huérfanos");'
    $propias = @(Api reservas GET /api/reservas/mis-reservas 200 $residente.token)
    if ($propias.Count -ne 5) { throw 'Hay una reserva huérfana o falta una reserva persistida.' }

    Detener reservas
    Arrancar reservas
    $null = Api reservas GET "/api/reservas/$($primera.id)" 200 $residente.token

    $null = Api reservas PATCH "/api/reservas/$($adyacente.id)/rechazar" 200 $admin.token
    $null = Api reservas PATCH "/api/reservas/$($adyacente.id)/rechazar" 409 $admin.token
    $null = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 0 0)
    $null = Api reservas PATCH "/api/reservas/$($primera.id)/aprobar" 200 $admin.token
    $null = Api reservas PATCH "/api/reservas/$($primera.id)/aprobar" 409 $admin.token
    $null = Api reservas POST /api/reservas 409 $residente.token (Solicitud $quincho 1 1)
    $url = "/api/pagos/$($primera.id)/comprobante"
    $null = Api reservas GET $url 404 $residente.token
    $null = Api reservas GET $url 403 $admin.token
    $null = Api reservas GET $url 401
    $null = Api reservas GET /api/pagos 403 $residente.token

    $otroCorreo = 'segundo@zaror.cl'
    $nueva = Api usuarios POST /api/usuarios 201 $admin.token @{
        nombre = 'Otro residente'; correo = $otroCorreo; contrasena = $env:ZAROR_DEMO_PASSWORD; rol = 'RESIDENTE' }
    $otro = Login $otroCorreo
    $null = Api reservas GET "/api/reservas/$($primera.id)" 404 $otro.token
    $null = Api reservas GET $url 404 $otro.token

    Add-Type -AssemblyName System.Drawing
    function Imagen($formato) {
        $mapa = [Drawing.Bitmap]::new(2, 2)
        $mem = [IO.MemoryStream]::new()
        try { $mapa.Save($mem, $formato); return ,$mem.ToArray() }
        finally { $mapa.Dispose(); $mem.Dispose() }
    }
    function Multipart([byte[]]$bytes, [string]$nombre) {
        $partes = [Net.Http.MultipartFormDataContent]::new()
        $partes.Add([Net.Http.ByteArrayContent]::new($bytes), 'archivo', $nombre)
        return ,$partes
    }
    function Subir($url, $token, $bytes, $nombre, $esperado) {
        $resp = (Enviar $url POST $token (Multipart $bytes $nombre)).GetAwaiter().GetResult()
        if ([int]$resp.StatusCode -ne $esperado) { throw "Subida devolvió $([int]$resp.StatusCode), se esperaba $esperado" }
        $script:pruebas++
    }

    $png = Imagen ([Drawing.Imaging.ImageFormat]::Png)
    $jpeg = Imagen ([Drawing.Imaging.ImageFormat]::Jpeg)
    Subir $url $otro.token $png 'ajeno.png' 404
    Subir $url $residente.token ([byte[]]@(1,2,3)) 'falso.png' 415
    Subir $url $residente.token ([byte[]]@()) 'vacio.png' 400
    Subir $url $residente.token (New-Object byte[] 10485761) 'grande.png' 413
    Subir $url $residente.token $png '../../fuera.png' 200
    $descarga = (Enviar $url GET $tesoreria.token $null).GetAwaiter().GetResult()
    if ([int]$descarga.StatusCode -ne 200 -or $descarga.Content.Headers.ContentType.MediaType -ne 'image/png' -or !$descarga.Headers.CacheControl.NoStore) {
        throw 'Descarga PNG o encabezados incorrectos.'
    }
    $script:pruebas++
    $null = Api reservas PATCH "/api/reservas/$($primera.id)/rechazar-impago" 409 $admin.token
    $null = Api reservas PATCH "/api/pagos/$($primera.id)/rechazar" 200 $tesoreria.token
    MongoPrueba $env:MONGODB_RESERVAS_URI 'if (!db.runCommand({collMod:"reservas",validator:{"pago.estado":{$ne:"EN_REVISION"}}}).ok) throw Error("fallo collMod");'
    try {
        Subir $url $residente.token $jpeg 'fallo.jpg' 500
        $previo = (Enviar $url GET $residente.token $null).GetAwaiter().GetResult()
        if ([int]$previo.StatusCode -ne 200 -or $previo.Content.Headers.ContentType.MediaType -ne 'image/png') {
            throw 'El fallo de escritura perdió el comprobante anterior.'
        }
        $script:pruebas++
        if (@(Get-ChildItem -LiteralPath $env:UPLOAD_DIR -File).Count -ne 1) {
            throw 'La compensación no limpió el comprobante nuevo.'
        }
    } finally {
        MongoPrueba $env:MONGODB_RESERVAS_URI 'if (!db.runCommand({collMod:"reservas",validator:{}}).ok) throw Error("fallo collMod");'
    }
    Subir $url $residente.token $jpeg 'reenviado.png' 200
    $descarga = (Enviar $url GET $residente.token $null).GetAwaiter().GetResult()
    if ($descarga.Content.Headers.ContentType.MediaType -ne 'image/jpeg') { throw 'Reenvío JPEG incorrecto.' }
    $script:pruebas++
    $una = Enviar "/api/pagos/$($primera.id)/confirmar" PATCH $tesoreria.token $null
    $otra = Enviar "/api/pagos/$($primera.id)/confirmar" PATCH $tesoreria.token $null
    if ((Carrera $una $otra) -ne '200,409') { throw 'La revisión no fue exclusiva.' }
    $pagos = @(Api reservas GET /api/pagos 200 $tesoreria.token)
    if ($pagos.Count -ne 1 -or $pagos[0].estadoPago -ne 'CONFIRMADO') { throw 'Historial de pago incorrecto.' }
    $null = Api reservas PATCH "/api/reservas/$($primera.id)/rechazar-impago" 409 $admin.token

    $impaga = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 4 4)
    $null = Api reservas PATCH "/api/reservas/$($impaga.id)/aprobar" 200 $admin.token
    $null = Api reservas PATCH "/api/reservas/$($impaga.id)/rechazar-impago" 200 $admin.token
    $null = Api reservas POST /api/reservas 201 $otro.token (Solicitud $quincho 4 4)

    $invalida = Solicitud $quincho 6 6
    $invalida.fechaOperativa = $fecha.AddDays(1).ToString('yyyy-MM-dd')
    $null = Api reservas POST /api/reservas 400 $residente.token $invalida
    $invalida = Solicitud $quincho 6 6
    $invalida.inicio = ([DateTime]$invalida.inicio).ToUniversalTime().AddSeconds(1).ToString('yyyy-MM-ddTHH:mm:ssZ')
    $null = Api reservas POST /api/reservas 400 $residente.token $invalida
    $null = Api reservas POST /api/reservas 404 $residente.token (Solicitud '123456789012345678901234' 6 6)

    $historial = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 6 6)
    $null = Api reservas PATCH "/api/reservas/$($historial.id)/aprobar" 200 $admin.token
    $archivoHistorial = "/api/pagos/$($historial.id)/comprobante"
    Subir $archivoHistorial $residente.token $png 'historial.png' 200
    $null = Api reservas PATCH "/api/pagos/$($historial.id)/rechazar" 200 $tesoreria.token
    MongoPrueba $env:MONGODB_RESERVAS_URI 'if (!db.runCommand({collMod:"reservas",validator:{estado:{$ne:"RECHAZADA"}}}).ok) throw Error("fallo collMod");'
    try {
        $null = Api reservas PATCH "/api/reservas/$($historial.id)/rechazar-impago" 500 $admin.token
        $seMantiene = Api reservas GET "/api/reservas/$($historial.id)" 200 $admin.token
        if ($seMantiene.estado -ne 'APROBADA') { throw 'El fallo de impago alteró el estado.' }
        $null = Api reservas POST /api/reservas 409 $otro.token (Solicitud $quincho 6 6)
    } finally {
        MongoPrueba $env:MONGODB_RESERVAS_URI 'if (!db.runCommand({collMod:"reservas",validator:{}}).ok) throw Error("fallo collMod");'
    }
    $null = Api reservas PATCH "/api/reservas/$($historial.id)/rechazar-impago" 200 $admin.token
    $null = Api reservas GET $archivoHistorial 200 $tesoreria.token
    $null = Api reservas POST /api/reservas 201 $otro.token (Solicitud $quincho 6 6)

    $carrera = Api reservas POST /api/reservas 201 $residente.token (Solicitud $quincho 5 5)
    $null = Api reservas PATCH "/api/reservas/$($carrera.id)/aprobar" 200 $admin.token
    $una = Enviar "/api/pagos/$($carrera.id)/comprobante" POST $residente.token (Multipart $png 'carrera.png')
    $otra = Enviar "/api/reservas/$($carrera.id)/rechazar-impago" PATCH $admin.token $null
    if ((Carrera $una $otra) -ne '200,409') { throw 'Subida e impago no fueron excluyentes.' }

    $una = Enviar "/api/espacios/$quincho/estado" PATCH $admin.token (JsonHttp @{ habilitado = $false })
    $otra = Enviar /api/reservas POST $residente.token (JsonHttp (Solicitud $quincho 7 7))
    if ((Carrera $una $otra) -notin '200,201','200,409') { throw 'Carrera entre espacio y reserva incoherente.' }
    $espacioFinal = Api reservas GET "/api/espacios/$quincho" 200 $admin.token
    if ($espacioFinal.habilitado) { throw 'No se conservó la deshabilitación del espacio.' }
} finally {
    $http.Dispose()
}
