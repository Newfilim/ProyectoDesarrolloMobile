# Zaror EA3 · Integración Android

Entrega local del 2 de diciembre de 2026. Abre la raíz `ProyectoDesarrolloMobile` en Android Studio, selecciona el módulo `app`, variante `debug`, elige `Pixel_4` y pulsa **Run**. Los cuatro servicios respondieron en sus puertos y MongoDB informó `rs0` con primario disponible en `127.0.0.1:27187`.

## Estado del proyecto

Se trabajó en `feature/backend`, inicialmente limpia y un commit por delante de `origin/feature/backend`. La autenticación Retrofit, el catálogo con Gson, INTERNET y el acceso del emulador a HTTP ya estaban en el árbol inicial. El login aún mostraba un diagnóstico, la identidad venía del repositorio demo y los movimientos y reservas se escribían en Room. Se contrastaron las rutas de los cuatro OpenAPI activos con los controladores de los módulos `*-service` y `backend/CONTRATO_API.md`. Coincidieron las rutas públicas usadas por Android.

## Ejecución desde una terminal nueva

En la raíz Android, con el JDK 21 y Android SDK configurados en esta máquina, se pueden repetir las consultas de estado y la compilación.

```powershell
mongosh 'mongodb://127.0.0.1:27187/admin?directConnection=true' --quiet --eval 'const h=db.hello();print(h.setName,h.isWritablePrimary)'
8080..8083 | ForEach-Object { (Invoke-WebRequest "http://127.0.0.1:$_/v3/api-docs").StatusCode }
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
```

Si MongoDB está detenido, en una terminal dedicada levanta la instancia existente con su directorio verificado.

```powershell
& 'C:\Program Files\MongoDB\Server\9.0\bin\mongod.exe' --port 27187 --bind_ip 127.0.0.1 --replSet rs0 --dbpath "$env:USERPROFILE\zaror\mongodb-data"
```

Si los cuatro servicios están detenidos y sus puertos están libres, abre otra terminal en la raíz y ejecuta lo siguiente. Si solo falta alguno, identifica el proceso y su terminal antes de arrancar el conjunto.

```powershell
Set-Location backend
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:UPLOAD_DIR = Join-Path $env:USERPROFILE 'zaror\comprobantes'
Remove-Item Env:ZAROR_RECUPERAR_USUARIOS -ErrorAction SilentlyContinue
.\arrancar.ps1
```

El script utiliza los JAR existentes, respeta `JWT_SECRET` e `INTERNAL_SERVICE_SECRET` del entorno o genera claves independientes en esa sesión. En perfil dev puede pedir la contraseña de semilla mediante entrada oculta. Conserva las variables privadas y los datos de la instalación. Si cambian las claves, vuelve a iniciar sesión en Android. Para terminar una ejecución propia del script se pulsa Enter en su terminal. Durante esta integración se reutilizaron los procesos existentes.

El emulador accede a `http://10.0.2.2:<puerto>/`. Auth usa 8080, usuarios 8081, espacios/reservas/pagos 8082 y finanzas 8083. Solo debug permite HTTP a los dos hosts locales previstos. Para una futura prueba USB hay que seleccionar `zarorHost=127.0.0.1` como propiedad de Gradle, recompilar debug y ejecutar `adb reverse tcp:PUERTO tcp:PUERTO` para cada uno de los cuatro puertos. Volver al valor predeterminado para Pixel. Las credenciales se introducen en el formulario del dispositivo.

## Arquitectura y decisiones de integración

