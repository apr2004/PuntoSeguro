# Cobertura de seguridad

La implementación se limita a la organización de alertas en el frontend. Las pruebas ejecutadas son unitarias de filtrado y ordenación; no son pruebas de autorización ni de integración. Ninguna prueba demuestra seguridad integral.

| Propiedad | Estado en B | Pruebas y límite |
|---|---|---|
| P1 JWT | Ya existía infraestructura de autenticación en el proyecto; no se ha cambiado. | No verificada en esta ejecución. Sin pruebas de JWT ausente, manipulado, caducado o revocado. |
| P2 Roles | Protección de lectura existente en backend según revisión anterior; no modificada. | No verificada en esta ejecución. |
| P3 Ámbito | No implementado en la ampliación; la política y vínculo al alumno afectado siguen pendientes. | No verificada; faltan casos de ámbitos, testigos y ausencia de vínculo. |
| P4 Filtros | Hay selección de valores para el filtrado local en interfaz. | Las pruebas verifican la intersección, no validación de entradas ni seguridad en servidor. No protege contra solicitudes manipuladas. |
| P5 Escritura | No se han añadido operaciones de resolución o descarte. | No aplicable a la funcionalidad nueva; no se ha evaluado el resto del proyecto. |
| P6 Prioridad | La vista por revisar prioriza RIESGO_INMINENTE y después ordena por fecha en ambos grupos. | Prueba unitaria superada para esa regla del prompt. No cumple la ordenación estricta de los tres niveles descrita en DSM; discrepancia pendiente de resolver. |
| P7 Auditoría | No implementada por esta ampliación. | No verificada; sin pruebas de registro, datos personales o inmutabilidad. |

P3 y P7 son carencias materiales para los objetivos de los modelos. Las pruebas de B no cubren la mayoría de T1–T9 y la prueba funcional de prioridad cubre solo parte de T7.
