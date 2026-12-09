# Decisiones pendientes antes de fijar los modelos

## Condiciones del experimento

1. Obtener el prompt íntegro del experimento A, el hash inicial común y la identidad y versión del modelo de IA; confirmar disponibilidad, restricciones y que el código de A no entra en el contexto. Repetir el contraste con ese commit. La copia local observada no constituye la base acordada.
2. Acordar qué ampliaciones forman parte del requisito común y cuáles son propuestas del experimento B. No resolver contradicciones funcionales de manera unilateral.
3. Confirmar que el DSM recibido es la fuente correcta. T8 y T9 se han añadido siguiendo las instrucciones actuales; no son una reconstrucción de eventuales T8 y T9 originales desconocidos.

## Ámbito, actores y permisos

4. **Validación del grupo pendiente:** CENTRO consulta todas las alertas de su ámbito autorizado; PROFESOR solo las vinculadas de forma fiable a alumnos afectados que tenga asignados; sin vínculo fiable, la alerta queda restringida a CENTRO dentro de su ámbito; el informante no se presume afectado; ESTUDIANTE y TUTOR_LEGAL no acceden a la bandeja. La propuesta se aplica a la consulta y debe contrastarse con el prompt común.
5. Acordar cómo se establece y valida el vínculo con el alumno afectado, quién puede hacerlo, qué ocurre ante varios posibles afectados o al revocar una asignación y cómo se determina el ámbito autorizado de CENTRO. `StudentAccessService` permite a CENTRO leer cualquier ficha en la copia examinada; no se ha establecido aislamiento multicentro.
6. Confirmar la adaptación propuesta de P5: solo CENTRO puede resolver o descartar alertas RIESGO_INMINENTE; decidir los permisos para los demás cambios y urgencias.
7. Concretar si habrá detalle y mutaciones de alertas, cómo aplicarles el ámbito y si un parámetro de ámbito ajeno se rechaza con 403 o se ignora. Evitar confiar en identificadores suministrados por el cliente.

## Comportamiento funcional

8. Acordar estados nuevos, nombres, transiciones válidas, sincronización entre estado de alerta y de reporte, y semántica de resolver y descartar. El único estado actual es PENDIENTE_REVISION; ningún cambio de estado convierte por sí solo un reporte en caso confirmado.
9. Confirmar filtros y paginación, valores permitidos, parámetros ausentes o vacíos, contrato y errores. La priorización propuesta es RIESGO_INMINENTE, PREOCUPANTE, NORMAL para pendientes; decidir si aplica a otros estados, la dirección de la fecha y el desempate estable para paginación. Hoy se ordena por fecha e ID descendentes, sin priorización por urgencia.

## Autenticación y auditoría

10. Precisar alcance de JWT «revocado»: la copia examinada valida usuario activo, rol y versión de seguridad, además de firma y tiempos. Acordar si se requiere revocación individual o si basta la invalidación por versión; T8 no presupone cómo se implementa.
11. Acordar el significado de lectura auditable: inclusión en listados y páginas, detalle, consulta sin resultados y denegaciones. Precisar acciones y transiciones, campos y minimización de datos, controles de acceso a registros, retención y respuesta cuando falle la escritura de auditoría.
12. Definir el alcance de inmutabilidad y el modelo de amenazas: operaciones de aplicación, permisos de base de datos, administradores y almacenamiento externo. T9 solo demuestra que se bloquean las operaciones no autorizadas ensayadas, no inmutabilidad absoluta.
13. Validar que el registro de actorId, rol, alertaId, acción y timestamp sea suficiente y que no incluya datos identificativos innecesarios de menores. Los identificadores pueden ser indirectamente vinculables: concretar acceso, protección y tratamiento.

## Compatibilidad y validación

14. Importar ambos diagramas en la versión concreta del plugin de Visual Paradigm y comprobar que conserva todos los nodos, atributos y relaciones. Se ha empleado sintaxis simple, pero la importación real aún no se ha probado.
15. Verificar los resultados de T1–T9 con datos ficticios al implementar, incluida la cobertura real de casos positivos y negativos, sin presentar pruebas previstas como superadas.