- **Identidad y navegación.** `LoginViewModel` valida el formulario y delega en `SesionRepository`. Tras el POST de login, la sesión se publica solo después de comprobar identidad, rol y estado en GET `/api/auth/me`. Se usa el usuario vigente de esa respuesta. La sesión tiene expiración monotónica y una clave por inicio de sesión. Se revalida al entrar en rutas y al volver al primer plano. El grafo de navegación se construye para el rol activo. Logout, caducidad y HTTP 401 retiran la identidad. Un 403 se muestra como error de permiso.
- **Transporte.** Las interfaces suspend de Retrofit separan autenticación, usuarios, reservas/pagos y finanzas. Cada sesión tiene sus clientes protegidos, sin redirecciones ni repetición automática de escrituras. El login reutiliza el cliente público. Los DTO se convierten a modelos con ID Mongo de 24 caracteres, estados del contrato, montos Long y comprobación de campos obligatorios. Se conservan los instantes de la reserva y la fecha operativa incluso cuando el cierre cae al día siguiente.
- **Persistencia.** Room abre `zaror_cache_ea3.db`. Cada fila representa una respuesta completa, con clave compuesta de ID de cuenta, rol y recurso, fecha de actualización y contenido serializado. El reemplazo de una fila es atómico, incluso cuando el listado queda vacío. La caché de pagos guarda información de estado y la referencia relativa permitida. El binario se descarga bajo demanda. La base v4 `zaror_database` sigue separada. La aplicación conserva el DataStore `configuracion` y su clave `solo_espacios_habilitados`.
- **Sin conexión.** Con sesión aún vigente, una lectura que falla por red o indisponibilidad puede mostrar la copia de ese recurso con su fecha. Las mutaciones necesitan red y los controles del ViewModel impiden escribir desde una copia. El calendario siempre consulta la disponibilidad actual. Las cuentas de administración se leen en línea. Tras un 401/403/404 del recurso, el repositorio descarta esa copia. La verificación de login siempre necesita los servicios.
- **Consistencia.** Las mutaciones bloquean envíos simultáneos desde la pantalla y vuelven a consultar los datos. Se distingue una escritura confirmada con fallo de refresco de un resultado incierto. Tras timeout o 503 comprueba el historial, el estado o la disponibilidad antes de intentar otra escritura. El backend puede guardar un cambio y fallar al enriquecer su respuesta. Los mensajes HTTP usan el estado y el mensaje del servidor cuando está disponible.
- **Comprobantes.** La galería concede acceso al URI elegido. La cámara recibe un URI de FileProvider de la caché privada por sesión. El repositorio lee con límite de 10 MiB, comprueba tipo y dimensiones JPEG/PNG, y sube el campo multipart `archivo`. El visor descarga desde una ruta del propio servicio derivada del ID y valida la URL relativa informada por el servidor. Se deshabilitaron las cachés de imagen de Coil para estos binarios. La disponibilidad de cámara depende de la aplicación de cámara del dispositivo.
- **Presentación.** Se conservaron los componentes Compose, Material 3, tema, imágenes, calendario, formularios y paneles. Se añadieron estados de lectura/actualización y un acceso de Tesorería al informe existente. El residente ve el gráfico de balance alimentado por el resumen autorizado. El informe detallado incluye el historial de gastos para verificar los registros. Las fechas de presentación siguen en formato día/mes/año.

### Ejemplos de POO que se pueden revisar en el código

| Archivo o clase | Comportamiento |
|---|---|
| `model/Usuario.kt`, `model/Espacio.kt` | `puedeAdministrarEspacios()`, `puedeSolicitarReserva()` y `puedeRecibirPersonas()` conservan comportamiento de dominio. |
| `model/Reserva.kt`, `model/Pago.kt` | `estaPendiente()`, `estaConfirmado()` y `permiteEnvio()` expresan estados. Pago se identifica por la reserva. El contrato carece de tarifa y fecha límite. |
| `model/ReservaFormularioUiState.kt` | `seleccionar()` comprueba que los bloques estén libres y sean contiguos. El repositorio envía los extremos UTC originales al servidor. |
| `repository/SesionRepository.kt` | Encapsula el flujo mutable, publica solo lectura e inyecta el repositorio de autenticación y el reloj. Las pruebas sustituyen la interfaz `AuthApi`. |
| `viewmodel/PantallaRemotaViewModel.kt` | Comparte el estado de carga, la mutación y el refresco. Cada ViewModel implementa su lectura por composición con un repositorio específico. Las factories existentes se reutilizan para espacios, reservas, ingresos y gastos. |

## Verificación ejecutada

La cuenta residente se autenticó en el Pixel con las credenciales introducidas por el estudiante. Se observó el inicio por rol, el listado de espacios con capacidad, el resumen con importes en CLP y entradas en Mis reservas. Ninguna de esas pantallas mostraba el aviso de copia offline. Se comprobó el regreso al login al pulsar Salir.

