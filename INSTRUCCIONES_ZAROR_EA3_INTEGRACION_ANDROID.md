# ZAROR EA3 — Integración exclusiva Android ↔ backend

**Fecha:** 02/12/2026. **Modo:** Codex local, Windows, repositorio de trabajo del estudiante.

**Resultado obligatorio:** proyecto Android existente realmente modificado, compilable y conectado a los cuatro microservicios existentes, listo para comenzar pruebas funcionales manuales. No entregar solo análisis, fragmentos, propuestas ni un proyecto nuevo. Este documento es autocontenido para el encargo; sustituye las instrucciones anteriores en lo relativo al alcance de esta ejecución. El código y contrato REST del backend ya validado prevalecen sobre ejemplos de rutas/DTO aquí incluidos. No asumir que el estado local coincide exactamente con una conversación previa: inspeccionarlo.

## 1. Alcance autorizado y límites

Proyecto: Junta de Vecinos Población Zaror, Android Kotlin, Jetpack Compose, Material 3, MVVM, Room, DataStore; repositorio `Newfilim/ProyectoDesarrolloMobile`. El estudiante proporcionará la ruta de su copia local y, si procede, acceso al repositorio. Trabajar directamente en esa copia y rama seleccionadas por el estudiante. El backend debe estar en `backend/` dentro de la raíz Android o en la carpeta existente que el estudiante indique expresamente; no generar otro backend ni clonar el repo encima de la copia local.

Autorizado: inspeccionar el proyecto completo, modificar los archivos Android necesarios para integrar todos sus flujos con los servicios, adaptar dependencias/configuración Android estrictamente necesarias, agregar pruebas pertinentes y documentación mínima de ejecución e integración. Conservar la sintaxis, organización, nombres en español y estilo de programación existentes en la medida compatible con un código correcto. Reutilizar componentes en lugar de crear pantallas paralelas. Mantener Gradle y Maven independientes.

**Prohibido:** commit, push, merge, PR, checkout/switch, reset, clean, stash, rebase, restauraciones masivas o cambio de rama; no sobrescribir cambios ajenos ni los cambios sin commit del estudiante. No desplegar en AWS, Docker remoto, Internet ni contratar servicios. No crear API Gateway, monolito, JPA/Hibernate, nuevas APIs de negocio, refresh tokens, roles ni funcionalidades inventadas. No implementar Open-Meteo en esta ejecución, no firmar/generar APK release, no hacer informe final, PPT ni preparar defensa. No actualizar versiones de herramientas o dependencias sin necesidad demostrada. No almacenar secretos en el código, Git, APK, logs o documentos. No modificar el código Java, contratos, POM, persistencia, scripts de arranque ni seguridad del backend validado: si aparece un bloqueo real del servidor, diagnosticarlo, documentar evidencia y completar las partes independientes; proponer el cambio mínimo aparte, sin aplicarlo sin autorización. Los ajustes locales de ejecución son permitidos mediante variables de entorno no versionadas. No modificar base de datos real con pruebas automáticas destructivas.

No añadir un nuevo diseño visual. Mantener tema, paleta, tipografías, recursos, navegación, formularios, calendario, gráficos, cámara/galería, botones, pantallas por rol y UX ya existentes. Solo se permiten ajustes mínimos necesarios para mostrar carga, error, vacío, permisos, estados reales y resultados de red. El estudiante debe poder entender y defender el código: evitar frameworks o abstracciones innecesarias; mantener Retrofit, Gson, corrutinas, Room, DataStore, MVVM. No añadir Hilt, Koin, Ktor, RxJava, otra librería JSON ni otro ORM.

### Requisito transversal: programación orientada a objetos (POO)

La POO fue un criterio importante en la evaluación anterior. Preservarla explícitamente en toda la integración, no solo conservar la apariencia de las pantallas. Mantener las clases de dominio existentes y sus métodos de comportamiento (por ejemplo, `Usuario.puedeAdministrarEspacios()`, `Usuario.puedeSolicitarReserva()` y `Reserva.estaPendiente()`), adaptando tipos y estados al contrato real; los DTO representan transporte, no sustituyen todos los modelos de dominio. No duplicar reglas autoritativas del servidor: los métodos de dominio pueden expresar permisos/estados para presentación, pero el backend valida las operaciones.

