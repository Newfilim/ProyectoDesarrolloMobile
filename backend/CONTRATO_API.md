# Contrato REST de Zaror

Las solicitudes y respuestas JSON usan UTF-8. Envía `Authorization: Bearer <token>` salvo en login. Los IDs son cadenas hexadecimales de 24 caracteres. Las fechas operativas y contables usan `yyyy-MM-dd`, y los instantes usan ISO 8601 UTC con sufijo `Z`. El servidor aplica America/Santiago. Montos en CLP enteros positivos de tipo long en las entradas. Listados como arrays JSON. Reservas por inicio descendente, movimientos por fecha descendente, usuarios y espacios por nombre. En caso de empate se ordena por ID ascendente.

R = RESIDENTE, A = ADMINISTRADOR, T = TESORERÍA (`TESORERIA` en JSON), D = DIRECTIVA. «Propio» significa titular de la reserva autenticado. Los endpoints están repartidos entre cuatro bases URL locales.

## auth-service · http://127.0.0.1:8080

| Método | Ruta | Roles | Entrada | Respuesta éxito |
|---|---|---|---|---|
| POST | /api/auth/login | Público | correo, contrasena | 200 LoginResponse |
| GET | /api/auth/me | R A T D | — | 200 UsuarioResponse |

## usuarios-service · http://127.0.0.1:8081

| Método | Ruta | Roles | Entrada | Respuesta éxito |
|---|---|---|---|---|
| GET | /api/usuarios | A | — | 200 UsuarioResponse[] |
| GET | /api/usuarios/{id} | A | — | 200 UsuarioResponse |
| POST | /api/usuarios | A | nombre,correo,contrasena,rol | 201 UsuarioResponse |
| PUT | /api/usuarios/{id} | A | nombre,correo | 200 UsuarioResponse |
| PATCH | /api/usuarios/{id}/estado | A | activo | 200 UsuarioResponse |

## reservas-service · http://127.0.0.1:8082

| Método | Ruta | Roles | Entrada | Respuesta éxito |
|---|---|---|---|---|
| GET | /api/espacios | R A T D | — | 200 EspacioResponse[] |
| GET | /api/espacios/{id} | R A T D | — | 200 EspacioResponse |
| PATCH | /api/espacios/{id}/estado | A | habilitado | 200 EspacioResponse |
| GET | /api/espacios/{id}/disponibilidad?fecha=yyyy-MM-dd | R A | fecha | 200 DisponibilidadResponse |
| POST | /api/reservas | R | espacioId,fechaOperativa,inicio,fin | 201 ReservaResponse |
| GET | /api/reservas/mis-reservas | R | — | 200 ReservaResponse[] |
| GET | /api/reservas | A | — | 200 ReservaResponse[] |
| GET | /api/reservas/{id} | R propio o A | — | 200 ReservaResponse |
| PATCH | /api/reservas/{id}/aprobar | A | sin cuerpo | 200 ReservaResponse |
| PATCH | /api/reservas/{id}/rechazar | A | sin cuerpo | 200 ReservaResponse |
| PATCH | /api/reservas/{id}/rechazar-impago | A | sin cuerpo | 200 ReservaResponse |
| GET | /api/pagos | T | — | 200 PagoResponse[] |
| POST | /api/pagos/{reservaId}/comprobante | R propio | multipart campo archivo | 200 ReservaResponse |
| GET | /api/pagos/{reservaId}/comprobante | R propio o T | — | 200 binario JPEG/PNG |
| PATCH | /api/pagos/{reservaId}/confirmar | T | sin cuerpo | 200 PagoResponse |
| PATCH | /api/pagos/{reservaId}/rechazar | T | sin cuerpo | 200 PagoResponse |

## finanzas-service · http://127.0.0.1:8083