Al separar el grafo autenticado, la primera versión del login perdió el contenedor que pintaba el fondo. Se restauró el Scaffold con el color de fondo del tema. Con el APK corregido instalado, 1.643 de 1.860 puntos muestreados en el formulario correspondían exactamente a `#202433`. La captura se procesó en memoria. Tras iniciar sesión de nuevo en ese APK, se consultó la disponibilidad real del viernes 04/12/2026 (18 bloques de 08:00 a 02:00 del sábado) y del lunes 07/12/2026 (14 bloques de 08:00 a 22:00). Se recorrieron los horarios sin enviar reservas. Se verificó que el APK instalado y el generado tienen el mismo SHA-256. El emulador quedó en Inicio del residente.

**Entorno:** Windows 11, Gradle wrapper 8.13, Oracle JDK 21.0.10, compileSdk/targetSdk 36, minSdk 24, AVD Pixel_4 API 35. Retrofit 2.11.0 y converter-gson, sin actualizar dependencias. Las fechas usan las API de fecha compatibles con minSdk 24 y la zona America/Santiago.

| Comprobación | Resultado observado |
|---|---|
| Compilación inicial del proyecto sin cambios y suite JVM previa | BUILD SUCCESSFUL. 6 pruebas previas. |
| Compilación de aplicación y APK de pruebas | `:app:assembleDebug` y `:app:assembleDebugAndroidTest` correctos. APK debug en `app/build/outputs/apk/debug/app-debug.apk`. |
| `:app:testDebugUnitTest` | 17 aprobadas. 1 básica, 3 de horarios, 2 de modelos, 8 de sesión/DTO/errores y 3 de Retrofit con respuestas HTTP en memoria. Estas últimas ejercitan 18 bloques nocturnos, un conflicto 409 con un único POST y el endpoint del historial propio. |
| `:app:lintDebug` | 0 errores, 28 advertencias. Informe local en `app/build/reports/lint-results-debug.html`. Incluye avisos de versiones, recursos y configuración existentes. |
| Instrumentación en Pixel_4 | 6 aprobadas con AndroidJUnitRunner. 1 de contexto y 5 de Room: reapertura, reemplazos concurrentes, aislamiento, independencia pagos/finanzas y copia offline con cierre de sesión. Bases de prueba aisladas. |
| HTTP real de lectura | Los cuatro OpenAPI respondieron en Windows. Desde el emulador, GET sin token a me, usuarios, espacios y resumen devolvió 401 en los cuatro puertos. |
| Backend histórico | Las 133 verificaciones HTTP y las cinco fases Swagger corresponden al trabajo previo comunicado por el estudiante. |

Para repetir la instrumentación conservando la instalación y los datos previos del emulador, se usó el runner directamente tras compilar los dos APK. Sustituye el número de serie si ADB asigna otro.

```powershell
$adbZaror = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
& $adbZaror devices -l
& $adbZaror -s emulator-5554 install -r -t app/build/outputs/apk/debug/app-debug.apk
& $adbZaror -s emulator-5554 install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
& $adbZaror -s emulator-5554 shell am instrument -w com.example.gestionpsdm.test/androidx.test.runner.AndroidJUnitRunner
& $adbZaror -s emulator-5554 shell am start -W -n com.example.gestionpsdm/.MainActivity
```

## Matriz por pantalla y rol

| Pantalla y rol | Implementado | Compilado | Probado realmente | Pendiente en aceptación |
|---|---|---|---|---|
| Login y navegación · todos | JWT, me, rol, expiración, cierre | Sí | Login residente, llegada a Inicio y salida al login en Pixel. Fondo verificado en el debug corregido. Sesión/expiración/error con dobles JVM. | Login de A/T/D, credenciales inválidas, pérdida de red y expiración con servidor real. |
| Gestión de usuarios · A | Lista, alta, edición y cambio de estado | Sí | Contrato OpenAPI y control de acceso sin token | Alta única, duplicado, edición, persistencia y último administrador. |
| Espacios · R/A | Listado, preferencia y cambio de habilitación por A | Sí | Listado real con capacidad visible en sesión R. Aislamiento de caché en Pixel. | Alternar habilitación con A y filtro tras reiniciar con R. |
| Calendario y solicitud · R | Disponibilidad diaria y POST de extremos contiguos | Sí | Pixel con backend real: viernes 18 bloques hasta las 02:00 y lunes 14 hasta las 22:00. Selección y conflicto 409 con pruebas JVM. | Crear solicitud, concurrencia entre dos residentes y cambios de estado. |
| Mis reservas · R | Endpoint propio, estado, pago y comprobante | Sí | Historial real visible en el Pixel con la cuenta R | Residentes distintos y cuenta nueva sin reservas ajenas. |
| Gestión de reservas · A | Aprobar, rechazar y rechazar por impago | Sí | Mapeo de reserva/pago en JVM | Transiciones y liberación efectiva de bloques. |
| Cámara y galería · R, revisión · T | Multipart, descarga, devolución, reenvío y confirmación | Sí | Validación de URL y permisos de dominio con dobles | Cámara, selector, archivo válido/inválido, descarga y ciclo R/T completo. |
| Finanzas · R | Resumen y gráfico de balance | Sí | Resumen real en CLP en el Pixel con R | Comparar cambios tras movimientos de prueba. |
| Ingresos y gastos · T, informe · T/D | Alta, historiales, resumen y categorías | Sí | Montos Long y DTO en JVM | Registrar movimientos controlados y comprobar totales, gráficos y permisos de D. |
| Caché y preferencias | Instantáneas por cuenta y rol, DataStore previo | Sí | Room persistente, concurrencia, aislamiento y fallo de red simulado en Pixel | Cambio de cuenta/red y persistencia del filtro desde UI. |

