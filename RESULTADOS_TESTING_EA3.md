# Resultados de pruebas Android EA3

**La suite JVM cubre 605 de las 748 líneas de lógica (80,88 %).** Las 65 pruebas aprobaron en la ejecución final del 2 de diciembre de 2026. Se conservaron las 31 originales y se añadieron 34. El umbral del 80 % requería 599 líneas cubiertas. El mayor aumento se produjo en los ViewModels, que pasaron de 15 a 251 líneas cubiertas.

## Alcance y entorno

Worktree `C:\Users\crist\zaror-testing-worktree`, rama `feature/ea3-testing`, commit base `6d41897121174ea13bf1ea119384492904c0dd4f`. Windows, PowerShell, JDK 21.0.10, Gradle Wrapper 8.13, AGP 8.13.2, Kotlin 2.0.21, Android SDK 36 y Kover 0.9.8. La suite utiliza las versiones del proyecto de Kotest 5.9.1, MockK 1.13.13, kotlinx-coroutines-test 1.9.0, JUnit 4.13.2, Vintage 5.10.2 y Platform Launcher 1.10.2. La instrumentación usa AndroidX JUnit 1.3.0 y Compose UI Test con la BOM 2024.09.00. Los contratos ejercitados corresponden a Retrofit 2.11.0 y Room 2.8.5.

Se ejecutó Gradle con la caché existente y `--offline`. Las pruebas nuevas usan datos sintéticos, respuestas HTTP construidas en memoria y dobles de APIs, DAO o repositorios. Las pruebas JVM que sustituyen Main usan el planificador de `runTest`, con la ejecución secuencial predeterminada. El helper cancela el scope del ViewModel antes de restaurar Main. Las operaciones reales sobre `Dispatchers.IO` se esperan mediante sus funciones suspendidas.

## Ejecución y cobertura

| Suite | Casos | Aprobadas | Fallidas | Errores | Omitidas | Evidencia |
|---|---:|---:|---:|---:|---:|---|
| JVM base | 31 | 31 | 0 | 0 | 0 | 8 XML de suites JUnit |
| JVM final | 65 | 65 | 0 | 0 | 0 | 14 XML de suites JUnit, tras forzar la repetición |
| Android base | 9 | — | — | — | — | Casos existentes. El estudiante reportó 9/9 antes del encargo |
| Android final | 11 | — | — | — | — | 9 existentes y 2 nuevos compilados en el APK de instrumentación. Ejecución pendiente |

El indicador de lógica suma los contadores directos de los seis paquetes exactos bajo `com/example/gestionpsdm/`. Cada fracción muestra unidades cubiertas sobre cubiertas más omitidas por cobertura (`missed`). La fila global usa los contadores directos del informe completo. Incluye interfaz, navegación, código raíz y persistencia local. Kover mide la suite JVM de debug. La instrumentación, el backend y las pruebas manuales quedan fuera de ambas cifras.

| Paquete o alcance | Líneas base | Líneas final | Ramas base | Ramas final |
|---|---:|---:|---:|---:|
| model | 82/127 (64,57 %) | 124/127 (97,64 %) | 37/52 (71,15 %) | 50/52 (96,15 %) |
| utils | 56/75 (74,67 %) | 56/75 (74,67 %) | 29/50 (58,00 %) | 33/50 (66,00 %) |
| remote/client | 17/46 (36,96 %) | 23/46 (50,00 %) | 31/64 (48,44 %) | 52/64 (81,25 %) |
| remote/dto | 39/57 (68,42 %) | 57/57 (100,00 %) | 23/42 (54,76 %) | 29/42 (69,05 %) |
| repository | 47/132 (35,61 %) | 94/132 (71,21 %) | 17/80 (21,25 %) | 44/80 (55,00 %) |
| viewmodel | 15/311 (4,82 %) | 251/311 (80,71 %) | 3/178 (1,69 %) | 118/178 (66,29 %) |
| Lógica | 256/748 (34,22 %) | 605/748 (80,88 %) | 140/466 (30,04 %) | 326/466 (69,96 %) |
| Global | 257/3568 (7,20 %) | 606/3568 (16,98 %) | 140/969 (14,45 %) | 326/969 (33,64 %) |