| Método | Ruta | Roles | Entrada | Respuesta éxito |
|---|---|---|---|---|
| GET | /api/ingresos | T D | — | 200 IngresoResponse[] |
| POST | /api/ingresos | T | descripcion,monto,fecha | 201 IngresoResponse |
| GET | /api/gastos | T D | — | 200 GastoResponse[] |
| POST | /api/gastos | T | descripcion,monto,fecha,categoria | 201 GastoResponse |
| GET | /api/finanzas/resumen | R T D | — | 200 ResumenFinancieroResponse |
| GET | /api/finanzas/gastos-por-categoria | T D | — | 200 GastoPorCategoriaResponse[] |


## Representaciones

| DTO | Campos |
|---|---|
| UsuarioResponse | id, nombre, correo, rol, activo |
| LoginResponse | token, tipoToken (`Bearer`), expiraEn (28800), usuario (UsuarioResponse) |
| EspacioResponse | id, nombre, capacidadMaxima, habilitado |
| BloqueHorarioResponse | inicio, fin, disponible |
| DisponibilidadResponse | espacioId, fechaOperativa, habilitado, bloques (lista de BloqueHorarioResponse) |
| ReservaResponse | id, usuarioId, nombreUsuario, espacioId, nombreEspacio, fechaOperativa, inicio, fin, estado, pago |
| Pago embebido de respuesta | estado, comprobanteUrl. Puede ser nulo, y su URL puede ser nula |
| PagoResponse | reservaId, usuarioId, nombreUsuario, espacioId, nombreEspacio, fechaOperativa, inicio, fin, estadoReserva, estadoPago, comprobanteUrl |
| IngresoResponse | id, descripcion, monto, fecha |
| GastoResponse | id, descripcion, monto, fecha, categoria |
| ResumenFinancieroResponse | ingresos, gastos, balance |
| GastoPorCategoriaResponse | categoria, total |

Estados de reserva `PENDIENTE`, `APROBADA`, `RECHAZADA`, `CANCELADA`. Estados de pago `PENDIENTE`, `EN_REVISION`, `CONFIRMADO`, `RECHAZADO`. Categorías en orden `SERVICIOS_BASICOS`, `LIMPIEZA`, `INSUMOS`, `MANTENIMIENTO`, `MEJORAS`, `OTROS`.

## Validación de entradas

- Usuario: nombre recortado de 1 a 100 caracteres, correo válido normalizado y de hasta 254 caracteres. La contraseña de alta debe tener al menos 8 caracteres y hasta 72 bytes UTF-8. No se recorta. El cuerpo de edición admite solo nombre y correo.
- Espacio y usuario: envía un booleano JSON explícito para los cambios de estado. Un espacio deshabilitado conserva sus reservas previas.
- Reserva: usa una fecha de apertura vigente y los límites exactos de uno o más bloques consecutivos. El primer bloque debe comenzar en el futuro. Los horarios nocturnos forman parte de la fecha operativa de apertura.
- Finanzas: descripción recortada de hasta 250 caracteres, con un mínimo de cinco caracteres para gastos. Monto entero JSON estrictamente positivo y fecha válida hasta hoy en America/Santiago.
- El servidor rechaza campos desconocidos, tipos incorrectos y valores fuera del rango admitido.

## Ejemplos

`POST http://127.0.0.1:8080/api/auth/login`

```json
{"correo":"residente@zaror.cl","contrasena":"<contraseña externa>"}
```

```json
{"token":"<JWT>","tipoToken":"Bearer","expiraEn":28800,"usuario":{"id":"0123456789abcdef01234567","nombre":"Residente de prueba","correo":"residente@zaror.cl","rol":"RESIDENTE","activo":true}}
```

`POST http://127.0.0.1:8081/api/usuarios` (administrador, respuesta 201)

```json
{"nombre":"Residente nuevo","correo":"nuevo@zaror.cl","contrasena":"<contraseña de alta>","rol":"RESIDENTE"}
```