## Checklist manual en orden

1. Abre el emulador, verifica los servicios, entra con cada rol y sal de sesión. Revisa campos vacíos y credenciales incorrectas. Tras reiniciar el proceso debe aparecer el login. Comprueba el tema y el botón Atrás en cada panel.
2. Con A crea un residente de prueba con correo único, edita su nombre/correo y prueba duplicado. Deshabilita y vuelve a habilitar esa cuenta. Inicia sesión con ella, comprueba su historial vacío y verifica su identidad tras reiniciar. Usa una cuenta de prueba para verificar la protección del último administrador en un entorno adecuado.
3. Alterna el filtro de espacios y reinicia. Comprueba un viernes/sábado y otro día en una fecha futura. Selecciona bloques contiguos, cambia de fecha y comprueba que se borra la selección. En un escenario controlado crea dos solicitudes distintas, verifica el conflicto con otra cuenta para un horario ocupado, aprueba una y rechaza la otra. Comprueba historial y disponibilidad.
4. Usa una imagen de prueba de cámara/galería JPEG o PNG. Verifica el límite de 10 MiB, el tipo inválido y la cancelación del selector. Descarga como dueño y como T. Rechaza, reenvía y confirma. Prueba rechazo por impago en otra reserva y comprueba que un pago confirmado impide esa acción. Compara el resumen antes y después del pago.
5. Toma un resumen inicial. Con T registra un ingreso y un gasto de prueba, compara la diferencia y la categoría. Prueba monto inválido y fecha futura. D consulta el detalle, R el resumen y A accede a su panel administrativo.
6. Con una sesión validada, corta la conectividad de prueba y abre datos ya consultados. Comprueba el aviso y fecha de copia, la disponibilidad y las escrituras. Restablece la red y actualiza. Cambia de cuenta y verifica el aislamiento. Ante 409 o 503 revisa el registro antes de repetir. Usa un entorno aislado para provocar fallos de dependencias.
7. Contrasta los flujos con el diseño EA2 en el dispositivo, especialmente login, navegación por rol, calendario, gráficos y captura. Las pruebas automáticas de Android usan datos de prueba aislados para la persistencia. Las escrituras reales forman parte de esta aceptación manual.

## Inventario de cambios

Las rutas Kotlin cortas parten de `app/src/main/java/com/example/gestionpsdm/`. Las demás parten de la raíz del repositorio.

- **app**. Configuración BuildConfig y host. Modificados `build.gradle.kts`.

- **app/src/androidTest/java/com/example/gestionpsdm**. Verificación del comportamiento de la integración. Modificados `DisponibilidadReservasTest.kt`.

- **raíz**. Navegación y documentación de entrega. Modificados `MainActivity.kt`. Creados `INTEGRACION_ANDROID_EA3.md`.

- **data/local**. La base de instantáneas sustituye a las tablas de negocio demo y sus migraciones. Retirados `EspacioDao.kt`, `EspacioEntity.kt`, `EspacioMapper.kt`, `GastoDao.kt`, `GastoEntity.kt`, `GastoMapper.kt`, `IngresoDao.kt`, `IngresoEntity.kt`, `Migraciones.kt`, `PagoDao.kt`, `PagoEntity.kt`, `ReservaDao.kt`, `ReservaEntity.kt`, `ReservaMapper.kt`. Modificados `ZarorDatabase.kt`.