- **Encapsulación:** estado mutable privado y exposición de solo lectura (`StateFlow`/`asStateFlow`), operaciones públicas con responsabilidades definidas, acceso remoto y Room encapsulados en repositorios, detalles HTTP fuera de las pantallas. Mantener invariantes y métodos de dominio pertinentes.
- **Abstracción:** interfaces Retrofit y clases/interfaces de repositorio cuando aporten una separación o permitan pruebas; DTO, entidades Room, modelos de dominio y mappers con responsabilidades diferenciadas. No introducir una interfaz por cada clase si no aporta valor.
- **Composición y polimorfismo:** ViewModels reciben repositorios mediante constructores/factories existentes o adaptados; aprovechar interfaces y sustitución por dobles de prueba donde corresponda. Conservar herencia legítima de `ViewModel`, `AndroidViewModel` u otras clases del framework si ya existe; no forzar jerarquías artificiales para exhibir herencia.
- Mantener nombres y estilo Kotlin existentes, clases y `data class`, enums, visibilidad `private` y métodos con responsabilidades claras. Usar `object` solo cuando una instancia compartida esté justificada (p. ej. Retrofit o sesión); no concentrar todo el negocio en singletons, funciones globales o `MainActivity`. Mantener las funciones composables declarativas de Jetpack Compose: no convertirlas artificialmente en clases.
- Evitar arquitectura excesiva y refactorizaciones cosméticas: adaptar lo necesario para integración, mantener lógica comprensible para el estudiante. Documentar ejemplos concretos de POO conservada o aplicada, indicando archivo, clase/método y principio; incluirlos en el reporte final de Codex y comprobar que los métodos de dominio y sus pruebas relevantes siguen funcionando.

## 2. Inspección inicial y protección

Antes de editar:

1. Comprobar `git rev-parse --show-toplevel`, `git remote -v`, `git branch --show-current`, `git status --short` y `git diff`; identificar cambios sin commit (incluidos los de Retrofit). No pedir que se limpien. Registrar estado inicial e inventario de archivos sensibles al cambio. Si hay discrepancias de ruta, no escribir en otra copia.
2. Inspeccionar `app/src/main`, `app/src/test`, `app/src/androidTest`, Manifest, recursos XML, `gradle/libs.versions.toml`, Gradle de app y raíz, navegación, modelos, pantallas, ViewModels/factories, repositorios, DAOs, entidades, `ZarorDatabase.kt`, callbacks de cámara/galería y preferencias. Revisar todos los usos de IDs numéricos, `UsuariosDemoRepository`, `rememberSaveable`, `toIntOrNull()`, datos de semilla, rutas y fuentes Room. Usar búsqueda global; no limitarse al login.
3. Leer `backend/CONTRATO_API.md` si existe, controladores públicos, DTO, enums, reglas de autorización, `arrancar.ps1`, `verificar.ps1`, configuraciones y documentación. Confirmar el contrato real por código y Swagger/OpenAPI si los servicios están activos. No inferir endpoints inexistentes a partir de nombres de pantallas. Registrar cualquier discrepancia entre documentos y código. No cambiar contrato del servidor para acomodar Android.
4. Registrar JDK, SDK, Gradle wrapper y estado de conexión. Si es posible, compilar Android antes de editar para distinguir errores previos de los introducidos. No alterar Smart App Control, Defender, firewall global, políticas de ejecución del sistema ni servicios MongoDB ajenos.

### Estado de partida conocido (verificar en disco)

- Backend refactorizado por responsabilidad, Java 21, Spring Boot 4.0.10, Maven Wrapper 3.9.15; cuatro servicios ya probados. `verificar.ps1 A3` devolvió PASS con 133 respuestas HTTP verificadas (ejecución histórica `823db30fc97f4b358e65c2b14fd1640f`). El estudiante confirmó las cinco fases manuales Swagger y nuevas pruebas tras copiar el backend al repo. Son resultados previos, no pruebas nuevas de esta integración.
- Android EA2 ya tiene diseño y calendario funcional. Existían pruebas unitarias, Room v4 y DataStore de preferencias. `UsuariosDemoRepository` almacenaba cuentas y contraseñas ficticias en memoria, generaba IDs Int y perdía usuarios al reiniciar, con riesgo de reasignar reservas antiguas. Eliminar esa fuente del funcionamiento activo, no solo del login.
- Se agregaron Retrofit 2.11.0 y converter-gson mediante catálogo de versiones (`retrofit-core`, `retrofit-converter-gson`), permiso INTERNET y configuración HTTP para `10.0.2.2`. Gradle compiló y Chrome del emulador accedió a Swagger.
- Se empezaron `remote/client/RetrofitClient.kt`, `remote/api/AuthApi.kt`, `remote/dto/LoginRequest.kt`, `LoginResponse.kt`, `UsuarioResponse.kt`, `repository/AuthRemoteRepository.kt`; `LoginResponse.expiraEn` debe escribirse así, no `expireEn`.
- LoginViewModel recibió validación compartida y método asíncrono `iniciarSesionRemota`, con Job, viewModelScope y manejo de excepciones; `LoginUiState.cargando` y `LoginScreen` se adaptaron para mostrar un resultado temporal sin navegación. Se propuso `SesionRepository` con `StateFlow<LoginResponse?>` y validación GET `/api/auth/me`; confirmar si se implementó. No asumir que las últimas instrucciones se ejecutaron. Quitar mensajes temporales de prueba y login local al completar el flujo.
- `MainActivity` antes guardaba `idUsuarioActual: Int?` mediante rememberSaveable y obtenía el usuario de `UsuariosDemoRepository`; navegación por rol y consultas Room locales. `Reserva` tenía `id`, `idUsuario`, `idEspacio` Int y fecha/hora String; `Usuario.id` Int. `PreferenciasRepository` usa DataStore `configuracion`, clave `solo_espacios_habilitados`. Mantener este comportamiento.

