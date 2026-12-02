# Zaror EA3 — Backend

Cuatro aplicaciones Spring Boot 4.0.10 en Java 21, empaquetadas con Maven Wrapper 3.9.15.

| Servicio | Puerto | Responsabilidad |
|---|---:|---|
| auth-service | 8080 | Inicio de sesión y emisión de JWT |
| usuarios-service | 8081 | Cuentas, roles y verificación de identidad |
| reservas-service | 8082 | Espacios, horarios, reservas y comprobantes |
| finanzas-service | 8083 | Ingresos, gastos y agregaciones |

Desde esta carpeta, ejecuta ` .\mvnw.cmd verify ` con Java 21. Consulta [Configuración local](CONFIGURACION_LOCAL.md) para preparar el entorno y ejecutar ` .\arrancar.ps1 `. En desarrollo, cada servicio expone Swagger en `/swagger-ui/index.html` y OpenAPI en `/v3/api-docs`.

- [Contrato API](CONTRATO_API.md)
- [Arquitectura](ARQUITECTURA_BACKEND.md)
- [Verificación en Swagger](CHECKLIST_SWAGGER.md)
- [Resultados de pruebas](RESULTADOS_PRUEBAS.md)
- [Informe de cambios](INFORME_CAMBIOS.md)