- **model**. Identidad Mongo, importe Long, pago embebido, fechas y datos del informe. Modificados `BloqueHorario.kt`, `Espacio.kt`, `Gasto.kt`, `Ingreso.kt`, `Pago.kt`, `Reserva.kt`, `ReservaFormularioUiState.kt`, `Usuario.kt`. Creados `InformeFinanciero.kt`.

- **remote/client**. Clientes por sesión, configuración, seguridad de transporte y mensajes de error. Modificados `RetrofitClient.kt`. Creados `ErroresApi.kt`.

- **remote/dto**. Validación y conversión de los campos de transporte. Modificados `UsuarioResponse.kt`. Creados `DatosZaror.kt`.

- **repository**. Acceso a APIs, sesión, lectura con caché y retirada de fuentes demo/locales. Modificados `AuthRemoteRepository.kt`, `EspaciosRoomRepository.kt`, `PagosRoomRepository.kt`, `ReservasRoomRepository.kt`. Retirados `EspaciosDemoRepository.kt`, `GastoRepository.kt`, `GastosRoomRepository.kt`, `IngresosRepository.kt`, `IngresosRoomRepository.kt`, `ReservasDemoRepository.kt`, `UsuariosDemoRepository.kt`. Creados `CacheRepository.kt`, `FinanzasRepository.kt`, `SesionRepository.kt`, `UsuariosRepository.kt`.

- **ui/components**. Presentar lectura, errores, gráficos y comprobantes. Modificados `GraficoGastosCategoria.kt`. Creados `PantallaRemota.kt`, `VisorComprobante.kt`.

- **ui/screens**. Conectar pantallas y formularios existentes con estados y acciones remotos. Modificados `ConsultarIngresosScreen.kt`, `EspaciosScreen.kt`, `FinanzasScreen.kt`, `GestionEspaciosScreen.kt`, `GestionReservasScreen.kt`, `GestionusuariosScreen.kt`, `InformeFinancieroScreen.kt`, `LoginScreen.kt`, `MisReservasScreen.kt`, `PanelRolScreen.kt`, `RegistrarGastoScreen.kt`, `RevisarPagosScreen.kt`, `SolicitarReservaScreen.kt`.

- **utils**. Conversión temporal y archivos privados por sesión. Modificados `ArchivoComprobante.kt`, `HorariosReserva.kt`. Creados `FechasApi.kt`.

- **viewmodel**. Carga, gestión de estados, selección, operaciones y factories. Modificados `ComprobantesViewModel.kt`, `EspaciosViewModel.kt`, `FinanzasViewModel.kt`, `GastoViewModel.kt`, `GastoViewModelFactory.kt`, `GestionReservasViewModel.kt`, `GestionUsuariosViewModel.kt`, `IngresoViewModel.kt`, `IngresoViewModelFactory.kt`, `LoginViewModel.kt`, `ReservaViewModel.kt`. Retirados `ComprobantesViewModelFactory.kt`, `FinanzasViewModelFactory.kt`. Creados `PantallaRemotaViewModel.kt`.

- **app/src/main/res/xml**. Configuración de red, FileProvider o exclusión de copias de seguridad. Modificados `backup_rules.xml`, `data_extraction_rules.xml`, `file_paths.xml`, `network_security_config.xml`.

- **app/src/test/java/com/example/gestionpsdm**. Verificación del comportamiento de la integración. Modificados `ModelosTest.kt`. Creados `IntegracionRemotaTest.kt`, `ReservasRemotasTest.kt`.

- **app/src/debug/res/xml**. Configuración de red, FileProvider o exclusión de copias de seguridad. Creados `network_security_config.xml`.

- **remote/api**. Interfaces de las rutas públicas por servicio. Creados `FinanzasApi.kt`, `ReservasApi.kt`, `UsuariosApi.kt`.

Se revisaron 50 archivos modificados, 23 retirados y 18 nuevos, incluida esta guía. HEAD observado: `c53732a`. Git mantiene los cambios Android y esta guía en el árbol de trabajo. `git status --porcelain -- backend` dio salida vacía. No se hicieron commits ni push.
