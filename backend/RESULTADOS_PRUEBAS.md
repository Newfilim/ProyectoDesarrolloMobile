# Resultados de pruebas

## Validación local confirmada por el usuario

### Prueba automatizada

| Comando | Resultado | Identificador de ejecución |
|---|---|---|
| `verificar.ps1 A3` | PASS. 133 respuestas HTTP verificadas | `823db30fc97f4b358e65c2b14fd1640f` |

### Pruebas manuales

El usuario confirmó el arranque correcto de `auth-service` en 8080, `usuarios-service` en 8081, `reservas-service` en 8082 y `finanzas-service` en 8083.

| Fase | Alcance | Resultado |
|---|---|---|
| 1 | Autenticación, autorización y comunicación entre microservicios | Aprobada |
| 2 | Gestión y persistencia de usuarios, incluido el reinicio de los servicios | Aprobada |
| 3 | Espacios, calendario, disponibilidad y reservas | Aprobada |
| 4 | Pagos, comprobantes y rechazo por impago | Aprobada |
| 5 | Ingresos, gastos, balances, agrupaciones y permisos | Aprobada |

### Incidente de inicialización resuelto

Una contraseña de semilla inválida impidió inicializar `usuarios-service`. El usuario confirmó que el incidente se resolvió mediante `ZAROR_RECUPERAR_USUARIOS`.

## Refactorización por capas

Verificación del 1 de diciembre de 2026 en Windows, con Java 21.0.10, Maven Wrapper 3.9.15 y MongoDB `rs0` como primario escribible. Se usaron bases de ensayo con prefijo `zaror_test_*` y puertos dinámicos.

| Verificación | Resultado de esta ejecución |
|---|---|
| `mvnw.cmd -B -ntp clean verify` | PASS. Cuatro JAR ejecutables y ocho pruebas unitarias, con cero fallos, errores u omitidas |
| `verificar.ps1 A3` en Windows PowerShell 5.1 | PASS. 133 respuestas HTTP verificadas. Ejecución `0476291bb82647f8aca11838b2fa2d49` |
| Arranque y Swagger UI | PASS. Los cuatro servicios arrancaron y `/swagger-ui/index.html` devolvió HTTP 200 en cada uno |
| Comparación de OpenAPI | PASS. Coinciden las 29 operaciones, sus parámetros, esquemas, respuestas y seguridad documentada. Las URL de servidor se excluyeron por usar puertos dinámicos |
| Integridad del ZIP de Android | PASS. El SHA-256 coincide con el calculado antes de la refactorización |

Los informes unitarios están en `target/surefire-reports/` de cada módulo y el registro de compilación en `run/refactor-maven.log`. Las especificaciones comparadas se obtuvieron directamente de los JAR anteriores y posteriores durante este encargo y quedaron en `run/openapi-7d9fc54bd4864985938a391e4f464d2e/`. La suite A3 volvió a ejecutar las comprobaciones de autenticación, permisos, persistencia, concurrencia, transacciones y respuestas HTTP.

## Implementación inicial (histórico)

**Fecha local:** 1 de diciembre de 2026, America/Santiago.

**Entorno:** Windows 11, Java Oracle 21.0.10, Maven Wrapper 3.9.15, Spring Boot 4.0.10, MongoDB 9.0.8, PowerShell 7.6.9 y Windows PowerShell 5.1.26100.9818.

## Verificaciones completadas

| Comando / etapa | Resultado |
|---|---|
| `mongosh 'mongodb://127.0.0.1:27187/admin?directConnection=true' --eval 'db.hello()'` | PASS. `rs0`, primario escribible |
| `mvnw.cmd -B -ntp verify` | PASS. 8 pruebas JUnit, 0 fallos, 0 errores, 0 omitidas. Cuatro JAR reempaquetados |
| `verificar.ps1 A1` | PASS. 20 respuestas HTTP en la ejecución `03035a3b4a2e42ea8504ff6dbd6043fa` |
| `verificar.ps1 A2` | PASS. 74 respuestas HTTP en `13e9bbc5e1284160acaba7652a0cefd6` |
| `verificar.ps1 A3` (primera ejecución completa) | PASS. 95 respuestas HTTP en `75c89b05831c4926bf2b7994c0f14c2e` |
| `verificar.ps1 A3` (verificación final, Windows PowerShell 5.1) | PASS. 132 respuestas HTTP en `13b3d1e655104016a088637a2c187a7a` |
| `arrancar.ps1` en Windows PowerShell 5.1 | PASS. Swagger UI devolvió HTTP 200 en los cuatro puertos estándar y Enter cerró los procesos del ensayo |
| Inventario BSON en bases de prueba | PASS. Índice único de bloques, referencias ObjectId, instantes BSON Date, fechas contables String y montos Int64 |
| `Get-FileHash` del ZIP Android | PASS. SHA-256 inicial y final coinciden |