## 3. Entorno local y configuración reproducible

| Servicio | Puerto | Datos propios |
|---|---:|---|
| auth-service | 8080 | Sin BD propia |
| usuarios-service | 8081 | zaror_usuarios_db: usuarios |
| reservas-service | 8082 | zaror_reservas_db: espacios, reservas, bloques_reservados (pago embebido) |
| finanzas-service | 8083 | zaror_finanzas_db: ingresos, gastos |

MongoDB existente: `127.0.0.1:27187`, replica set `rs0`, datos `$HOME\zaror\mongodb-data`. El servicio standalone 27017 corresponde a otro trabajo del estudiante: no tocarlo. No reinicializar rs0, borrar/renombrar colecciones, reemplazar base, restablecer semillas, cambiar contraseñas existentes ni importar datos demo. Comprobantes existentes en `$HOME\zaror\comprobantes` (fuera de OneDrive y repo). Revisar si MongoDB ya está activo antes de ejecutar cualquier proceso adicional. Si no está activo, indicar/iniciar con autorización de este encargo la instancia existente (no otra ruta):

```powershell
& 'C:\Program Files\MongoDB\Server\9.0\bin\mongod.exe' --port 27187 --bind_ip 127.0.0.1 --replSet rs0 --dbpath "$env:USERPROFILE\zaror\mongodb-data"
```

Confirmar ruta real y estado del replica set. Usar otra terminal PowerShell para el backend. Desde `backend/`:

```powershell
$env:UPLOAD_DIR = Join-Path $HOME 'zaror\comprobantes'
New-Item -ItemType Directory -Force -Path $env:UPLOAD_DIR | Out-Null
Remove-Item Env:ZAROR_RECUPERAR_USUARIOS -ErrorAction SilentlyContinue
.\arrancar.ps1
```

`UPLOAD_DIR` es obligatoria y se pierde al cerrar PowerShell; la recuperación fue usada solo para completar una inicialización incompleta, ya resuelta. **No volver a activar recuperación.** Consultar las demás variables requeridas en el script real, conservar claves existentes si están configuradas, no imprimirlas ni hardcodearlas; si el script requiere un secreto/contraseña que no está disponible, dejar que el estudiante lo proporcione localmente, nunca inventarlo ni pedir que lo publique. No detener procesos ajenos ni iniciar duplicados sobre puertos ocupados. Si se reinicia backend y cambian claves JWT, requerir login nuevo. Registrar cómo parar los procesos de esta ejecución y reanudar, sin matar otros servicios.

Configuración Android:

- Centralizar las cuatro base URLs en una configuración Gradle/BuildConfig o equivalente sencillo configurable fuera del código de negocio, con valores predeterminados `http://10.0.2.2:8080/`, `:8081/`, `:8082/`, `:8083/`. Barra final obligatoria. No hardcodear IP LAN del estudiante, no dispersar URLs. Mantener Retrofit reutilizable, Gson y OkHttp; no recrear cliente en cada llamada. Evitar añadir logging de cuerpos/headers sensibles.
- Mantener permiso INTERNET y excepción cleartext específica de desarrollo (preferir `src/debug/` o configuración local explícita); nunca permitir HTTP global ni trust-all TLS. Emulador: `10.0.2.2` hacia localhost Windows; no exponer los servicios en LAN para esa opción. Dispositivo físico futuro: `adb reverse tcp:8080 tcp:8080` y equivalentes 8081–8083, con `127.0.0.1` como host configurable y excepción local de la variante de prueba; alternativa LAN con bind/firewall limitados y host configurado, no ejecutar ni abrir firewall ahora. APK firmado se abordará después, no prometer funcionamiento desde cualquier red sin un servidor accesible.
- No incluir `JWT_SECRET`, secreto interno, credenciales MongoDB ni cabecera interna en Android. Android solo llama rutas públicas de negocio. No enviar token a URLs externas. Las rutas internas de servicio no son API móvil.

## 4. Contrato de integración (verificar frente al servidor real)

Roles: R=RESIDENTE, A=ADMINISTRADOR, T=TESORERIA, D=DIRECTIVA. Todos los endpoints salvo login requieren JWT. `propio` se determina por identidad autenticada en servidor. Android no envía usuarioId para crear reserva.

