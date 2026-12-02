# Aceptación manual en Swagger

Ejecuta `arrancar.ps1` en perfil dev. Abre cada Swagger y reusa los JWT de las cuentas demo según el rol necesario.

| Servicio | Swagger | Operaciones |
|---|---|---:|
| Auth | http://127.0.0.1:8080/swagger-ui/index.html | 2 |
| Usuarios | http://127.0.0.1:8081/swagger-ui/index.html | 5 |
| Reservas | http://127.0.0.1:8082/swagger-ui/index.html | 16 |
| Finanzas | http://127.0.0.1:8083/swagger-ui/index.html | 6 |

- [ ] Inicia sesión con las cuatro cuentas y verifica su rol. En cada Swagger usa **Authorize** con el valor del JWT.
- [ ] Con administrador lista, crea y edita un usuario. Repite un correo con otra capitalización y espera 409. Intenta desactivar el último administrador y espera 409.
- [ ] Con residente consulta espacios, elige una fecha futura y reserva uno o más bloques devueltos por disponibilidad. Repite un bloque y espera 409. Consulta mis reservas.
- [ ] Con administrador aprueba una reserva y rechaza otra. Comprueba que el rechazo libera sus horas.
- [ ] Con el residente dueño adjunta una imagen válida. Con otro residente verifica 404. Con Tesorería descarga, rechaza, solicita reenvío y confirma. Verifica 403 al descargar como administrador.
- [ ] Antes de movimientos manuales, comprueba resumen 300000 / 160000 / 140000. Con Tesorería registra un ingreso y un gasto. Consulta el resumen y el desglose. Verifica acceso de Directiva a detalle y de residente solo a resumen.
- [ ] Abre `/v3/api-docs` en cada puerto y compara rutas, métodos y esquemas con el contrato. Las rutas internas están fuera del documento público.
