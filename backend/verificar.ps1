param([ValidateSet('A1','A2','A3')][string]$Fase = 'A3')
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$etiqueta = [Guid]::NewGuid().ToString('N')
$run = Join-Path $PSScriptRoot "run/$etiqueta"
[void](New-Item -ItemType Directory -Path $run -Force)
$procesos = @{}
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { (Get-Command java.exe).Source }
$puertos = @{}
$script:pruebas = 0

$esperadas = @{}
$grupo = ''
foreach ($linea in (Get-Content -Encoding UTF8 (Join-Path $PSScriptRoot 'CONTRATO_API.md'))) {
    if ($linea -match '^## (auth|usuarios|reservas|finanzas)-service ') {
        $grupo = $Matches[1]
        $esperadas[$grupo] = @()
    }
    if ($linea -match '^\| (GET|POST|PUT|PATCH) \| (/api/[^ |?]+)') {
        $esperadas[$grupo] += "$($Matches[1]) $($Matches[2])"
    }
}

function MongoPrueba($uri, $consulta) {
    if ($uri -notmatch '^mongodb://127\.0\.0\.1:27187/zaror_test_(usuarios|reservas|finanzas)_[a-f0-9]{32}(?:_vacia)?\?replicaSet=rs0$') {
        throw 'Se requiere una URI aislada del ensayo.'
    }
    $archivo = Join-Path $run 'verificar-mongo.js'
    [IO.File]::WriteAllText($archivo, $consulta, [Text.UTF8Encoding]::new($false))
    $salida = & mongosh $uri --quiet --file $archivo
    if ($LASTEXITCODE -ne 0) { throw "Falló la comprobación MongoDB en la base aislada." }
    $salida
}

function Clave {
    $bytes = New-Object byte[] 48
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    [Convert]::ToBase64String($bytes)
}