| Puerto | Método y ruta | Rol | Entrada | Éxito |
|---|---|---|---|---|
| 8080 | POST /api/auth/login | público | correo, contrasena | 200 LoginResponse |
| 8080 | GET /api/auth/me | R A T D | — | 200 UsuarioResponse |
| 8081 | GET /api/usuarios | A | — | 200 UsuarioResponse[] |
| 8081 | GET /api/usuarios/{id} | A | — | 200 UsuarioResponse |
| 8081 | POST /api/usuarios | A | nombre, correo, contrasena, rol | 201 UsuarioResponse |
| 8081 | PUT /api/usuarios/{id} | A | nombre, correo | 200 UsuarioResponse |
| 8081 | PATCH /api/usuarios/{id}/estado | A | activo | 200 UsuarioResponse |
| 8082 | GET /api/espacios | R A T D | — | 200 EspacioResponse[] |
| 8082 | GET /api/espacios/{id} | R A T D | — | 200 EspacioResponse |
| 8082 | PATCH /api/espacios/{id}/estado | A | habilitado | 200 EspacioResponse |
| 8082 | GET /api/espacios/{id}/disponibilidad | R A | query fecha yyyy-MM-dd | 200 DisponibilidadResponse |
| 8082 | POST /api/reservas | R | espacioId, fechaOperativa, inicio, fin | 201 ReservaResponse |
| 8082 | GET /api/reservas/mis-reservas | R | — | 200 ReservaResponse[] |
| 8082 | GET /api/reservas | A | — | 200 ReservaResponse[] |
| 8082 | GET /api/reservas/{id} | A o R propio | — | 200 ReservaResponse |
| 8082 | PATCH /api/reservas/{id}/aprobar | A | sin cuerpo | 200 ReservaResponse |
| 8082 | PATCH /api/reservas/{id}/rechazar | A | sin cuerpo | 200 ReservaResponse |
| 8082 | PATCH /api/reservas/{id}/rechazar-impago | A | sin cuerpo | 200 ReservaResponse |
| 8082 | GET /api/pagos | T | — | 200 PagoResponse[] |
| 8082 | POST /api/pagos/{reservaId}/comprobante | R propio | multipart archivo | 200 ReservaResponse |
| 8082 | GET /api/pagos/{reservaId}/comprobante | R propio o T | — | 200 JPEG/PNG |
| 8082 | PATCH /api/pagos/{reservaId}/confirmar | T | sin cuerpo | 200 PagoResponse |
| 8082 | PATCH /api/pagos/{reservaId}/rechazar | T | sin cuerpo | 200 PagoResponse |
| 8083 | GET /api/ingresos | T D | — | 200 IngresoResponse[] |
| 8083 | POST /api/ingresos | T | descripcion, monto, fecha | 201 IngresoResponse |
| 8083 | GET /api/gastos | T D | — | 200 GastoResponse[] |
| 8083 | POST /api/gastos | T | descripcion, monto, fecha, categoria | 201 GastoResponse |
| 8083 | GET /api/finanzas/resumen | R T D | — | 200 ResumenFinancieroResponse |
| 8083 | GET /api/finanzas/gastos-por-categoria | T D | — | 200 GastoPorCategoriaResponse[] |

Importante: residente **sí** puede consultar resumen financiero, no detalle ni agrupación; administrador no accede a finanzas. No trasladar a UI una matriz de permisos previa que contradiga el código real.

DTO esperados (campos JSON exactos, no nombres de variables inventados):

- UsuarioResponse: id, nombre, correo, rol, activo.
- LoginResponse: token, tipoToken, expiraEn (segundos, Long), usuario (UsuarioResponse). LoginRequest: correo, contrasena.
- EspacioResponse: id, nombre, capacidadMaxima, habilitado.
- BloqueHorarioResponse: inicio, fin, disponible.
- DisponibilidadResponse: espacioId, fechaOperativa, habilitado, bloques (lista).
- ReservaResponse: id, usuarioId, nombreUsuario, espacioId, nombreEspacio, fechaOperativa, inicio, fin, estado, pago (nullable). Pago embebido: estado, comprobanteUrl (nullable).
- PagoResponse: reservaId, usuarioId, nombreUsuario, espacioId, nombreEspacio, fechaOperativa, inicio, fin, estadoReserva, estadoPago, comprobanteUrl (nullable).
- IngresoResponse: id, descripcion, monto, fecha. GastoResponse: mismos campos + categoria.
- ResumenFinancieroResponse: ingresos, gastos, balance. GastoPorCategoriaResponse: categoria, total.
- Error de API: estado, codigo, mensaje. Respetar status HTTP y mensaje del servidor, no asumir que todas las respuestas de error poseen JSON válido.