| Medición | JVM aprobadas | Líneas de lógica | Líneas globales |
|---|---:|---:|---:|
| Base | 31 | 256/748 (34,22 %) | 257/3568 (7,20 %) |
| Modelos, fechas y errores | 39 | 285/748 (38,10 %) | 286/3568 (8,02 %) |
| Repositorios | 51 | 354/748 (47,33 %) | 355/3568 (9,95 %) |
| Formularios financieros | 57 | 513/748 (68,58 %) | 514/3568 (14,41 %) |
| Reserva y pantallas por rol | 65 | 605/748 (80,88 %) | 606/3568 (16,98 %) |
| Repetición final y ensamblado | 65 | 605/748 (80,88 %) | 606/3568 (16,98 %) |

## Archivos y casos nuevos

Los enlaces apuntan al código de cada caso. Las filas siguen el orden de las pruebas dentro de su archivo.

### Modelos, calendario y errores de API

[ContratosDominioTest.kt](app/src/test/java/com/example/gestionpsdm/ContratosDominioTest.kt) contiene ocho casos. Usa modelos, DTO y excepciones reales construidos con datos sintéticos.

| Caso | Dependencia o entrada controlada | Aserción principal |
|---|---|---|
| Monto y categoría de gasto | DTO con un peso y fecha bisiesta | La conversión conserva los campos, reconoce mejoras y distingue un peso, cero y un importe negativo. |
| Envío y confirmación de comprobantes | Los cuatro estados y una ruta de reserva | Solo pendiente y rechazado permiten envío. Solo confirmado se considera confirmado. |
| Permiso para solicitar | Residente inactivo y otros tres roles activos | Todos quedan sin permiso de solicitud. |
| Fechas canónicas | Día bisiesto, fecha imposible, formato ambiguo y sufijo en UTC | Se obtiene la fecha ISO exacta y se rechazan las entradas inválidas según cada API. |
| Selección discontinua | Dos bloques libres separados por un hueco | La selección previa se conserva y el rango completo figura como no disponible. |
| Disponibilidad remota | Bloque pasado, intervalo de duración cero y disponibilidad ausente | El pasado queda bloqueado y las respuestas incompletas o de duración cero se rechazan. |
| Contenido Retrofit | Respuesta exitosa sin cuerpo y respuesta HTTP 401 | Una carece de contenido obligatorio y la otra propaga una excepción con código 401. |
| Avisos de servicio | Siete códigos HTTP sin mensaje, archivo inválido y respuesta incompatible | El usuario recibe el aviso específico de cada situación. |

### Finanzas y caché

[RepositoriosFinanzasCacheTest.kt](app/src/test/java/com/example/gestionpsdm/RepositoriosFinanzasCacheTest.kt) ejercita los repositorios reales con `FinanzasApi`, `CacheDao` y la comprobación de sesión simulados.

| Caso | Condición simulada | Aserción principal |
|---|---|---|
| Resumen | Ingresos menores que gastos | Conserva el balance negativo, consulta únicamente los totales y guarda bajo cuenta, rol y recurso correctos. |
| Informe detallado | Totales, dos movimientos y una categoría | Se obtiene el informe completo con monto superior a Int, fechas legibles y categoría. |
| Registros manuales | API de ingresos y gastos | Cada alta se envía una vez con descripción recortada y fecha ISO. Cada lista se guarda bajo su propia clave. |
| Desconexión | IOException y copia JSON con fecha conocida | Devuelve el contenido y la fecha de la copia exacta sin sobrescribirla. |
| Permiso revocado | HTTP 403 | Retira solo esa entrada y propaga el rechazo sin leer una copia. |
| Sesión terminada durante la lectura | La primera validación pasa y la segunda falla | El error llega al llamador y el DAO no recibe la respuesta tardía. |

[OperacionesRemotasTest.kt](app/src/test/java/com/example/gestionpsdm/OperacionesRemotasTest.kt) contiene seis casos de contratos de repositorio.