JUnit comprueba la validación de nombre, correo y contraseña, y la firma, el emisor, la audiencia y la expiración de JWT. Cubre además el calendario ordinario y nocturno, un cambio de hora, el reloj inyectado y la validación de monto, descripción y fecha contable. Surefire genera evidencia en cada `target/surefire-reports/`.

Las pruebas HTTP arrancan JAR independientes en puertos dinámicos y usan MongoDB real, con bases `zaror_test_*` y registros aislados por identificador en `run/`. A1 comprueba cuatro roles, credenciales incorrectas, token inválido, acceso interno prohibido, duplicados, último administrador, persistencia y deshabilitación de cuenta, y respuesta 503 ante la detención de usuarios-service. A2 añade disponibilidad, reservas adyacentes y superpuestas, concurrencia, rollback por colisión parcial, persistencia, rechazo, impago, propiedad, multipart real, descarga protegida y estados de pago. A3 añade permisos, valores iniciales, altas manuales, entradas inválidas y balance negativo persistido. OpenAPI respondió con 2, 5, 16 y 6 operaciones.

La ejecución final incluye A1 y A2. Comprueba duplicados y protección del último administrador concurrentes, el índice único de bloques y ausencia de bloqueos huérfanos. Induce un fallo de actualización de comprobante y confirma que el anterior sigue disponible y el nuevo se retira. Induce un fallo de impago y confirma que el estado y los bloques se conservan. También comprueba las carreras de subida e impago y de registro y deshabilitación de espacio. El impago posterior al rechazo de Tesorería conserva el comprobante histórico.

En finanzas, la ejecución final comprueba base vacía, recuperación explícita, persistencia y rechazo de un total fuera de Int64. Compara los 29 métodos, rutas y estados de éxito de OpenAPI con el contrato y examina los registros de procesos del ensayo en busca de los secretos efímeros y hashes BCrypt. Las bases y registros de ensayo se conservan como evidencia.

## Incidencias resueltas

- `mongosh` devolvió inicialmente `EACCES` bajo el aislamiento de red y después `ECONNREFUSED` con red autorizada. Se arrancó el `mongod` existente apuntando al directorio configurado y se verificó su estado primario.
- El primer arranque de Spring falló al vincular una propiedad de enums de Jackson. Se actualizó a `spring.jackson.datatype.enum.fail-on-numbers-for-enums`.
- MongoDB devolvió 263 al usar `listCollections` dentro de la transacción de arranque. El inventario de colecciones ahora se realiza fuera de la transacción.
- Un ensayo multipart del script desempaquetó el objeto de contenido de .NET como una colección, y envió una petición que respondió 415. Se corrigió la devolución del objeto y se repitió el ensayo con éxito.

- En Windows PowerShell 5.1 el tratamiento de arrays JSON y el acceso a registros aún abiertos requerían ajustes en el verificador. Se hizo explícita la enumeración de JSON y se cierran los procesos antes de examinar sus registros. El verificador restaura el entorno previo al terminar.

## Escenarios sin inyección de fallo

El rechazo confirmado de una escritura se induce con un validador temporal en la colección de la base aislada. No se forzó una pérdida real de conexión durante el commit ni se provocó una elección de primario, porque `rs0` usa la instancia de datos existente y una interrupción afectaría a toda la instancia. El comportamiento ante commit incierto y archivo huérfano queda documentado en la arquitectura.

## Verificación manual

El recorrido por la interfaz gráfica de Swagger es una aceptación opcional descrita en el checklist. Las pruebas automatizadas consultan los documentos OpenAPI directamente por HTTP.