Usar String para IDs MongoDB, Long para montos enteros CLP, booleanos y enums del contrato. DTO separados de modelos de UI y entidades cuando sea útil. Mantener nombres españoles existentes mediante mappers explícitos (`usuarioId` ↔ `idUsuario`, `fechaOperativa` ↔ `fecha`, etc.). Validar respuestas incompletas/incompatibles: Gson no garantiza por sí solo null-safety Kotlin. No introducir valores por defecto que simulen un éxito o ID válido.

## 5. Implementación por etapas (todas autorizadas)

Ejecutar las etapas en orden de dependencias. No detenerse para pedir confirmación entre etapas salvo bloqueo real, riesgo de pérdida de datos, cambio de alcance o contradicción material no resoluble por el contrato. Compilar y ejecutar pruebas pertinentes al cerrar cada bloque; si una etapa impide compilar temporalmente, resolver las referencias dependientes antes de declarar avance.

### A. Infraestructura Retrofit, errores y sesión

Reutilizar `remote/api`, `remote/client`, `remote/dto` y repositorios ya creados. Completar interfaces con `suspend`, `Response<T>` o manejo equivalente consistente; usar `@Body`, `@Path`, `@Query`, `@Multipart`, `@Part`, etc. según el contrato. No introducir anotaciones o librerías innecesarias. Centralizar manejo de HTTP/errores y autorización. Preferir interceptor OkHttp exclusivo de los clientes propios protegidos o headers explícitos consistentes; no adjuntar JWT al login ni a destinos externos. No reintentar escrituras de forma automática (considerar retryOnConnectionFailure de OkHttp para mutaciones y evitar redirecciones no autorizadas). No imprimir token/contraseña en logs.

Completar login real y `GET /api/auth/me`, verificar id/activo/rol, utilizar respuesta vigente, almacenar sesión en memoria mediante `SesionRepository`/StateFlow. El JWT debe mantenerse mientras vive el proceso; no persistir sin cifrar ni inventar refresh token. Registrar expiración a partir del contrato y validar sesión al recuperar/reingresar a flujos protegidos; usar 401 para invalidar sesión, limpiar estado y retornar a Login de forma centralizada; distinguir 403 de 401. Ante 503/conexión fallida no cerrar sesión automáticamente si aún es válida; informar indisponibilidad. Logout borra JWT, identidad, estado de pantallas, datos sensibles temporales y back stack. Tras reinicio de proceso, exigir login. Evitar que estado guardado de navegación restaure pantallas protegidas sin sesión. Conservar DataStore `PreferenciasRepository` existente, sin crear otra instancia para el mismo archivo. Si se necesita una decisión nueva sobre persistencia segura de sesión, dejarla para después: memoria es la solución autorizada.

Adaptar `LoginViewModel`, `LoginUiState`, `LoginScreen`, `MainActivity` y navegación: quitar método local y mensaje de prueba, mantener validaciones, cargar en corrutina y bloquear doble pulsación, preservar diseño, navegar por rol real. No crear usuarios falsos a partir de respuestas; no usar `UsuariosDemoRepository` para buscar usuario actual. Si se usa callback, evitar navegación duplicada o posterior a logout. En paneles y rutas verificar sesión/rol activo; no confiar en argumento `{rol}` como fuente de autorización. El backend siempre es autoridad.

### B. Identidad y Room

Cambiar IDs de modelos de usuario, espacio, reserva, ingreso, gasto y entidades relacionadas a String cuando representen IDs remotos; pago se identifica por reservaId. Revisar todas las claves, referencias, callbacks, rutas, filtros, factories, pruebas y listas. Eliminar `toIntOrNull` de IDs remotos; nunca hashCode, truncamiento, contador local ni tablas artificiales Int↔String. Preservar tipos numéricos de cantidades/capacidad cuando no son IDs.

Room actual contiene datos demo y claves Int. **Crear preferentemente una nueva base de caché con nombre distinto** si los datos previos son demo/locales, dejando la base anterior intacta. Alternativa solo si demostrable: migración explícita y probada que preserve datos sin reinterpretarlos. No `fallbackToDestructiveMigration`, no borrar datos viejos ni migrar automáticamente cuentas/reservas a servidor; no inferir identidad por correo/nombre. No abrir/sembrar la BD demo en la ejecución nueva. Mantener Room real y funcional, DAOs y consultas Flow donde correspondan, timestamps de actualización, claves String y relaciones coherentes. No convertir Room en una BD paralela de negocio.

