# Aceptación de historias por el Product Owner

**Fecha:** 18/12/2026 · **Acepta:** Product Owner · **Criterio:** Definition of Done de la Práctica 6

El Product Owner recorrió la aplicación completa, levantada con Docker Compose y datos ficticios, con cada rol (profesor, estudiante, centro y tutor legal). El recorrido se hizo sobre `main` más las PR #67, #91 y #97. Con el resultado de ese recorrido, de las pruebas automáticas (CI en verde) y de las evaluaciones con el LLM real (`docs/pruebas/`), acepta las historias siguientes.

| HU | Comprobado en el recorrido | Issue |
|---|---|---|
| HU01 · Calificaciones y asistencia | Registros por alumno con su origen | #1 |
| HU02 · Observaciones del profesorado | Alta, corrección e historial con autor y fecha | #8 |
| HU03 · Alertas de alumnos en riesgo | Alerta de abandono con sus factores, visible para el docente asignado | #68 |
| HU04 · Anonimizar casos antes de reutilizarlos | La recomendación no muestra datos de casos anteriores; reglas en el ADR-0003 | #92 |
| HU05 · Comunicación de posibles casos | Chat como testigo, respuesta empática y alerta pendiente de revisión para el centro | #14 |
| HU06 · Usuarios y permisos | Vínculo del tutor legal; el tutor solo ve al alumno vinculado y no ve los casos | #25 |
| HU07 · Información actual del alumno | Origen y fecha de actualización de cada dato; síntesis del alumno | #85 |
| HU12 · Recomendaciones de actuación | Recomendación con IA, aplicar y descartar medidas; pautas generales sin precedentes | #60 |
| HU13 · Seguimiento de medidas | La medida aplicada queda en seguimiento, con autoría e historial | #73 |

Las issues de HU01, HU02, HU03, HU06 y HU13 se cierran con este registro, porque su código ya está en `main`. Las de HU04, HU05, HU07 y HU12 se cierran al fusionar sus PR (#67, #91 y #97), tras la revisión de otra persona del equipo, como pide `CONTRIBUTING.md`.

**No aceptada:** HU10 (#77). Falta vincular evidencias del historial del alumno al caso (#80 a #83).
