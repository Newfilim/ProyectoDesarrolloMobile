Add-Type -AssemblyName System.Net.Http
$clienteUsuarios = [Net.Http.HttpClient]::new()
function SolicitarUsuario($metodo, $ruta, $datos) {
    $req = [Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::new($metodo),
        "http://127.0.0.1:$($puertos.usuarios)$ruta")
    $req.Headers.Authorization = [Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer', $admin.token)
    $req.Content = [Net.Http.StringContent]::new(($datos | ConvertTo-Json -Compress), [Text.Encoding]::UTF8, 'application/json')
    $clienteUsuarios.SendAsync($req)
}

function VerificarCarreraUsuarios($uno, $dos, $esperados) {
    $respuestas = @($uno.GetAwaiter().GetResult(), $dos.GetAwaiter().GetResult())
    try {
        $estados = ($respuestas | ForEach-Object { [int]$_.StatusCode } | Sort-Object) -join ','
        if ($estados -notin ($esperados -split '\|')) { throw "Carrera usuarios devolvió $estados; se esperaba $esperados." }
        $script:pruebas += 2
    } finally {
        foreach ($respuesta in $respuestas) { $respuesta.Dispose() }
    }
}

try {
    $datosConcurrentes = @{ nombre = 'Concurrente'; correo = 'concurrente@zaror.cl'; contrasena = Clave; rol = 'RESIDENTE' }
    $uno = SolicitarUsuario POST /api/usuarios $datosConcurrentes
    $datosConcurrentes.correo = ' CONCURRENTE@zaror.cl '
    $dos = SolicitarUsuario POST /api/usuarios $datosConcurrentes
    VerificarCarreraUsuarios $uno $dos '201,409'
    $datosConcurrentes.rol = 'ADMINISTRADOR'
    $datosConcurrentes.correo = 'admin2@zaror.cl'
    $admin2 = Api usuarios POST /api/usuarios 201 $admin.token $datosConcurrentes
    $uno = SolicitarUsuario PATCH "/api/usuarios/$($admin2.id)/estado" @{ activo = $false }
    $dos = SolicitarUsuario PATCH "/api/usuarios/$($admin2.id)/estado" @{ activo = $false }
    VerificarCarreraUsuarios $uno $dos '200,200'
    $null = Api usuarios PATCH "/api/usuarios/$($admin2.id)/estado" 200 $admin.token @{ activo = $true }
    $uno = SolicitarUsuario PATCH "/api/usuarios/$($admin.usuario.id)/estado" @{ activo = $false }
    $dos = SolicitarUsuario PATCH "/api/usuarios/$($admin2.id)/estado" @{ activo = $false }
    VerificarCarreraUsuarios $uno $dos '200,409|200,401'
    $credenciales = @{ correo = 'admin2@zaror.cl'; contrasena = $datosConcurrentes.contrasena }
    try { $null = Api auth GET /api/auth/me 200 $admin.token }
    catch {
        if ($_.Exception.Message -notlike '*devolvió 401*') { throw }
        $remanente = Api auth POST /api/auth/login 200 '' $credenciales
        $null = Api usuarios PATCH "/api/usuarios/$($admin.usuario.id)/estado" 200 $remanente.token @{ activo = $true }
    }
    $null = Api usuarios PATCH "/api/usuarios/$($admin2.id)/estado" 200 $admin.token @{ activo = $false }
} finally {
    $clienteUsuarios.Dispose()
}
