# Zaror | Gestión comunitaria

Aplicación Android para la **Junta de Vecinos Población Zaror**, orientada a centralizar la administración de espacios comunitarios, las solicitudes de reserva, la revisión de comprobantes de pago y el seguimiento de ingresos y gastos.

Desarrollada en el contexto de la asignatura Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC, Experiencia de Aprendizaje 3 (2026).

**Estado:** aplicación integrada con cuatro microservicios, pruebas ejecutadas y APK release firmado validado en dos computadores mediante Android Emulator.

## Contenido

| Guía de usuario | Documentación técnica |
| --- | --- |
| [Primer acceso](#1-primer-acceso) | [Arquitectura](#arquitectura) |
| [Residente](#2-residente) | [Tecnologías](#tecnologías) |
| [Administrador](#3-administrador) | [Estructura del repositorio](#estructura-del-repositorio) |
| [Tesorería](#4-tesorería) | [Instalación y ejecución](#instalación-y-ejecución-desde-el-código-fuente) |
| [Directiva](#5-directiva) | [APK firmado](#apk-firmado) |
| [Preguntas frecuentes](#6-preguntas-frecuentes-y-solución-de-problemas) | [Pruebas y validación](#pruebas-y-validación) |
| | [Documentación complementaria](#documentación-técnica-complementaria) · [Despliegue](#alcance-actual-y-despliegue) |

## Guía de usuario

Esta guía está dirigida a quienes utilizan Zaror por primera vez. Las imágenes corresponden a capturas reales de la aplicación con datos de prueba; las fechas, identificadores, importes y estados son ejemplos, no información actual de la comunidad. Algunas capturas muestran una sección de una pantalla: desliza hacia abajo para ver las opciones restantes.

### 1. Primer acceso

Antes de comenzar, solicita al administrador una cuenta con el perfil que te corresponde. No existe un formulario de registro libre.

> **Disponibilidad de la versión actual:** el APK está preparado para utilizarse en Android Emulator, con los servicios Zaror activos en el computador. Para configurar el entorno, consulta [Instalación y ejecución](#instalación-y-ejecución-desde-el-código-fuente) o [APK firmado](#apk-firmado). En un teléfono físico se requiere adaptar la conectividad al servidor.

1. Abre **Junta de Vecinos Zaror**.
2. Escribe el correo electrónico y la contraseña asignados.
3. Pulsa **Iniciar sesión**. El icono del ojo permite mostrar u ocultar la contraseña.
4. Si la cuenta está activa y los datos son correctos, entrarás a la pantalla correspondiente a tu perfil.

<p align="center"><img src="docs/screenshots/acceso/01-inicio-sesion.png" width="230" alt="Pantalla de acceso de Zaror con correo, contraseña y botón Iniciar sesión"></p>

En las pantallas internas, utiliza **Inicio** para regresar al panel principal, la flecha de retroceso para volver a la pantalla anterior y **Salir** para cerrar sesión. Si aparece la opción **Actualizar**, úsala para consultar el estado más reciente de los datos.

### 2. Residente

El residente puede conocer los espacios de la comunidad, solicitar su uso, seguir sus reservas, enviar comprobantes y consultar un resumen de las finanzas.

#### 2.1. Consultar los espacios comunitarios

1. Desde la pantalla **Inicio**, pulsa **Ver espacios**.
2. Revisa las fotografías, nombres, capacidades máximas y disponibilidad de cada espacio.
3. Activa **Mostrar solo disponibles** si quieres ocultar los espacios deshabilitados.
4. Desplázate hasta el espacio que deseas utilizar y pulsa **Solicitar reserva**. Si el espacio está deshabilitado, no podrás enviar una solicitud nueva.

<p align="center">
  <img src="docs/screenshots/residente/01-inicio.png" width="220" alt="Inicio del residente con acceso a espacios comunitarios y mis reservas">
  <img src="docs/screenshots/residente/02-espacios.png" width="220" alt="Listado de espacios comunitarios con filtro y capacidad de la piscina">
</p>
<p align="center"><em>Inicio del residente y consulta de espacios.</em></p>

#### 2.2. Elegir la fecha y solicitar una reserva

1. Pulsa **Abrir calendario**.
2. Elige una fecha disponible y confirma con **Aceptar**. No se permiten fechas pasadas.
3. Revisa el pronóstico meteorológico de la fecha elegida, si está disponible.
4. En **Horario de la reserva**, toca un bloque disponible. Para ampliar la duración, toca otro bloque de forma que todos los bloques intermedios estén disponibles.
5. Comprueba el inicio, término y duración de la selección. Usa **Limpiar selección** si deseas cambiar el horario.
6. Pulsa **Enviar solicitud de reserva**. La solicitud quedará pendiente de aprobación por Administración.

<p align="center">
  <img src="docs/screenshots/residente/03-calendario.png" width="230" alt="Calendario abierto con selección de fecha y botón Aceptar">
  <img src="docs/screenshots/residente/04-horarios-pronostico.png" width="227" alt="Pronóstico meteorológico y bloques disponibles para reservar">
</p>
<p align="center"><em>Selección de fecha, pronóstico referencial y disponibilidad horaria.</em></p>

El horario de los espacios es de domingo a jueves, de **08:00 a 22:00**, y viernes y sábado, de **08:00 a 02:00 del día siguiente**. Una solicitud pendiente bloquea los horarios elegidos hasta que se resuelva. El pronóstico de Santiago es referencial, se obtiene de Open-Meteo y no es un requisito para enviar la reserva.

#### 2.3. Consultar el estado de una reserva

Desde **Inicio**, abre **Ver mis reservas**. Revisa el nombre del espacio, la fecha, el horario y el estado de cada solicitud.

| Estado de reserva | Qué significa |
| --- | --- |
| Solicitud pendiente | Administración todavía no ha resuelto la solicitud. |
| Reserva aprobada | La solicitud fue aceptada; revisa el estado del pago. |
| Reserva rechazada | La solicitud no fue aceptada o fue rechazada definitivamente. Puedes solicitar otro horario. |
| Reserva cancelada | La reserva ya no está activa. |

#### 2.4. Enviar un comprobante

1. Dentro de **Mis reservas**, busca una reserva aprobada cuyo pago indique **Pendiente de comprobante** o **Comprobante rechazado**.
2. Pulsa **Elegir desde galería** para seleccionar una imagen o **Tomar fotografía con cámara** para capturar una nueva.
3. Selecciona una imagen legible del comprobante y confirma la selección según el control de Android. Si se requiere, concede permiso para utilizar la cámara.
4. Comprueba que el estado cambie a **Comprobante en revisión**. Tesorería revisará la imagen.
5. Si el comprobante es rechazado, puedes enviarlo nuevamente. Si es confirmado, aparecerá **Pago confirmado**. Cuando esté disponible, **Ver comprobante** permite consultar la imagen enviada.

<p align="center">
  <img src="docs/screenshots/residente/05-mis-reservas.png" width="224" alt="Mis reservas con pago confirmado y una solicitud pendiente">
  <img src="docs/screenshots/residente/06-adjuntar-comprobante.png" width="226" alt="Reserva aprobada pendiente de comprobante, con opciones de galería y cámara">
</p>
<p align="center"><em>Seguimiento de solicitudes y envío de comprobantes.</em></p>

| Estado del pago | Qué debes hacer |
| --- | --- |
| Pendiente de comprobante | Adjuntar una imagen del comprobante. |
| Comprobante en revisión | Consultar el estado y esperar la revisión de Tesorería. |
| Comprobante rechazado | Revisar la evidencia y enviar una nueva imagen. |
| Pago confirmado | No necesitas reenviar el comprobante. |

Zaror permite enviar imágenes JPEG o PNG de hasta 10 MiB. No realiza transferencias bancarias ni establece tarifas de arriendo. Para conocer el resumen de ingresos, gastos y saldo de la comunidad, selecciona **Ver finanzas** desde Inicio.

### 3. Administrador

El panel de administración permite gestionar cuentas de acceso, controlar qué espacios reciben solicitudes y resolver las reservas de los residentes.

<p align="center"><img src="docs/screenshots/administrador/01-panel.png" width="221" alt="Panel de administración con acceso a usuarios, reservas y espacios"></p>

#### 3.1. Crear y gestionar usuarios

1. En el panel, pulsa **Gestionar usuarios**.
2. Pulsa **Crear nuevo usuario**.
3. Escribe el nombre completo, correo electrónico y una contraseña de al menos ocho caracteres.
4. Selecciona el rol que corresponde a las responsabilidades del usuario.
5. Pulsa **Crear cuenta** y comprueba que aparezca en la lista.

Para actualizar una cuenta, pulsa **Editar datos del usuario**, modifica el nombre o correo y selecciona **Guardar cambios**. Utiliza **Permitir acceso** para habilitar o deshabilitar la cuenta. Una cuenta deshabilitada no puede iniciar sesión. El sistema protege al último administrador activo.

<p align="center">
  <img src="docs/screenshots/administrador/02-gestion-usuarios.png" width="216" alt="Gestión de usuarios con botón para crear cuenta, interruptor Permitir acceso y edición de datos">
  <img src="docs/screenshots/administrador/03-crear-usuario.png" width="181" alt="Formulario Crear usuario con nombre, correo, contraseña y selección de rol">
</p>
<p align="center"><em>Listado de cuentas y formulario de creación.</em></p>

#### 3.2. Administrar espacios comunitarios

1. En el panel, pulsa **Administrar espacios**.
2. Busca el espacio que deseas gestionar.
3. Activa o desactiva **Permitir solicitudes** según corresponda.
4. Comprueba que el estado del espacio se actualice. Deshabilitarlo impide nuevas solicitudes; no elimina las reservas anteriores.

<p align="center"><img src="docs/screenshots/administrador/04-administrar-espacios.png" width="220" alt="Administración de piscina con capacidad y control Permitir solicitudes"></p>

#### 3.3. Aprobar o rechazar reservas

1. Pulsa **Revisar reservas** en el panel.
2. Busca la solicitud pendiente. Revisa residente, espacio, fecha y horario.
3. Pulsa **Aprobar reserva** si corresponde o **Rechazar reserva** si no puede aceptarse.
4. Actualiza la lista para comprobar el estado. Una reserva aprobada habilita el envío de comprobante; una rechazada libera los bloques ocupados.

En una reserva aprobada que todavía no tiene un pago confirmado, la aplicación puede mostrar **Rechazar por falta de pago**. Utiliza esa acción solo cuando corresponda y confirma el diálogo: la reserva queda rechazada definitivamente y el horario se libera.

<p align="center"><img src="docs/screenshots/administrador/05-revisar-reservas.png" width="223" alt="Reserva aprobada con datos de residente, espacio, fecha, horario y opción Rechazar por falta de pago"></p>
<p align="center"><em>Ejemplo de una reserva ya aprobada; las solicitudes pendientes muestran los controles de aprobación y rechazo.</em></p>

### 4. Tesorería

El perfil de tesorería permite revisar comprobantes y registrar los movimientos financieros de la comunidad.

<p align="center"><img src="docs/screenshots/tesoreria/01-panel.png" width="220" alt="Panel de tesorería con revisión de comprobantes, informe y registro de gastos"></p>

#### 4.1. Revisar comprobantes de pago

1. En el panel, pulsa **Revisar comprobantes**.
2. Localiza un comprobante en revisión y comprueba el residente, espacio, fecha y horario.
3. Abre la imagen mediante **Ver comprobante** y verifica que corresponda al pago. Usa **Cerrar comprobante** para ocultarla nuevamente.
4. Selecciona **Confirmar pago** si la evidencia es correcta, o **Rechazar comprobante** si debe ser reemplazada.
5. Comprueba el estado actualizado. El residente podrá reenviar una imagen rechazada.

<p align="center"><img src="docs/screenshots/tesoreria/02-revisar-comprobantes.png" width="224" alt="Revisar pagos con un comprobante ficticio abierto y estado Pago confirmado"></p>
<p align="center"><em>Ejemplo de un pago ya confirmado con la imagen de prueba abierta.</em></p>

**Confirmar un comprobante no registra automáticamente un ingreso.** Un rechazo de comprobante tampoco cancela por sí solo la reserva. La gestión del comprobante, la decisión de Administración y el registro financiero son acciones independientes.

#### 4.2. Registrar ingresos

1. Desplázate por el panel y pulsa **Ver ingresos**.
2. En **Nuevo ingreso**, escribe una descripción del dinero recibido.
3. Introduce el monto en pesos chilenos, como número entero positivo sin puntos ni comas (por ejemplo, `25000`).
4. Completa la fecha en formato `DD/MM/AAAA`, sin utilizar una fecha futura.
5. Pulsa **Guardar ingreso** y comprueba que aparezca en **Ingresos registrados**.

#### 4.3. Registrar gastos

1. Regresa al panel y pulsa **Registrar gastos**.
2. Escribe una descripción que identifique en qué se utilizó el dinero.
3. Ingresa el monto en pesos chilenos y la fecha en el mismo formato utilizado para los ingresos.
4. Selecciona la categoría correspondiente: servicios básicos, limpieza, insumos, mantenimiento, mejoras u otros.
5. Pulsa **Guardar gasto** y revisa la lista de gastos o el informe financiero para verificar que se registró.

<p align="center">
  <img src="docs/screenshots/tesoreria/03-ingresos.png" width="220" alt="Pantalla de ingresos con total registrado y formulario de nuevo ingreso">
  <img src="docs/screenshots/tesoreria/04-gastos.png" width="216" alt="Formulario Registrar gasto con descripción, monto y fecha">
</p>
<p align="center"><em>Registro manual de ingresos y gastos; desliza hacia abajo para completar los formularios.</em></p>

Desde **Consultar informe**, Tesorería también puede revisar los movimientos registrados y el balance de la comunidad. Comprueba cada movimiento antes de guardarlo para evitar duplicados.

### 5. Directiva

Este perfil permite revisar la información financiera sin registrar ni modificar movimientos.

1. Inicia sesión con una cuenta de Directiva.
2. Pulsa **Consultar informe** en el panel.
3. Revisa los ingresos, gastos y balance neto registrados.
4. Desliza hacia abajo para consultar los gráficos, los gastos por categoría y los registros disponibles.

<p align="center">
  <img src="docs/screenshots/directiva/01-panel.png" width="222" alt="Panel de directiva con botón Consultar informe">
  <img src="docs/screenshots/directiva/02-informe-financiero.png" width="235" alt="Informe financiero con gráfico de gastos por categoría y total de gastos de ejemplo">
</p>
<p align="center"><em>Panel de directiva y sección de gastos por categoría del informe.</em></p>

El balance neto se obtiene restando los gastos registrados a los ingresos registrados. Un balance positivo indica que los ingresos registrados superan los gastos, no que cada reserva genere una ganancia.

### 6. Preguntas frecuentes y solución de problemas

| Situación | Qué hacer |
| --- | --- |
| No puedo iniciar sesión. | Revisa el correo y la contraseña. Consulta con Administración si tu cuenta está activa y con soporte si el servidor está disponible. |
| No encuentro un espacio o un horario. | Revisa el filtro y la fecha. Si el espacio está deshabilitado o el bloque ocupado, selecciona otra alternativa. |
| No aparece el pronóstico. | Comprueba la conexión a Internet y que la fecha esté dentro del período de pronóstico disponible. Puedes continuar con la reserva. |
| No puedo adjuntar un comprobante. | Comprueba que la reserva esté aprobada, que el estado permita adjuntar una imagen y que el archivo sea JPEG o PNG válido, de hasta 10 MiB. Revisa los permisos y la conexión. |
| Rechazaron mi comprobante. | Envía una imagen legible y correcta desde Mis reservas. |
| No sé si una operación se guardó. | Actualiza y consulta el estado antes de repetir la acción, para evitar solicitudes o movimientos duplicados. |
| Aparece un aviso de datos no actualizados. | Restablece la conexión. Algunas consultas pueden mostrarse desde la caché, pero las operaciones de escritura requieren conexión al servidor. |
| El formulario financiero indica un error. | Comprueba la descripción, el monto positivo sin separadores, la fecha válida no futura y la categoría cuando corresponda. |

Para proteger la información comunitaria, no compartas credenciales ni comprobantes fuera de los canales autorizados y cierra sesión al terminar. Si tienes problemas con tu cuenta o la configuración de acceso, contacta a Administración o al responsable técnico de Zaror.

[Volver al inicio](#zaror--gestión-comunitaria)

---

## Funcionalidades

| Perfil | Funciones |
| --- | --- |
| Residente | Consultar y filtrar espacios, revisar disponibilidad por fecha y horario, consultar el pronóstico meteorológico, solicitar reservas, consultar su estado, enviar o reenviar comprobantes mediante cámara o galería y consultar el resumen financiero. |
| Administrador | Crear, editar y habilitar o deshabilitar usuarios; administrar la disponibilidad de espacios; aprobar o rechazar reservas y gestionar el rechazo por impago cuando corresponde. |
| Tesorería | Consultar comprobantes, confirmarlos o rechazarlos, registrar ingresos y gastos y consultar movimientos financieros. |
| Directiva | Consultar ingresos, gastos, balance e informes gráficos para apoyar la gestión de recursos comunitarios. |

### Reservas y comprobantes

- El calendario muestra los bloques disponibles según el espacio y la fecha seleccionados. Las fechas pasadas y los horarios no disponibles no se pueden solicitar.
- Una solicitud pendiente bloquea los bloques seleccionados. Si Administración la rechaza, estos vuelven a estar disponibles.
- La aprobación genera un pago pendiente asociado a la reserva. El residente puede cargar un comprobante y Tesorería puede revisarlo, confirmarlo o rechazarlo. Un comprobante rechazado se puede reenviar.
- El rechazo de un comprobante no libera automáticamente la reserva; la administración de reservas y la revisión de pagos son operaciones diferenciadas.
- La confirmación de un comprobante **no registra automáticamente un ingreso**. Tesorería registra los movimientos financieros manualmente. La aplicación no fija tarifas de arriendo ni procesa transferencias bancarias.

Los horarios operativos son de domingo a jueves, de 08:00 a 22:00, y viernes y sábado, de 08:00 a 02:00 del día siguiente, en la zona horaria `America/Santiago`.

### Pronóstico meteorológico

La pantalla de solicitud de reserva consulta la API externa de [Open-Meteo](https://open-meteo.com/) para mostrar un pronóstico diario referencial de Santiago: temperatura máxima y mínima, probabilidad máxima de precipitación, velocidad máxima del viento y descripción de las condiciones meteorológicas. La consulta cubre hasta 16 días de pronóstico, incluido el día actual.

La información meteorológica es complementaria: si no está disponible, no impide realizar una reserva. La interfaz identifica la fuente del pronóstico.

## Arquitectura

El proyecto utiliza una arquitectura cliente-servidor con MVVM en Android y cuatro microservicios REST independientes en Spring Boot. MongoDB es la fuente de datos central del sistema; Room conserva una caché local de consultas y DataStore Preferences mantiene preferencias de la aplicación.

```mermaid
flowchart TD
    UI[Android - Jetpack Compose y Material 3] --> VM[ViewModels - StateFlow]
    VM --> REP[Repositorios]
    REP --> ROOM[Room - cache de lectura]
    REP --> DS[DataStore - preferencias]
    REP --> HTTP[Retrofit / Gson]
    HTTP --> AUTH[Auth :8080]
    HTTP --> USU[Usuarios :8081]
    HTTP --> RES[Reservas :8082]
    HTTP --> FIN[Finanzas :8083]
    REP --> CLIMA[Open-Meteo - HTTPS]
    AUTH --> USU
    RES --> USU
    FIN --> USU
    USU --> DBU[(zaror_usuarios_db)]
    RES --> DBR[(zaror_reservas_db)]
    FIN --> DBF[(zaror_finanzas_db)]
```

| Microservicio | Puerto | Responsabilidad | Base de datos |
| --- | ---: | --- | --- |
| `auth-service` | 8080 | Autenticación y emisión de JWT | Sin base propia |
| `usuarios-service` | 8081 | Cuentas, roles, estado y verificación de identidad | `zaror_usuarios_db` |
| `reservas-service` | 8082 | Espacios, disponibilidad, reservas, pagos y comprobantes | `zaror_reservas_db` |
| `finanzas-service` | 8083 | Ingresos, gastos, totales e informes | `zaror_finanzas_db` |

### Persistencia y seguridad

- Las cuentas y los datos de negocio se almacenan en MongoDB con identificadores persistentes. Las cuentas ya no dependen de un repositorio en memoria.
- MongoDB utiliza el replica set `rs0`, necesario para las operaciones transaccionales que protegen la consistencia de las reservas.
- Room utiliza la base `zaror_cache_ea3.db` y la tabla `instantaneas`, con datos de consulta separados por cuenta, rol y recurso. Ante una pérdida de conexión, se pueden consultar los datos previamente almacenados cuando están disponibles, identificados como no actualizados. No se permiten nuevas escrituras ni autenticación sin conexión al backend.
- DataStore Preferences conserva preferencias como el filtro de espacios habilitados. El token de sesión se mantiene en memoria; no se guardan contraseñas en la caché.
- Las contraseñas de usuarios se protegen con BCrypt. Los servicios utilizan JWT HS256 con vigencia de ocho horas, control de permisos por rol y validación del estado vigente de las cuentas. La comunicación interna entre servicios utiliza un secreto independiente.
- Los comprobantes se almacenan en un directorio privado del servidor, fuera del repositorio, y su acceso requiere autorización.

## Tecnologías

| Android | Backend y herramientas |
| --- | --- |
| Kotlin, Jetpack Compose, Material 3 | Java 21, Spring Boot 4.0.10 |
| MVVM, ViewModel, corrutinas y StateFlow | Spring Security, JWT, BCrypt, Lombok |
| Navigation Compose | Spring Data MongoDB, MongoDB |
| Retrofit 2.11.0, Gson, OkHttp | Maven Wrapper, REST, Swagger / OpenAPI |
| Room, SQLite, KSP, DataStore Preferences | PowerShell, Git y GitHub |
| Coil, cámara, galería y FileProvider | Pruebas de integración y verificación HTTP |
| JUnit, Kotest, MockK, Compose UI Test, Kover | API externa Open-Meteo |

Las versiones de dependencias se administran en `gradle/libs.versions.toml`, los archivos `build.gradle.kts` y los POM de Maven.

## Estructura del repositorio

```text
ProyectoDesarrolloMobile/
├── app/
│   ├── src/main/            # Código y recursos Android
│   ├── src/debug/           # Configuración de desarrollo
│   ├── src/release/         # Configuración de release
│   ├── src/test/            # Pruebas locales
│   ├── src/androidTest/     # Pruebas instrumentadas
│   └── build.gradle.kts
├── backend/
│   ├── auth-service/
│   ├── usuarios-service/
│   ├── reservas-service/
│   ├── finanzas-service/
│   ├── pruebas/
│   ├── .mvn/
│   ├── pom.xml
│   ├── mvnw.cmd
│   ├── arrancar.ps1
│   ├── verificar.ps1
│   └── configuracion.env.example
├── docs/
│   └── screenshots/         # Capturas de la guía de usuario
├── gradle/
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

El código Android se encuentra en `app/src/main/java/com/example/gestionpsdm/`, organizado en los paquetes `model`, `data/local`, `remote`, `repository`, `viewmodel`, `ui`, `navigation` y `utils`. Cada microservicio separa sus responsabilidades en paquetes de controladores, servicios, DTO, modelos, seguridad y repositorios cuando corresponde.

## Instalación y ejecución desde el código fuente

### 1. Requisitos

- Android Studio con Android SDK 36 y herramientas de compilación compatibles con el proyecto.
- Android Emulator con una imagen de Android compatible (API 24 o superior); se recomienda un Pixel 4 con API 35 para reproducir las pruebas.
- JDK 21 configurado en el entorno y como Gradle JDK en Android Studio. Gradle Wrapper 8.13 y Maven Wrapper incluidos en el repositorio.
- MongoDB Server 9.0 y MongoDB Shell (`mongosh`); se utilizó MongoDB 9.0.8 durante las pruebas.
- PowerShell 5.1 o posterior para los scripts de ejecución en Windows.
- Conexión a Internet para la primera descarga de dependencias y para el pronóstico meteorológico.

### 2. Descargar el proyecto

```powershell
git clone https://github.com/Newfilim/ProyectoDesarrolloMobile.git
cd ProyectoDesarrolloMobile
```

También se puede descargar y extraer el ZIP del código fuente desde GitHub. Se recomienda una ruta corta, por ejemplo `C:\Proyectos\Zaror`, para reducir problemas de longitud de rutas en Windows.

### 3. Preparar MongoDB

En una terminal PowerShell, con MongoDB Server instalado, crear un directorio de datos privado e iniciar una instancia local dedicada:

```powershell
$datos = Join-Path $HOME 'zaror\mongodb-data'
New-Item -ItemType Directory -Force -Path $datos | Out-Null
& 'C:\Program Files\MongoDB\Server\9.0\bin\mongod.exe' --port 27187 --bind_ip 127.0.0.1 --replSet rs0 --dbpath $datos
```

Ajustar la ruta de `mongod.exe` según la instalación. Mantener esta terminal abierta. El puerto 27187 permite utilizar una instancia separada de una instalación convencional en el puerto 27017.

En otra terminal, **solo si se trata de un replica set nuevo, que aún no ha sido inicializado**, ejecutar:

```powershell
mongosh 'mongodb://127.0.0.1:27187/admin?directConnection=true' --eval "rs.initiate({_id:'rs0',members:[{_id:0,host:'localhost:27187'}]})"
```

Verificar que exista un PRIMARY antes de iniciar el backend:

```powershell
mongosh 'mongodb://127.0.0.1:27187/admin?directConnection=true' --eval 'db.hello().isWritablePrimary'
```

Debe devolver `true`. Si todavía devuelve `false`, comprobar el estado del replica set y volver a consultar. En ejecuciones posteriores se reutiliza el mismo directorio de datos; no se repite `rs.initiate()`.

### 4. Compilar e iniciar los microservicios

Desde la raíz del repositorio, en una nueva terminal:

```powershell
cd backend
java -version
.\mvnw.cmd verify
```

Configurar el entorno de desarrollo e iniciar los servicios:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:UPLOAD_DIR = Join-Path $HOME 'zaror\comprobantes'
$env:USUARIOS_SERVICE_URL = 'http://127.0.0.1:8081'
$env:MONGODB_USUARIOS_URI = 'mongodb://127.0.0.1:27187/zaror_usuarios_db?replicaSet=rs0'
$env:MONGODB_RESERVAS_URI = 'mongodb://127.0.0.1:27187/zaror_reservas_db?replicaSet=rs0'
$env:MONGODB_FINANZAS_URI = 'mongodb://127.0.0.1:27187/zaror_finanzas_db?replicaSet=rs0'
.\arrancar.ps1
```

Si ya existe una instalación, conserva el mismo directorio de comprobantes que utilizaste anteriormente para mantener el acceso a las imágenes almacenadas.

Si `JAVA_HOME` está configurado, debe apuntar a un JDK 21 válido. El script genera los secretos de autenticación cuando no están definidos y solicita la contraseña de semilla mediante entrada oculta. Utilizar una contraseña propia de al menos ocho caracteres (máximo 72 bytes UTF-8), sin incorporarla al código. En una base ya inicializada, las cuentas conservan sus contraseñas existentes.

Mantener la terminal abierta mientras se utiliza la aplicación. Para detener los microservicios, pulsar Enter cuando el script lo indique. Después, detener MongoDB de forma controlada desde su propia terminal mediante Ctrl+C.

Si PowerShell impide ejecutar scripts, comprobar la política con `Get-ExecutionPolicy -List` y seguir el procedimiento autorizado del equipo. No es necesario desactivar permanentemente las protecciones de Windows.

### 5. Comprobar las API

Con el perfil `dev`, Swagger está disponible en:

| Servicio | Swagger UI |
| --- | --- |
| Auth | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| Usuarios | [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html) |
| Reservas | [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html) |
| Finanzas | [http://localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html) |

Para verificar la autenticación, utilizar `POST /api/auth/login` con una cuenta de desarrollo. Los endpoints protegidos requieren el JWT correspondiente y un rol autorizado.

### 6. Ejecutar Android

1. Abrir la raíz del repositorio en Android Studio y sincronizar Gradle.
2. Configurar el SDK y el Gradle JDK si el IDE lo solicita.
3. Crear e iniciar un emulador Android.
4. Seleccionar la configuración `app` y ejecutar con **Run**.
5. Iniciar sesión con una de las cuentas iniciales.

Android utiliza `10.0.2.2` para acceder a los servicios HTTP del computador anfitrión desde el emulador. Los cuatro microservicios y MongoDB deben estar activos para las operaciones remotas.

### Cuentas iniciales de desarrollo

| Rol | Correo |
| --- | --- |
| Residente | `residente@zaror.cl` |
| Administrador | `admin@zaror.cl` |
| Tesorería | `tesoreria@zaror.cl` |
| Directiva | `directiva@zaror.cl` |

Estas cuentas se crean al inicializar una base nueva con el perfil `dev`, utilizando la contraseña de semilla definida durante el arranque. No se publican contraseñas en el repositorio. Los registros iniciales de desarrollo son ficticios y no representan movimientos financieros reales de la junta de vecinos.

## APK firmado

La versión de distribución Android se entrega como archivo independiente del repositorio de código fuente.

| Dato | Valor |
| --- | --- |
| Nombre de distribución | `Zaror-release.apk` |
| Identificador de aplicación | `com.example.gestionpsdm` |
| Versión de aplicación | 1.0 (`versionCode: 1`) |
| Compatibilidad mínima | Android 7.0 (API 24) |
| SDK objetivo | API 36 |
| Tipo de compilación | Release firmado |
| Tamaño del APK validado | 9.745.443 bytes (aprox. 9,3 MiB) |
| SHA-256 | `178B480D2D0CE18501D4AA7D01BBF98C4A4989BB0E28B577334AEB1899B22A35` |

### Instalación del APK sin compilar Android

Con el backend activo y el emulador iniciado, arrastrar el archivo APK a la ventana del emulador o ejecutar desde el directorio que contiene el APK:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
& $adb devices
& $adb install -r '.\Zaror-release.apk'
```

ADB debe mostrar el emulador en estado `device` y la instalación debe terminar con `Success`. Si existe una versión instalada con otra firma, Android puede exigir desinstalarla antes; esto elimina sus datos locales, por lo que debe evaluarse antes de hacerlo. Los datos del backend se conservan independientemente.

Para verificar el hash del archivo recibido:

```powershell
Get-FileHash '.\Zaror-release.apk' -Algorithm SHA256
```

Para generar un nuevo APK firmado, usar **Build > Generate Signed Bundle / APK > APK** en Android Studio, seleccionar `release` y utilizar un KeyStore autorizado. Para actualizar una instalación existente con el mismo identificador debe mantenerse la firma correspondiente. El KeyStore original y sus contraseñas no se incluyen en GitHub.

**Conectividad:** el APK entregado está configurado para Android Emulator y no contiene el backend. En un teléfono físico puede instalarse si es compatible, pero la conexión a los servicios requiere una configuración de red distinta. La instalación por sí sola no permite utilizar las funciones remotas.

## Pruebas y validación

Resultados registrados para la versión integrada:

| Tipo de prueba | Resultado |
| --- | ---: |
| Pruebas locales Android | 79/79 |
| Pruebas instrumentadas Android | 11/11 |
| Total de pruebas automatizadas Android | **90/90** |
| Verificaciones HTTP del backend (fase A3) | 133/133 |
| Comprobaciones funcionales de Open-Meteo | 12/12 |
| Comprobaciones del APK release firmado | 15/15 |
| Pruebas funcionales en un segundo computador | 14/14 |
| Pruebas de apagado, reinicio y persistencia en el segundo computador | 8/8 |

Las verificaciones manuales incluyen navegación por roles, disponibilidad de espacios, reservas, carga y confirmación de comprobantes, gestión financiera y conservación de datos después del reinicio.

### Cobertura de código Android

Informe Kover del módulo `app` (variante debug):

| Paquete | Líneas cubiertas / total | Cobertura |
| --- | ---: | ---: |
| `model` | 135/138 | 97,83 % |
| `remote.dto` | 66/66 | 100 % |
| `repository` | 116/154 | 75,32 % |
| `viewmodel` | 276/344 | 80,23 % |
| `utils` | 56/75 | 74,67 % |
| `remote.client` | 23/52 | 44,23 % |
| **Paquetes seleccionados** | **672/829** | **81,06 %** |
| **Global del módulo** | **688/3.755** | **18,32 %** |

El 81,06 % corresponde a los seis paquetes seleccionados para evaluar la lógica de aplicación, no a la totalidad del código. El informe global incluye las pantallas y demás clases; esta medición de Kover no incorpora la ejecución de las pruebas instrumentadas de Compose.

### Reproducir las pruebas

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:koverHtmlReportDebug :app:koverXmlReportDebug
```

Las pruebas instrumentadas requieren un emulador o dispositivo conectado. El reporte HTML de Kover se genera en `app/build/reports/kover/htmlDebug/index.html`.

Para ejecutar las pruebas Maven y las verificaciones HTTP del backend:

```powershell
cd backend
.\mvnw.cmd verify
.\verificar.ps1 A3
```

Mantener MongoDB disponible y seguir las condiciones de [configuración local](backend/CONFIGURACION_LOCAL.md). Las verificaciones HTTP crean datos y bases de prueba aisladas.

## Documentación técnica complementaria

- [README del backend](backend/README.md)
- [Arquitectura del backend](backend/ARQUITECTURA_BACKEND.md)
- [Configuración local](backend/CONFIGURACION_LOCAL.md)
- [Contrato de las API REST](backend/CONTRATO_API.md)
- [Checklist de Swagger](backend/CHECKLIST_SWAGGER.md)
- [Resultados de pruebas del backend](backend/RESULTADOS_PRUEBAS.md)
- [Integración Android y backend](INTEGRACION_ANDROID_EA3.md)
- [Resultados de testing Android](RESULTADOS_TESTING_EA3.md)

## Alcance actual y despliegue

Zaror está orientado a las necesidades de la Junta de Vecinos Población Zaror. La versión actual se ejecuta en un entorno local con microservicios Spring Boot y persistencia MongoDB, y permite validar los flujos funcionales del sistema.

Para su operación con usuarios reales desde distintos dispositivos y redes, se requiere desplegar el backend en infraestructura accesible y administrada, habilitar HTTPS con certificados válidos, configurar el cliente Android para ese entorno, proteger MongoDB y los secretos, definir copias de seguridad y aplicar controles de acceso y protección de datos adecuados. La configuración local HTTP y las cuentas iniciales de desarrollo no deben utilizarse directamente como configuración de producción.

## Control de versiones y privacidad

La rama `main` contiene el código fuente, las pruebas, los recursos y las configuraciones necesarias para reconstruir el proyecto. Las compilaciones, cachés, configuraciones locales del IDE, archivos de firma, secretos, datos de MongoDB y comprobantes se mantienen fuera del control de versiones. No incorporar credenciales reales ni datos personales a los commits o a los archivos de distribución.

---

**Zaror — Junta de Vecinos Población Zaror**
Desarrollo de Aplicaciones Móviles · Duoc UC · 2026