function Arrancar($nombre) {
    if (!$puertos.ContainsKey($nombre)) {
        $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
        $listener.Start()
        $puertos[$nombre] = $listener.LocalEndpoint.Port
        $listener.Stop()
    }
    $env:SERVER_PORT = [string]$puertos[$nombre]
    $jar = Join-Path $PSScriptRoot "$nombre-service/target/$nombre-service-1.0.0.jar"
    $procesos[$nombre] = Start-Process -FilePath $java -ArgumentList "-jar `"$jar`"" -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput (Join-Path $run "$nombre.log") -RedirectStandardError (Join-Path $run "$nombre.err.log")
    for ($i = 0; $i -lt 60; $i++) {
        if ($procesos[$nombre].HasExited) { throw "$nombre terminó; consulte $run" }
        try {
            $api = Invoke-RestMethod "http://127.0.0.1:$($puertos[$nombre])/v3/api-docs" -TimeoutSec 2
            $operaciones = @(
                foreach ($ruta in $api.paths.PSObject.Properties) {
                    foreach ($op in ($ruta.Value.PSObject.Properties | Where-Object Name -In 'get','post','put','patch','delete')) {
                        "$($op.Name.ToUpperInvariant()) $($ruta.Name)"
                        $estado = if ($op.Name -eq 'post' -and $ruta.Name -in '/api/usuarios','/api/reservas','/api/ingresos','/api/gastos') { '201' } else { '200' }
                        if ($op.Value.responses.PSObject.Properties.Name -notcontains $estado) {
                            throw "OpenAPI incorrecto en $nombre, falta respuesta $estado para $($ruta.Name)"
                        }
                    }
                }
            )
            if (Compare-Object @($esperadas[$nombre] | Sort-Object) @($operaciones | Sort-Object)) {
                throw "OpenAPI incorrecto en $nombre, rutas o métodos distintos al contrato"
            }
            return
        } catch {
            if ($_.Exception.Message -like 'OpenAPI incorrecto*') { throw }
            Start-Sleep -Milliseconds 500
        }
    }
    throw "Tiempo de espera al arrancar $nombre; consulte $run"
}

function Detener($nombre) {
    $proceso = $procesos[$nombre]
    if ($proceso -and !$proceso.HasExited) { Stop-Process -InputObject $proceso; $proceso.WaitForExit() }
}

function Api($servicio, $metodo, $ruta, $esperado, $token = '', $datos = $null) {
    $opciones = @{ Uri = "http://127.0.0.1:$($puertos[$servicio])$ruta"; Method = $metodo;
        UseBasicParsing = $true; TimeoutSec = 12 }
    if ($token) { $opciones.Headers = @{ Authorization = "Bearer $token" } }
    if ($null -ne $datos) {
        $opciones.Body = [Text.Encoding]::UTF8.GetBytes(($datos | ConvertTo-Json -Compress -Depth 8))
        $opciones.ContentType = 'application/json'
    }
    try {
        $respuesta = Invoke-WebRequest @opciones
        $estado = [int]$respuesta.StatusCode
    } catch {
        if (!$_.Exception.Response) { throw }
        $estado = [int]$_.Exception.Response.StatusCode
    }
    if ($estado -ne $esperado) { throw "$metodo $ruta devolvió $estado, se esperaba $esperado" }
    $script:pruebas++
    if ($respuesta -and $respuesta.Headers['Content-Type'] -like 'application/json*') {
        if ($respuesta.Content -match '"contrasenaHash"') { throw "La respuesta expuso un hash" }
        foreach ($elemento in (ConvertFrom-Json $respuesta.Content)) { $elemento }
    }
}

function Login($correo, $estado = 200, $clave = $env:ZAROR_DEMO_PASSWORD) {
    Api auth POST /api/auth/login $estado '' @{ correo = $correo; contrasena = $clave }
}

$variables = @('JWT_SECRET','INTERNAL_SERVICE_SECRET','ZAROR_DEMO_PASSWORD','SPRING_PROFILES_ACTIVE',
    'SERVER_PORT','USUARIOS_SERVICE_URL','MONGODB_USUARIOS_URI','MONGODB_RESERVAS_URI',
    'MONGODB_FINANZAS_URI','UPLOAD_DIR','ZAROR_RECUPERAR_USUARIOS','ZAROR_RECUPERAR_RESERVAS','ZAROR_RECUPERAR_FINANZAS')
$originales = @{}
foreach ($variable in $variables) { $originales[$variable] = [Environment]::GetEnvironmentVariable($variable, 'Process') }
$env:ZAROR_RECUPERAR_USUARIOS = 'false'
$env:ZAROR_RECUPERAR_RESERVAS = 'false'
$env:ZAROR_RECUPERAR_FINANZAS = 'false'
$env:JWT_SECRET = Clave
$env:INTERNAL_SERVICE_SECRET = Clave
$env:ZAROR_DEMO_PASSWORD = Clave
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:MONGODB_USUARIOS_URI = "mongodb://127.0.0.1:27187/zaror_test_usuarios_${etiqueta}?replicaSet=rs0"
$env:MONGODB_RESERVAS_URI = "mongodb://127.0.0.1:27187/zaror_test_reservas_${etiqueta}?replicaSet=rs0"
$env:MONGODB_FINANZAS_URI = "mongodb://127.0.0.1:27187/zaror_test_finanzas_${etiqueta}?replicaSet=rs0"
$env:UPLOAD_DIR = Join-Path $run 'comprobantes'
try {
    Arrancar usuarios
    $env:USUARIOS_SERVICE_URL = "http://127.0.0.1:$($puertos.usuarios)"
    Arrancar auth
    $admin = Login 'admin@zaror.cl'
    $residente = Login 'residente@zaror.cl'
    $tesoreria = Login 'tesoreria@zaror.cl'
    $directiva = Login 'directiva@zaror.cl'
    $null = Login 'admin@zaror.cl' 401 (Clave)
    $null = Api auth GET /api/auth/me 401
    $null = Api auth GET /api/auth/me 401 'invalido'
    $null = Api auth GET /api/auth/me 200 $admin.token
    $null = Api usuarios GET /api/usuarios 403 $residente.token
    $null = Api usuarios GET "/internal/usuarios/$($admin.usuario.id)" 401 $admin.token
    $usuarios = @(Api usuarios GET /api/usuarios 200 $admin.token)
    if ($usuarios.Count -ne 4) { throw 'La semilla debe contener cuatro usuarios.' }
    $null = Api usuarios PATCH "/api/usuarios/$($admin.usuario.id)/estado" 409 $admin.token @{ activo = $false }
    $datos = @{ nombre = 'Cuenta de prueba'; correo = 'nueva@zaror.cl'; contrasena = Clave; rol = 'RESIDENTE' }
    $nuevo = Api usuarios POST /api/usuarios 201 $admin.token $datos
    $datos.correo = ' NUEVA@zaror.cl '
    $null = Api usuarios POST /api/usuarios 409 $admin.token $datos
    $null = Api usuarios PUT "/api/usuarios/$($nuevo.id)" 200 $admin.token @{ nombre = 'Editado'; correo = 'editado@zaror.cl' }
    Detener usuarios
    $null = Api auth GET /api/auth/me 503 $admin.token
    Arrancar usuarios
    $editado = Login 'editado@zaror.cl' 200 $datos.contrasena
    if ($editado.usuario.id -ne $nuevo.id -or $editado.usuario.nombre -ne 'Editado') { throw 'El usuario editado no persistió.' }
    $null = Api usuarios PATCH "/api/usuarios/$($nuevo.id)/estado" 200 $admin.token @{ activo = $false }
    $null = Api auth GET /api/auth/me 401 $editado.token
    $null = Login 'editado@zaror.cl' 401 $datos.contrasena
    . (Join-Path $PSScriptRoot 'pruebas/usuarios-concurrencia.ps1')
    if ($Fase -eq 'A3') { Arrancar finanzas }
    if ($Fase -ne 'A1') { . (Join-Path $PSScriptRoot 'pruebas/reservas.ps1') }
    if ($Fase -eq 'A3') { . (Join-Path $PSScriptRoot 'pruebas/finanzas.ps1') }
    foreach ($nombre in @($procesos.Keys)) { Detener $nombre }
    foreach ($archivo in (Get-ChildItem -LiteralPath $run -Filter '*.log')) {
        $contenido = [IO.File]::ReadAllText($archivo.FullName)
        if ($contenido.Contains($env:JWT_SECRET) -or $contenido.Contains($env:INTERNAL_SERVICE_SECRET) -or
            $contenido.Contains($env:ZAROR_DEMO_PASSWORD) -or $contenido -match '\$2[aby]\$\d{2}\$[./A-Za-z0-9]{53}') {
            throw 'Se detectó un secreto en los registros de la prueba.'
        }
    }
    Write-Output "$Fase PASS. $script:pruebas respuestas HTTP verificadas. Ejecución $etiqueta"
} finally {
    try {
        foreach ($nombre in @($procesos.Keys)) { Detener $nombre }
    } finally {
        foreach ($variable in $variables) {
            [Environment]::SetEnvironmentVariable($variable, $originales[$variable], 'Process')
        }
    }
}