| Caso | Dependencia simulada | Aserción principal |
|---|---|---|
| Revalidar una cuenta inactiva | AuthApi, reloj fijo | Login consulta la identidad y una revalidación posterior cierra la sesión al detectar la cuenta deshabilitada. |
| Revalidar ante errores HTTP | AuthApi devuelve 503 y después 401 | Se conserva la sesión frente a 503 y se cierra frente a 401. Ambos códigos llegan al llamador. |
| Deshabilitar un espacio | ReservasApi devuelve una capacidad ausente | Se envía el ID con habilitado en falso una sola vez y se rechaza la respuesta incompleta. |
| Alta, edición y desactivación | UsuariosApi | Se envían los tres cuerpos y el ID correspondientes, en orden, una sola vez cada uno. |
| Descargar comprobante | ReservasApi entrega tres bytes sintéticos | Se bloquea la ruta ajena a la reserva y una única descarga válida devuelve los mismos bytes. |
| Confirmar y rechazar un pago | ReservasApi devuelve pagos embebidos | Cada decisión invoca una sola vez su endpoint de revisión. |

### Formularios y operaciones asíncronas

[PruebaViewModel.kt](app/src/test/java/com/example/gestionpsdm/PruebaViewModel.kt) prepara y libera Main para los casos con corrutinas. [FormulariosFinanzasTest.kt](app/src/test/java/com/example/gestionpsdm/FormulariosFinanzasTest.kt) usa un FinanzasRepository simulado en sus seis casos.

| Caso | Condición simulada | Aserción principal |
|---|---|---|
| Gasto vacío | Ninguna respuesta remota | Aparecen los cuatro errores y el repositorio no recibe llamadas. |
| Corrección de campos | Monto fraccionario o cero, fecha imposible o futura | La edición limpia el error del campo corregido y la validación distingue las causas restantes. |
| Gasto en curso | Escritura confirmada y lista actualizada | Se bloquean edición y doble envío, se conserva el monto Long y se limpia el formulario al confirmar. |
| Error de gasto | Escritura incierta y refresco desde copia | Se conservan los datos editados, se muestra el aviso y se bloquea escribir otra vez sobre datos guardados. |
| Ingreso inválido | Seis combinaciones inválidas | El callback devuelve el error correspondiente sin acceder al repositorio. |
| Ingreso concurrente | Carga fresca y una escritura exitosa | El callback distingue datos aún sin cargar, operación ocupada y éxito. Solo se envía un ingreso. |

[SolicitudesReservaTest.kt](app/src/test/java/com/example/gestionpsdm/SolicitudesReservaTest.kt) usa un ReservasRoomRepository simulado. Las instancias de bloque llevan extremos UTC explícitos.

| Caso | Condición simulada | Aserción principal |
|---|---|---|
| Cambio rápido de fecha | La respuesta del día anterior se retiene con CompletableDeferred | Al llegar tarde no reemplaza la nueva fecha. Quitar la fecha limpia la lista. |
| Reserva de dos horas | Calendario fresco y luego ocupado | Una doble pulsación genera una solicitud con los extremos UTC exactos. Se refrescan historial y disponibilidad y se limpia la selección. |
| Escritura incierta | Pérdida de conexión y lectura del historial desde caché | El callback pide verificar Mis reservas y no se reenvía la solicitud. |
| Bloque ya iniciado | Falla de calendario, recuperación e historial inaccesible | Desaparece el primer error y se avisa que el bloque comenzó sin enviar una solicitud. |

[PantallasPorRolTest.kt](app/src/test/java/com/example/gestionpsdm/PantallasPorRolTest.kt) comprueba cuatro flujos de presentación.

| Caso | Dependencia simulada | Aserción principal |
|---|---|---|
| Edición de credenciales | Formulario vacío, sin red | Cada edición elimina solo su error y se conserva el otro campo. |
| Administración de reservas | ReservasRoomRepository, fallo al rechazar impago | Aprobar, rechazar y rechazar por impago invocan operaciones distintas y entregan los tres resultados esperados. |
| Tesorería confirma comprobante | PagosRoomRepository y ReservasRoomRepository | Confirma una vez, refresca la bandeja y no consulta el historial personal. |
| Residente adjunta y descarga | Los dos repositorios, URI simulada y bytes sintéticos | Refresca su propia reserva tras subir, conserva el comprobante en revisión y recupera los bytes. |

### Interfaz instrumentada