Guardar snapshots confirmados de espacios, reservas autorizadas y datos financieros autorizados (resumen y, para T/D, listados/agrupación según uso). Usar claves por cuenta/alcance, reemplazo transaccional de snapshots completos y aislamiento entre usuarios/roles. No guardar contraseñas/hashes/tokens/comprobantes sensibles en caché. Se admite caché de usuarios autorizados para A si está justificado, nunca credenciales. Al cerrar sesión, cambiar cuenta o perder autorización, limpiar/aislar caché y estado; ocultar datos protegidos sin sesión. Si se muestra caché offline, solo sesión vigente previamente validada, indicar datos guardados/no actualizados y fecha; disponibilidad cacheada informativa, nunca autoritativa. No permitir login offline ni mutaciones offline. Ante falla de red conservar caché sin presentarla como resultado nuevo. No simular éxito local. Después de mutación confirmada, refrescar recurso/listado/caché; si refresco falla, avisar que escritura se confirmó pero datos pueden estar desactualizados. No duplicar operación.

### C. Usuarios y espacios

Reemplazar todas las referencias funcionales a `UsuariosDemoRepository` (incluidos nombres en reservas/pagos y navegación) por sesión, DTO/mappers y repositorios reales. Si queda código de demo, debe estar fuera de flujo de producción/prueba integral y no contener credenciales activas; preferir retirarlo una vez no referenciado. Integrar `GestionUsuariosScreen` existente con ViewModel/estado asíncrono; listar, consultar si procede, crear, editar nombre/correo, habilitar/deshabilitar. Conservar Patterns y validaciones de formularios, trim de correo/nombre, contraseña no vacía y mínimo 8, máximo 72 bytes UTF-8 (no recortar contraseña); respetar límites/enum reales. Mostrar conflicto de correo y último administrador desde el servidor. No añadir registro público, cambio de rol/contraseña ni borrado. Usuario nuevo debe conservar ID tras reinicios y no ver reservas de otros.

Conectar espacios públicos y gestión de habilitación al servicio 8082. Mantener preferencia de solo habilitados desde DataStore. No permitir crear, eliminar ni modificar otros campos si API no lo permite. Mostrar espacios realmente retornados, no listados seed locales.

### D. Calendario y reservas

Mantener UX del calendario EA2. Obtener disponibilidad por espacio y fecha; bloquear fechas pasadas y selección inválida según reglas del servidor, consumir bloques exactos. Zona operativa `America/Santiago`, fecha ISO yyyy-MM-dd, instantes ISO UTC. Viernes y sábado 08:00–02:00 del día siguiente (18 bloques); otros días 08:00–22:00 (14 bloques), contrastar con backend y no reconstruir UTC manualmente con offset fijo. Usar inicio/fin exactos entregados por API para POST; selección de bloques contiguos y libres; descartar selecciones al cambiar fecha/espacio, evitar respuestas fuera de orden. No calcular disponibilidad autoritativa desde Room. Comprobar compatibilidad java.time/minSdk y desugaring existente; no cambiar minSdk innecesariamente.

Reserva PENDIENTE ocupa bloques; APROBADA mantiene bloqueo y crea pago PENDIENTE; RECHAZADA libera bloques y conserva historial. Mis reservas usa endpoint de propietario; A usa listado general y acciones válidas. No pedir al residente que envíe usuarioId, ni filtrar el listado general para simular propiedad. Rechazar superposición 409 y refrescar disponibilidad. Aprobación, rechazo y rechazo por impago conforme a estados reales. No añadir cancelación general, tarifas, expiración automática de 3 días u otras reglas no presentes en servidor. Mostrar nombres que retorna servidor, no nombres recuperados de cuentas demo. Usar fechas amigables solo al mostrar; preservar identificadores e instantes originales.

### E. Pagos y comprobantes

Conservar selección de cámara/galería, URI y permisos mínimos. Integrar envío multipart `archivo` mediante ContentResolver, verificar formato JPEG/PNG real y límite 10 MiB, evitar cargas excesivas, no subir rutas del dispositivo en JSON ni solicitar almacenamiento global. Usar archivos temporales privados si necesarios y limpiar tras uso/salida de cuenta. Descargar con autorización desde servicio de reservas, resolver `comprobanteUrl` relativa únicamente contra host/puerto autorizado; no reenviar token a URL externa. Mantener visor existente/adaptarlo al binario. No persistir imágenes sensibles en caché global.

Residente propietario envía desde PENDIENTE/RECHAZADO según contrato; EN_REVISION permite revisión por T; RECHAZADO permite reenviar, sin liberar reserva; CONFIRMADO definitivo. Tesorería usa GET `/api/pagos` y no GET general de reservas (403 para T). Adaptar pantalla de revisión a datos de PagoResponse, no a combinación de fuentes locales. Solo propietario y T descargan comprobante; A/D no. Pago confirmado no genera ingreso automáticamente ni permite rechazo por impago. Integrar rechazo-impago de reserva por A según contrato, refrescar estado/bloques. No cambiar servidor para simplificar UI.

### F. Finanzas e informes

