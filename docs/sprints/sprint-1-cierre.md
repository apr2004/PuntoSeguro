# Cierre del Sprint 1 — registro reconstruido

**Periodo planificado:** 5–18 de octubre de 2026 · **Registro preparado:** 13 de diciembre de 2026.

Este documento consolida la evidencia disponible en el repositorio, GitHub y ClickUp. No existe acta de Sprint Review ni evidencia de que se celebrara una demo; por tanto, lo siguiente es una reconstrucción del estado, no un acta de una reunión celebrada.

## Objetivo y demo propuesta

El sprint planificó HU01, HU02, HU05 y HU06. La demo reproducible debe usar únicamente las cuentas y datos ficticios del perfil `dev` y recorrer:

1. Consultar y modificar datos académicos de prueba (HU01).
2. Crear una Observación como profesor y revisar su historial de cambios (HU02).
3. Enviar una conversación ficticia, comprobar la respuesta del chatbot y mostrar la alerta al equipo del centro (HU05).
4. Iniciar sesión con cada rol y demostrar los accesos permitidos y denegados, incluido el acceso de tutor legal solo a alumnos vinculados (HU06; implementación y pruebas automatizadas disponibles, demo/aceptación pendientes).

No se declara aceptado un flujo que no tenga evidencia de ejecución y revisión por el equipo.

## Criterios de aceptación y evidencia

| HU | Criterio resumido | Estado según evidencia disponible | Evidencia / pendiente |
|---|---|---|---|
| HU01 | Calificaciones y asistencias pertenecen al alumno; acceso autenticado; errores conservan datos previos | Implementación y pruebas de integración presentes; aceptación de la demo no registrada | `AuthIntegrationTest`; ClickUp aún muestra la HU en Sprint Backlog |
| HU02 | El docente asignado registra/corrige Observaciones; se conservan autor, fechas e historial; centro consulta | Implementación y pruebas de integración presentes; aceptación de la demo no registrada | `ObservationIntegrationTest`; ClickUp aún muestra la HU en Sprint Backlog |
| HU05 | El Informante puede ser testigo; recibe orientación segura; se guarda Reporte y se crea alerta | Parcial. La primera reevaluación local con `qwen3:8b` respondió los 4 casos, pero el test falló en dos aperturas empáticas; se reforzó la respuesta determinista y la pauta de empatía. La repetición tras el ajuste no terminó | PR #49 y `docs/pruebas/HU05-chatbot-casos-mock.md`; falta repetir con modelo cloud configurado y actualizar la PR |
| HU06 | Roles y vínculo tutor legal-alumno limitan los datos consultables | Implementación disponible; `StudentAccessIntegrationTest` pasó 3/3; aceptación de demo/equipo pendiente | `StudentAccessIntegrationTest`; ClickUp mantiene Sprint Backlog en la instantánea consultada; el detalle mostraba 4 subtareas sin resolver y 2 elementos de checklist pendientes |

**Criterio para declarar aceptación:** la historia y sus criterios están implementados, demostrados con datos ficticios y revisados; las pruebas automatizadas aplicables pasan. Una prueba omitida por falta de LLM o una demo no registrada no cuenta como aceptación.

## Arrastre y decisión de cierre

ClickUp mostró los cuatro elementos del sprint en estado **Sprint Backlog**; la lista indicaba progreso de HU01 0/4, HU02 0/4, HU05 0/3 y HU06 0/2. En el detalle HU06 constan 4 subtareas sin resolver y 2 elementos de checklist pendientes. En la lista había otros 13 elementos en pendiente/backlog. La pantalla no aporta resultados de Review ni Retrospectiva.

- **Arrastrar:** cerrar primero la evaluación HU05 cuando los cuatro casos pasen con el modelo elegido; demostrar la implementación de TUTOR_LEGAL y la autorización por vínculo para HU06.
- **Revalidar estado:** el Product Owner debe actualizar ClickUp y confirmar en una Sprint Review qué criterios se aceptan. No cerrar HU05 por la sola existencia de una evaluación con un fallo.
- **Cierre administrativo:** este registro no declara el sprint completado. Deja las decisiones y el trabajo pendiente trazables para revisión del equipo.

## Actualización del 18/12/2026

Se han alineado los estados de ClickUp y GitHub con la evidencia de este registro. HU01, HU02 y HU06 pasan a *en revisión* y HU05 a *en curso*. Se reabren #8 y #14, que estaban cerradas sin aceptación registrada. Ninguna historia del sprint se declara aceptada. Detalle en [alineacion-backlog-2026-12-18.md](alineacion-backlog-2026-12-18.md). El 18/12/2026 el Product Owner aceptó HU01, HU02, HU05 y HU06 ([registro de aceptación](aceptacion-po-2026-12-18.md)).