[PanelRolScreenTest.kt](app/src/androidTest/java/com/example/gestionpsdm/PanelRolScreenTest.kt) añade dos pruebas JUnit4 de Compose con un callback de navegación en memoria. La primera verifica que directiva abre el informe y carece de las acciones de registrar gastos y revisar comprobantes. La segunda verifica que tesorería abre los ingresos manuales y carece de la acción de gestionar usuarios. Se compiló el archivo junto con las nueve pruebas previas.

## Reproducción y evidencia

Comandos desde la raíz del worktree. La variable del SDK se fijó únicamente para el proceso de Gradle. En la base y tras cada bloque se ejecutó el primer comando de Gradle. En el cierre se forzó la tarea JVM con `--rerun` y se ensamblaron ambos APK.

```powershell
$env:ANDROID_HOME = Join-Path $env:USERPROFILE 'AppData/Local/Android/Sdk'
.\gradlew.bat --offline :app:testDebugUnitTest :app:koverXmlReportDebug :app:koverHtmlReportDebug
.\gradlew.bat --offline :app:testDebugUnitTest --rerun :app:koverXmlReportDebug :app:koverHtmlReportDebug :app:assembleDebug :app:assembleDebugAndroidTest
```

La comprobación inicial usó `Get-Location`, `git branch --show-current`, `git rev-parse HEAD`, `git worktree list` y `git status --short`. La revisión final incluyó `git status --short --untracked-files=all`, `git diff --stat` y `git diff --cached --stat`. Los cambios entregables son los ocho archivos Kotlin enlazados y este informe. Todos son nuevos y quedaron sin staging. El XML y el HTML se regeneran en directorios ignorados.

| Evidencia de esta ejecución | Ruta desde el worktree |
|---|---|
| Kover debug | [XML](app/build/reports/kover/reportDebug.xml) · [HTML](app/build/reports/kover/htmlDebug/index.html) |
| Resultados JVM | [HTML](app/build/reports/tests/testDebugUnitTest/index.html) · [directorio de XML JUnit](app/build/test-results/testDebugUnitTest/) |
| APK de la app | `app/build/outputs/apk/debug/app-debug.apk` |
| APK de instrumentación | `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk` |

El siguiente cálculo permite auditar el agregado desde la raíz en PowerShell.

```powershell
[xml]$informe = Get-Content -Raw app/build/reports/kover/reportDebug.xml
$paquetes = 'model','utils','remote/client','remote/dto','repository','viewmodel'
foreach ($tipo in 'LINE','BRANCH') {
    $cubiertas = 0
    $perdidas = 0
    foreach ($nombre in $paquetes) {
        $ruta = "package[@name='com/example/gestionpsdm/$nombre']/counter[@type='$tipo']"
        $contadores = $informe.report.SelectNodes($ruta)
        if ($contadores.Count -ne 1) { throw "Contador ausente o duplicado para $nombre ($tipo)" }
        $cubiertas += [int]$contadores[0].covered
        $perdidas += [int]$contadores[0].missed
    }
    $total = $cubiertas + $perdidas
    "$tipo $cubiertas/$total = $([math]::Round(100.0 * $cubiertas / $total, 2)) %"
}
```

## Pendientes y límites de la medición

- **Dispositivo.** El AVD Pixel 4 tenía un bloqueo de uso. Había un perfil Medium Phone instalado, sin autorización para arrancarlo. Ambos APK se compilaron sin instalar la app ni iniciar un AVD. Para verificar los 11 casos cuando el único dispositivo conectado sea uno independiente autorizado, ejecutar `.\gradlew.bat --offline :app:connectedDebugAndroidTest` y revisar `app/build/reports/androidTests/connected/`.
- **Cobertura pendiente.** Quedan 143 líneas de lógica sin cubrir. Entre ellas están la captura con FileProvider, la validación de imágenes con BitmapFactory, preferencias con DataStore, los interceptores privados de RetrofitClient y flujos de login y gestión de usuarios que necesitan el patrón de correo real de Android. Las pruebas JVM ejercitan la regla de ruta de descarga y los errores HTTP con datos en memoria. La instrumentación existente cubre escenarios de Room y del formulario de login cuando se ejecuta en dispositivo.
- **Defectos.** Las pruebas ejecutadas no revelaron defectos reproducibles del código funcional. El alcance corresponde al commit indicado. La integración posterior de Open-Meteo requerirá una nueva medición con los denominadores de esa revisión.