Conectar ingresos, gastos, resumen y agrupación a 8083. T puede registrar y consultar, D consulta, R solo resumen, A sin acceso. Corregir cualquier pantalla que intente pedir datos prohibidos (en particular FinanzasScreen del residente: mostrar resumen real; si el gráfico requiere agrupación que R no puede obtener, conservar estilo y mostrar gráfico de ingresos/gastos/balance basado en resumen, no inventar datos ni ampliar permisos; documentar ajuste visual mínimo). Mantener formularios y gráficos legítimos, formato CLP, montos Long enteros positivos, fechas ISO no futuras respecto de Santiago, categoría válida del enum real y descripciones con restricciones del backend. No calcular resumen a partir de listados parciales ni datos demo. No agregar CRUD de edición/borrado o ingresos automáticos por pagos. Los totales actuales pueden incluir las pruebas manuales (320000/170000/150000 tras pruebas previas), no hardcodearlos ni exigir que sigan iguales si existen más datos.

## 6. Manejo de estado, errores y consistencia

Preservar MVVM: pantallas observan StateFlow y llaman acciones; ViewModels gestionan carga, validación, estado vacío/error y corrutinas; repositorios encapsulan acceso remoto/caché. Mantener operaciones I/O fuera del hilo principal; Retrofit suspend ya realiza red asíncrona. No usar runBlocking en UI. Capturar IOException/timeouts y errores de protocolo/deserialización; relanzar CancellationException. Evitar doble pulsación, carreras, respuestas de cuenta anterior y tareas obsoletas. Mostrar mensajes en español, sin stack traces. No introducir dependencia de Room en la autenticación.

Manejo específico: 400 validación, 401 sesión inválida (o credenciales incorrectas en login), 403 permiso, 404 recurso no disponible, 409 conflicto/transición/horario, 413 tamaño, 415 tipo de archivo, 500/503 indisponibilidad/error; no inventar JSON si la respuesta no lo contiene. Al actualizar UI, no ocultar problemas devolviendo lista vacía indistinguible de un éxito.

**Pendiente conocido del backend:** algunas mutaciones de reserva/pago pueden completar la escritura y luego fallar al enriquecer respuesta consultando usuarios-service, devolviendo 503. Un timeout o fallo de red también puede dejar resultado incierto. Nunca repetir escrituras automáticamente ni afirmar que no se guardaron. Mostrar mensaje de verificación, refrescar listado/recurso/disponibilidad cuando vuelva la red y reconciliar por ID o datos de operación; no asumir que una coincidencia parcial prueba identidad. Si no se puede determinar, informar incertidumbre y pedir revisión antes de reintentar. Para ingresos/gastos, tampoco duplicar al reintentar; verificar movimiento en historial. Si una mutación confirmó éxito pero la lectura posterior falló, separar claramente ambas situaciones. No intentar resolver esta limitación cambiando Java en este encargo.

## 7. Pruebas y criterio de aceptación

Ejecutar compilación Android y pruebas existentes/adaptadas mediante wrapper en raíz (en PowerShell):

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Usar nombres reales de variantes/tareas si difieren, explicar la razón. Ejecutar `:app:lintDebug` y, si hay emulador autorizado/disponible, pruebas instrumentadas pertinentes (`:app:connectedDebugAndroidTest` si están configuradas); no afirmar que se ejecutaron si no hay dispositivo. Mantener y adaptar pruebas de modelos/calendario a nuevos IDs; no borrar pruebas para hacer verde el build. Agregar pruebas focalizadas de mappers, DTO/fechas, estados/errores y sesión, repositorios con respuestas simuladas si es viable; no inventar cobertura. Si se necesita una dependencia de test, justificarla y mantener versiones compatibles. No cambiar código productivo solo para pasar tests irrelevantes.

Validar conectividad real al backend en emulador si está disponible y puede hacerse sin pedir credenciales ni tocar datos ajenos. Se permiten consultas no destructivas a servicios existentes con credenciales introducidas localmente por el estudiante; no usar contraseñas demo hardcodeadas ni guardar tokens en archivos. Automatización de escrituras solo en datos/BD de prueba aislados y documentados. `verificar.ps1 A3` ya fue aprobado; no repetirlo automáticamente sobre BD activa si sus efectos no están claros. No limpiar, reseedear ni resetear la BD del estudiante para conseguir un resultado esperado. No iniciar una segunda instancia de servicios contra bases reales por accidente. Si no es viable validar HTTP autenticado desde emulador, dejarlo pendiente con instrucciones exactas, no simular éxito.

Preparar checklist manual en orden para que el estudiante pueda comprobar (distinguir lo ejecutado de lo pendiente):

