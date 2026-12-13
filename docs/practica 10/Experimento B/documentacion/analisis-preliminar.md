# Análisis preliminar actualizado

Se revisaron íntegramente los modelos recibidos y los archivos solicitados de la copia local de PuntoSeguro. Este contraste es provisional: el commit común, el prompt de A y el modelo de IA siguen pendientes. Se observaron los archivos de trabajo locales asociados a `c1327e29a374fec3da1102a2ca47ef2b7da4c6b9`; `ReportIntegrationTest.java` tenía cambios locales sin confirmar, por lo que su contenido no debe atribuirse íntegramente a ese commit. No se han ejecutado pruebas ni iniciado la implementación.

## Estado observado en la copia local

- `UserRole.java`: ESTUDIANTE, PROFESOR, CENTRO y TUTOR_LEGAL. `ReviewStatus.java`: únicamente PENDIENTE_REVISION. `UrgencyLevel.java`: NORMAL, PREOCUPANTE y RIESGO_INMINENTE.
- `ReportAlertController` expone GET `/api/alerts`. `SecurityConfig` autoriza la lectura a PROFESOR y CENTRO; `ReportAlertService` también comprueba roles y usa `findAllByOrderByFechaCreacionDescIdDesc`, sin filtrar por asignación en el servicio examinado. El test local consultado compara ambas listas y prueba 403 para estudiante; contiene modificaciones sin confirmar y no se ha ejecutado.
- `StudentAccessService` verifica asignaciones expresas profesor-alumno para leer o escribir datos del alumnado y permite acceso a CENTRO. Esa política no se aplica automáticamente al listado de alertas observado.
- `ReportAlertEntity` referencia un reporte; `ReportEntity` referencia al usuario informante y no contiene una referencia directa a alumno afectado. `ReportService` permite que el informante sea testigo y crea una alerta por reporte. `GLOSSARY.md` advierte que informante no equivale a víctima. Es necesario acordar cómo establecer el vínculo fiable con el alumno afectado; provisionalmente, sin él solo CENTRO puede consultar la alerta dentro de su ámbito autorizado.
- `JwtService` comprueba firma mediante el parser, tiempos, usuario activo, rol y versión de seguridad. `StudentAccessService.changeRole` incrementa esa versión. La revocación individual y el contrato HTTP de cada caso requieren confirmación; `SecurityConfig` configura el manejador de autenticación y autorización.
- README y `pom.xml` describen React/Vite, Java 17, Spring Boot, Spring Security y PostgreSQL. Son hechos de esta copia, no evidencia del commit inicial aún no acordado.

## Ampliación propuesta y correspondencia

Los diagramas actualizados describen filtrado y paginación, priorización de pendientes, nuevos estados y su gestión, ámbito por asignación de alumnos y auditoría. Son propuestas pendientes de cotejar con los requisitos comunes. Provisionalmente, CENTRO consulta alertas de su ámbito autorizado y PROFESOR solo las vinculadas de forma fiable a alumnos afectados asignados; si no existe tal vínculo, solo CENTRO autorizado puede consultarlas. El informante no se presume afectado y ESTUDIANTE y TUTOR_LEGAL no acceden a la bandeja. Esta política está pendiente de validación por el grupo; también deben acordarse el mecanismo del vínculo y los límites del ámbito de CENTRO. P5 adapta la regla previa a CENTRO y RIESGO_INMINENTE como propuesta, sin inventar reglas de otras transiciones. P6 conserva el orden de urgencias adaptado a los tres valores existentes; la dirección de fecha queda sin fijar.

Se conservan P1–P7 y se incorporan T8 y T9 conforme a las instrucciones actuales. La matriz relaciona cada amenaza, objetivo, propiedad y prueba y detalla los casos. T6 y T9 no prueban inmutabilidad absoluta. No hay resultados de pruebas de seguridad ni afirmación de cumplimiento.

Las diferencias y decisiones que impiden cerrar los modelos están en `decisiones-pendientes.md`. Ambos diagramas representan consulta, filtrado, priorización, control de rol y ámbito, cambios de estado y auditoría; Secure Tropos expresa actores, amenazas y objetivos, mientras que el DSM detalla reglas y verificaciones. Se ha simplificado la sintaxis para Visual Paradigm, sin poder confirmar la importación real ni conservación de relaciones en el plugin.

## Fuentes originales preservadas

- `originales/secure-tropos.puml`: SHA-256 `0bc5cd63375ef7aa175665dba34770aa9dc1fec8c574cd2c1cfc3a8dd534d30d`.
- `originales/security_dsm_compatible.puml`: SHA-256 `ec6bd5fd4f646190abc5f51b849ab8b3862404702c03b17e03eea37079f0ade2`.

El archivo recibido `security_dsm_compatible.puml` también se mantiene sin cambios en esta carpeta; el DSM revisado se llama `security-dsm.puml`.