```json
{"id":"0123456789abcdef01234569","nombre":"Residente nuevo","correo":"nuevo@zaror.cl","rol":"RESIDENTE","activo":true}
```

`POST http://127.0.0.1:8082/api/reservas`. Selecciona límites consecutivos devueltos por disponibilidad. Fin exclusivo.

```json
{"espacioId":"000000000000000000000001","fechaOperativa":"2026-12-18","inicio":"2026-12-18T13:00:00Z","fin":"2026-12-18T14:00:00Z"}
```

```json
{"id":"0123456789abcdef01234568","usuarioId":"0123456789abcdef01234567","nombreUsuario":"Residente de prueba","espacioId":"000000000000000000000001","nombreEspacio":"Quincho","fechaOperativa":"2026-12-18","inicio":"2026-12-18T13:00:00Z","fin":"2026-12-18T14:00:00Z","estado":"PENDIENTE","pago":null}
```

Para subir un comprobante, envía JPEG o PNG de hasta 10 MiB en el campo `archivo` con `multipart/form-data`. La respuesta devuelve la reserva actualizada. Resuelve `comprobanteUrl` contra el puerto 8082 y descarga con Bearer. La respuesta es binaria y lleva `Cache-Control: no-store` y `X-Content-Type-Options: nosniff`.

`POST http://127.0.0.1:8083/api/gastos`

```json
{"descripcion":"Insumos de limpieza","monto":12000,"fecha":"2026-11-10","categoria":"LIMPIEZA"}
```

`GET http://127.0.0.1:8083/api/finanzas/resumen`, ejemplo de semilla antes de registrar gastos adicionales.

```json
{"ingresos":300000,"gastos":160000,"balance":140000}
```

## Errores

```json
{"estado":409,"codigo":"HORARIO_OCUPADO","mensaje":"Uno o más horarios seleccionados ya no están disponibles."}
```

| HTTP | Código | Caso |
|---:|---|---|
| 400 | DATOS_INVALIDOS | Campos, formatos, ID o selección inválidos |
| 401 | SESION_INVALIDA | Credenciales, cuenta deshabilitada o token ausente, inválido o vencido |
| 403 | ROL_NO_PERMITIDO | Rol sin permiso |
| 404 | NO_ENCONTRADO | Recurso inexistente, archivo ausente o recurso ajeno a un residente |
| 409 | CORREO_DUPLICADO | Correo normalizado repetido |
| 409 | ULTIMO_ADMINISTRADOR | Se intentó desactivar el último administrador activo |
| 409 | HORARIO_OCUPADO | El índice único rechazó un bloqueo de horario |
| 409 | ESPACIO_DESHABILITADO | Se intentó reservar un espacio deshabilitado |
| 409 | TRANSICION_INVALIDA | Estado de reserva o pago incompatible |
| 413 | ARCHIVO_DEMASIADO_GRANDE | Comprobante sobre el límite |
| 415 | FORMATO_NO_ADMITIDO | Tipo de solicitud o contenido de archivo no admitido |
| 500 | ERROR_INTERNO | Fallo inesperado, inconsistencia o total fuera de rango Int64 |
| 503 | DEPENDENCIA_NO_DISPONIBLE | La consulta a usuarios-service falló |

## API interna (8081)

Solo consumidores del backend. Requiere `X-Internal-Service-Secret`. Los tres endpoints devuelven identidad con los campos de UsuarioResponse. La búsqueda por lote incluye usuarios inactivos para resolver nombres históricos.

| Método | Ruta | Entrada | Salida |
|---|---|---|---|
| POST | /internal/usuarios/validar-credenciales | correo, contrasena en JSON | Identidad activa o 401 |
| GET | /internal/usuarios/{id} | ID en la ruta | Identidad vigente o 404 |
| POST | /internal/usuarios/consultar-por-ids | `{"ids":["0123456789abcdef01234567"]}` | Identidades encontradas |