1. Arranque MongoDB + cuatro servicios, compilación, acceso al backend desde emulador y login correcto de los cuatro roles; credenciales inválidas, campos vacíos, error de red, logout, expirar/invalidar sesión sin filtrar caché.
2. A crea/edita un residente único de prueba, rechaza correo duplicado, deshabilita/habilita, comprobar login y persistencia tras reiniciar app/servicios; no deshabilitar último A. El residente nuevo no ve reservas ajenas.
3. Espacios, filtro DataStore tras reinicio, habilitación/deshabilitación, calendario viernes/sábado y resto, fecha operativa y cruce medianoche. Reserva A en bloque libre futuro; conflicto 409 y refresco, verificar bloqueo aun pendiente; A aprueba y pago pendiente. Reserva B rechazada libera bloques, historial conserva registro. Comprobar dos usuarios y permisos.
4. Cámara/galería, subir JPG/PNG, descargar comprobante propio; T ve pago y lo rechaza; R reenvía; T confirma; no rechazo por impago si confirmado; otra reserva con impago se rechaza y libera bloque. Confirmar que el pago no altera el resumen por sí solo. No usar imágenes privadas reales.
5. T registra ingreso/gasto de prueba y verifica diferencia en resumen y agrupación, inválidos no cambian balance; D lectura; R solo resumen; A sin acceso. No usar totales históricos fijos, comparar antes/después.
6. Room realmente almacena caché confirmada; preferencias persisten; sin conexión mostrar estado correcto, no confirmar mutaciones, no mezclar cuentas. Comprobar reinicio de proceso requiere login, sin perder usuarios MongoDB. Cambio de red, 401/403/409/503 según escenarios controlados, no duplicar escrituras.
7. Revisar que pantallas, tema, calendario, gráficos, navegación y roles existentes no sufran regresiones. No declarar integrado ningún flujo cuyo único origen siga siendo demo/Room local de escritura.

**Aceptación de código:** POO y MVVM conservadas conforme al requisito transversal, métodos de dominio pertinentes y pruebas adaptados, todos los flujos A–F realmente conectados, compila `assembleDebug`, unit tests reportados con conteo real, sin login demo, IDs remotos coherentes, Room y DataStore activos, no cambios de backend ni Git no autorizados. La aceptación funcional definitiva requiere pruebas manuales posteriores del estudiante. Si queda un flujo bloqueado, entregar código compilable en lo posible, indicar con precisión archivo/ruta/error y pasos de resolución; no marcarlo completado.

## 8. Entrega local, documentación y reporte

No generar un ZIP duplicado salvo petición posterior; dejar cambios en la copia local seleccionada, sin commits/push. Conservar configuración/secretos fuera de Git; revisar `.gitignore` para archivos de configuración local nuevos, sin eliminar archivos existentes. No incluir datos MongoDB, comprobantes, caches, logs, `.gradle`, `build`, `target`, credenciales, keystore o JWT. No generar APK release firmado. `assembleDebug` solo para compilación/pruebas y, si procede, señalar ubicación del debug APK generado sin confundirlo con la entrega final.

Crear en raíz `INTEGRACION_ANDROID_EA3.md` (o actualizar un documento de integración equivalente sin sobrescribir trabajo ajeno) con: arquitectura final; archivos modificados y motivo; dependencias y configuración de host; pasos exactos para levantar MongoDB y backend, variables necesarias y cuidado de recuperación; abrir y ejecutar Android Studio; pruebas efectivamente realizadas, comandos y resultados/conteos; checklist manual pendiente con pasos concretos; estrategia Room y sesión; limitaciones conocidas y decisiones no previstas. No escribir secretos, no inventar evidencias ni capturas. Este documento es de traspaso, no el informe técnico final del ramo.

Al terminar, devolver resumen claro:

- Rama y carpeta de trabajo; estado inicial/final Git y archivos modificados/creados; confirmar que no se hicieron commits ni push y que backend no cambió (comprobar diff/estado respecto al inicial, no borrar cambios previos).
- Evidencia concreta de POO: clases de dominio, encapsulación, abstracción, composición/polimorfismo aplicados sin herencia artificial; señalar archivos y métodos y los cambios estrictamente necesarios.
- Matriz de integración por pantalla/rol, indicando `implementado`, `compilado`, `probado realmente` o `pendiente` de forma separada.
- Resultado exacto de Gradle, tests, lint y emulador, con errores si los hubo. Diferenciar pruebas históricas del backend de las nuevas.
- Procedimiento reproducible de ejecución desde una terminal nueva, incluyendo UPLOAD_DIR y limpieza de ZAROR_RECUPERAR_USUARIOS; indicar procesos activos o que se deban iniciar.
- Bloqueos, supuestos y limitaciones restantes; instrucciones manuales para comenzar las pruebas de aceptación. No solicitar una nueva autorización entre etapas normales ni dejar trabajo inconcluso deliberadamente.

**Fuera de este encargo y reservado para después:** pruebas manuales integrales por el estudiante y correcciones derivadas, Open-Meteo con Retrofit/Gson, documentación técnica final, APK release firmado y prueba física local, commit/push final y preparación de defensa. No agregar despliegue cloud como requisito de EA3.
