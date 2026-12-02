# Arquitectura del backend

```mermaid
flowchart LR
  Cliente --> Auth["auth-service · 8080"]
  Cliente --> Usuarios["usuarios-service · 8081"]
  Cliente --> Reservas["reservas-service · 8082"]
  Cliente --> Finanzas["finanzas-service · 8083"]
  Auth --> Usuarios
  Reservas --> Usuarios
  Finanzas --> Usuarios
  Usuarios --> U[(zaror_usuarios_db)]
  Reservas --> R[(zaror_reservas_db)]
  Finanzas --> F[(zaror_finanzas_db)]
  Reservas --> Disco[Directorio privado de comprobantes]
```

Cada aplicación tiene su propio POM y JAR ejecutable. Los controladores reciben DTO de entrada y devuelven DTO de respuesta. Los repositorios son los únicos conectados a las colecciones de negocio de su servicio. Las aplicaciones no tienen dependencias Maven entre sí. El código pequeño de seguridad y errores se replica en cada módulo para mantener los despliegues independientes.

## Organización de paquetes Java

La clase de arranque `*Application` permanece en el paquete raíz de cada servicio. El escaneo de Spring parte de esa raíz e incluye los subpaquetes de componentes, seguridad y persistencia.

| Paquete raíz | Subpaquetes |
|---|---|
| `cl.zaror.auth` | `client`, `controller`, `dto`, `exception`, `model`, `security`, `service` |
| `cl.zaror.usuarios` | `config`, `controller`, `dto`, `exception`, `model`, `repository`, `security`, `service` |
| `cl.zaror.reservas` | `client`, `config`, `controller`, `dto`, `exception`, `model`, `repository`, `security`, `service` |
| `cl.zaror.finanzas` | `client`, `config`, `controller`, `dto`, `exception`, `model`, `repository`, `security`, `service` |

Cada modelo, enum y DTO ocupa un archivo propio. `config` contiene la inicialización de MongoDB en los servicios que lo usan. `security` agrupa los filtros, las reglas de acceso y los beans de JWT. `client` contiene el cliente HTTP interno, y `exception` agrupa la excepción y el manejo de errores existentes. Las pruebas unitarias están en el paquete de la clase que verifican.

## Identidad y autorización

Usuarios verifica BCrypt. Auth emite JWT HS256 de ocho horas con issuer `zaror-backend`, audiencia `zaror-android` y ObjectId permanente como subject. Los cuatro servicios verifican el JWT localmente y consultan el estado y rol vigentes. Auth, reservas y finanzas usan RestClient hacia usuarios, con conexión de 2 segundos y lectura de 5. La autenticación de servicio usa un secreto independiente. Los listados de reservas resuelven nombres por lote.

La clave simétrica se comparte entre aplicaciones, de modo que un proceso con acceso a ella también puede firmar tokens. Usa las URI HTTP únicamente en desarrollo local. Antes de exponer el sistema, configura HTTPS, una red privada entre servicios y gestión de claves. Deshabilitar una cuenta invalida las siguientes solicitudes con su JWT. Una solicitud concurrente ya autorizada puede terminar. Descartar el JWT en el cliente no invalida copias hasta que expire.

## Reservas y comprobantes

Espacios, reservas y bloques permanecen juntos para comprobar el espacio y registrar reserva y bloqueos en la misma transacción. El índice único `espacioId,inicio` decide las colisiones. Un bloqueo local abarca el commit y serializa las escrituras sensibles en el proceso. No extiende esa garantía a múltiples réplicas de la aplicación. En usuarios, el bloqueo local protege la comprobación y actualización del último administrador. Reservas vuelve a ejecutar la transacción hasta tres veces para fallos etiquetados como transitorios y propaga un resultado de commit incierto para evitar repetir escrituras a ciegas.

El calendario se genera en America/Santiago, con jornadas ordinarias 08:00–22:00 y cierre a las 02:00 tras viernes y sábado. Un límite inexistente o ambiguo por cambio de hora se omite, al igual que el intervalo si no dura exactamente 60 minutos reales. El tramo posterior a medianoche corresponde a la fecha de apertura, que debe seguir siendo seleccionable.

El archivo y MongoDB tienen durabilidad independiente. Se escribe el archivo con un nombre generado antes de actualizar su referencia condicionalmente. Si falla la actualización se verifica la referencia actual antes de limpiar. Si la lectura falla o el resultado sigue siendo incierto, se conserva el archivo para revisión. Esto puede dejar un archivo huérfano. El comprobante anterior se elimina tras confirmar el cambio. Confirmar un pago solo cambia el estado embebido. Finanzas registra movimientos manuales.

## Contrato remoto

La referencia Android usa IDs numéricos, Room y preferencias de DataStore. El backend usa ObjectId BSON y cadenas hex en los DTO, zona de negocio fija, días ISO e identidad desde el token. Los comprobantes se descargan con autorización. Las rutas internas de disco permanecen privadas. La validación de horarios, posesión, estado y rol se ejecuta en el servidor.
