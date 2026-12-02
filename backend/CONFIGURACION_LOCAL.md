# Configuración local en Windows

Requisitos: JDK 21, PowerShell 5.1 o posterior, y MongoDB en el replica set existente. Maven Wrapper descarga su distribución oficial la primera vez. Abre PowerShell en `backend/`.

```powershell
java -version
.\mvnw.cmd -v
mongosh 'mongodb://127.0.0.1:27187/admin?directConnection=true' --eval 'db.hello()'
Get-NetTCPConnection -State Listen | Where-Object LocalPort -In 8080,8081,8082,8083
```

Comprueba `setName: rs0` e `isWritablePrimary: true`. Si MongoDB está detenido, inicia en otra terminal la instancia existente. Conserva el directorio, replica set y puerto configurados.

```powershell
& 'C:\Program Files\MongoDB\Server\9.0\bin\mongod.exe' --port 27187 --bind_ip 127.0.0.1 --replSet rs0 --dbpath "$env:USERPROFILE\zaror\mongodb-data"
```

Si el monolito ocupa 8080, detenlo con su propio procedimiento antes de iniciar auth-service. Mantén el servicio de MongoDB de 27017 operativo.

## Primera puesta en marcha

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:UPLOAD_DIR = Join-Path $env:LOCALAPPDATA 'Zaror\comprobantes'
.\mvnw.cmd verify
.\arrancar.ps1
```

Configura la ruta JDK y usa un directorio privado fuera del repositorio y de OneDrive para los comprobantes. `arrancar.ps1` genera claves aleatorias si faltan, conserva ambas variables si ya existen y pide la contraseña de semilla con entrada oculta. Usa al menos ocho caracteres y hasta 72 bytes UTF-8. Mantén claves en la misma sesión entre reinicios para conservar JWT vigentes. Si administras secretos externamente, proporciona `JWT_SECRET` e `INTERNAL_SERVICE_SECRET` distintos, de al menos 32 bytes y 32 caracteres respectivamente. Las claves generadas por el script tienen 48 bytes de entropía. `configuracion.env.example` enumera las variables.

El script arranca usuarios antes de sus consumidores. Pulsa Enter para detener solo los procesos iniciados por esa invocación. También puedes iniciar cada JAR en una terminal con las mismas variables disponibles y detenerlo con Ctrl+C. Ejemplo para usuarios:

```powershell
java -jar .\usuarios-service\target\usuarios-service-1.0.0.jar
```

Usa los JAR equivalentes en `auth-service`, `reservas-service` y `finanzas-service`. Swagger de cada JAR en perfil dev se puede abrir desde su puerto en `/swagger-ui/index.html`. Los servicios escuchan en 127.0.0.1 por defecto.

## Semilla y recuperación

Una base nueva recibe datos demo en `dev`. Las cuentas son `residente@zaror.cl`, `admin@zaror.cl`, `tesoreria@zaror.cl` y `directiva@zaror.cl`, con la contraseña externa de la primera siembra. Editar una cuenta y reiniciar conserva sus datos.

Si un arranque incompleto dejó colecciones vacías, confirma la URI y que todas las colecciones de esa base estén vacías. Activa únicamente `ZAROR_RECUPERAR_USUARIOS=true`, `ZAROR_RECUPERAR_RESERVAS=true` o `ZAROR_RECUPERAR_FINANZAS=true`, según corresponda, inicia la aplicación en dev y retira la variable tras el éxito. Si existen datos, la recuperación falla sin sobrescribir documentos. Revisa cualquier semilla parcial manualmente. Las bases de aplicación son `zaror_usuarios_db`, `zaror_reservas_db` y `zaror_finanzas_db`.

## Pruebas

Después de compilar, ejecuta ` .\verificar.ps1 A1 `, ` .\verificar.ps1 A2 ` o ` .\verificar.ps1 A3 `. Cada ejecución genera secretos efímeros, bases `zaror_test_*` con sufijo aleatorio, puertos dinámicos y un directorio aislado en `run/`. El script deja las bases de prueba para inspección y detiene exclusivamente sus procesos Java.
