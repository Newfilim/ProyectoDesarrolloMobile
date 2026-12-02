# Informe de cambios

## Preparación e inspección

La carpeta de trabajo estaba vacía de código de aplicación y carecía de repositorio Git. Se usó el ZIP de la rama con calendario como referencia en modo lectura, sin extraerlo. Se revisaron navegación, modelos, Room, DataStore, validación de usuarios y gastos, generación de horarios y pruebas de disponibilidad. Se tomó el contrato aprobado del documento como autoridad para zonas, IDs y roles remotos.

## Archivos entregados

- `pom.xml`, `.mvn/wrapper/`, `mvnw`, `mvnw.cmd`, `.gitignore` y `configuracion.env.example` en la raíz de backend.
- `auth-service/`, `usuarios-service/`, `reservas-service/` y `finanzas-service/`, cada uno con POM, fuentes Java, recursos y pruebas JUnit.
- `arrancar.ps1`, `verificar.ps1` y `pruebas/` para ejecución local y pruebas HTTP.
- README, configuración local, contrato REST, arquitectura, checklist, este informe y resultados de pruebas.

## Refactorización por capas

Se redistribuyeron las clases Java de los cuatro módulos en subpaquetes por responsabilidad. Los modelos, enums y DTO que estaban en `Documentos.java`, `Contratos.java` o dentro de otras clases se trasladaron a archivos individuales con sus nombres originales. Se ajustaron los imports, la visibilidad necesaria entre paquetes y la ubicación de las cuatro clases de prueba. Las clases de arranque conservan su paquete raíz, que abarca el escaneo de Spring.

Se conservaron la lógica de los métodos, los componentes de los records, las anotaciones de contrato y persistencia, y la configuración de dependencias. El alcance de esta revisión fue el código Java y estos tres documentos de backend. Las pruebas HTTP usaron nuevas bases aisladas `zaror_test_*`.

## Cierre de la validación local

**Prueba automatizada.** El usuario confirmó que `verificar.ps1 A3` terminó en PASS con 133 respuestas HTTP verificadas. El identificador de ejecución fue `823db30fc97f4b358e65c2b14fd1640f`.

**Pruebas manuales.** El usuario confirmó el arranque de `auth-service` (8080), `usuarios-service` (8081), `reservas-service` (8082) y `finanzas-service` (8083). Aprobó las cinco fases de validación, incluida la persistencia de usuarios tras reiniciar los servicios.

**Incidente resuelto.** Una contraseña de semilla inválida impidió la inicialización de `usuarios-service`. Se recuperó la inicialización mediante `ZAROR_RECUPERAR_USUARIOS`. El detalle de las fases figura en [Resultados de pruebas](RESULTADOS_PRUEBAS.md).

## Integridad de Android y Git

El SHA-256 inicial y final del ZIP se compara con Get-FileHash. El ZIP permanece en su ubicación y se abrió con ZipFile.OpenRead. La carpeta de trabajo carece de árbol Android o Git. No hay rama ni diff local para comparar. Git se consultó en modo lectura.

```powershell
Get-FileHash 'C:\Users\crist\Downloads\ProyectoDesarrolloMobile-feature-calendario-reservas.zip'
```

SHA-256 inicial: `DB928F59337E313759426E32C9C4041F7E24429E5B58D7BCFBDBEEC49C5BAE5B`.
SHA-256 final: `DB928F59337E313759426E32C9C4041F7E24429E5B58D7BCFBDBEEC49C5BAE5B` (coincidencia byte por byte).
