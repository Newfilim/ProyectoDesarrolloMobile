$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { (Get-Command java.exe).Source }
$servicios = [ordered]@{ usuarios = 8081; auth = 8080; reservas = 8082; finanzas = 8083 }

function Nueva-Clave {
    $bytes = New-Object byte[] 48
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    [Convert]::ToBase64String($bytes)
}

foreach ($servicio in $servicios.Keys) {
    $puerto = $servicios[$servicio]
    $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, $puerto)
    try { $listener.Start() }
    catch { throw "El puerto $puerto no está disponible. Identifica su proceso antes de continuar." }
    finally { $listener.Stop() }
    if (!(Test-Path "$servicio-service/target/$servicio-service-1.0.0.jar" -PathType Leaf)) {
        throw "Falta el JAR de $servicio. Ejecuta .\mvnw.cmd verify."
    }
}

if (!$env:JWT_SECRET) { $env:JWT_SECRET = Nueva-Clave }
if (!$env:INTERNAL_SERVICE_SECRET) { $env:INTERNAL_SERVICE_SECRET = Nueva-Clave }
if ($env:JWT_SECRET -ceq $env:INTERNAL_SERVICE_SECRET) { throw 'Configura dos secretos independientes.' }
if (!$env:SPRING_PROFILES_ACTIVE) { $env:SPRING_PROFILES_ACTIVE = 'dev' }
if (!$env:USUARIOS_SERVICE_URL) { $env:USUARIOS_SERVICE_URL = 'http://127.0.0.1:8081' }
if (!$env:UPLOAD_DIR) { throw 'Configura UPLOAD_DIR con una ruta privada absoluta.' }
$dev = ($env:SPRING_PROFILES_ACTIVE -split ',') -contains 'dev'
if ($dev -and !$env:ZAROR_DEMO_PASSWORD) {
    $segura = Read-Host 'Contraseña de semilla si las cuentas aún no existen' -AsSecureString
    $env:ZAROR_DEMO_PASSWORD = [Net.NetworkCredential]::new('', $segura).Password
    $segura.Dispose()
}
$run = Join-Path $PSScriptRoot ('run/' + [Guid]::NewGuid().ToString('N'))
[void](New-Item -ItemType Directory -Path $run -Force)
$propios = @()
try {
    foreach ($servicio in $servicios.Keys) {
        $puerto = $servicios[$servicio]
        $jar = Join-Path $PSScriptRoot "$servicio-service/target/$servicio-service-1.0.0.jar"
        $proceso = Start-Process -FilePath $java -ArgumentList "-jar `"$jar`" --server.port=$puerto" -PassThru -WindowStyle Hidden `
            -RedirectStandardOutput (Join-Path $run "$servicio.log") -RedirectStandardError (Join-Path $run "$servicio.err.log")
        $propios += $proceso
        $listo = $false
        for ($i = 0; $i -lt 60; $i++) {
            if ($proceso.HasExited) { throw "$servicio terminó. Consulta $run." }
            $tcp = [Net.Sockets.TcpClient]::new()
            try {
                $tcp.Connect('127.0.0.1', $puerto)
                $listo = $true
                break
            } catch {
                Start-Sleep -Milliseconds 500
            } finally {
                $tcp.Dispose()
            }
        }
        if (!$listo) { throw "$servicio no abrió su puerto. Consulta $run." }
        Write-Output "$servicio en 127.0.0.1:$puerto (PID $($proceso.Id))"
    }
    Write-Output "Registros en $run"
    [void](Read-Host 'Pulsa Enter para detener los procesos de esta ejecución')
} finally {
    foreach ($proceso in $propios) {
        if (!$proceso.HasExited) { Stop-Process -InputObject $proceso }
    }
}
