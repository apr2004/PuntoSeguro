# Alineación del backlog entre ClickUp, GitHub y el repositorio

**Fecha:** 18/12/2026 · **Responsable:** Product Owner

El estado de ClickUp, GitHub y el código se había desalineado. Varias tareas estaban implementadas y fusionadas mientras ClickUp las seguía mostrando como pendientes, y la PR #56 incluía trabajo de historias que no tenían issue en GitHub. Este registro deja constancia de cómo se han alineado. No declara aceptada ninguna historia: eso sigue correspondiendo a la Sprint Review, según la Definition of Done de la Práctica 6.

## Criterio aplicado

| Situación | ClickUp | GitHub |
|---|---|---|
| Tarea implementada y fusionada | *en revisión* | tarea cerrada |
| Tarea de revisión ya realizada | *completados* | tarea cerrada |
| Historia con todas sus tareas implementadas, pendiente de aceptación | *en revisión* | historia abierta |
| Historia con trabajo pendiente | *en curso* o *pendiente / backlog* | historia abierta |
| Historia aceptada en Sprint Review | *completados* (lo cambia el Product Owner) | historia cerrada |

ClickUp sigue siendo la fuente del Product Backlog y de los criterios de aceptación (el checklist de cada historia). GitHub replica las historias con trabajo empezado, con sus tareas como sub-issues.

## Estado de las historias

| HU | ClickUp | GitHub | Situación |
|---|---|---|---|
| HU01 · Calificaciones y asistencia | en revisión | #1 | Implementada; pendiente de aceptación |
| HU02 · Observaciones del profesorado | en revisión | #8 (reabierta) | Implementada; pendiente de aceptación |
| HU03 · Alertas de alumnos en riesgo | en revisión | #68 (nueva) | Implementada en la PR #56 sin issue; pendiente de aceptación |
| HU04 · Anonimizar casos antes de reutilizarlos | pendiente / backlog | — | Pendiente (ver «Riesgos abiertos») |
| HU05 · Comunicación de posibles casos | en curso | #14 (reabierta) | Falta repetir la evaluación del chatbot con resultado satisfactorio |
| HU06 · Usuarios y permisos | en revisión | #25 | Implementada; pendiente de aceptación |
| HU07, HU08, HU09, HU11, HU14 | pendiente / backlog | — | Sin empezar |
| HU10 · Registrar caso con fundamento | pendiente / backlog | #77 (nueva) | Parcial (PR #56): falta vincular evidencias |
| HU12 · Recomendaciones de actuación | en curso | #60 | Repriorizada ([registro](repriorizacion-hu12.md)); PR #67 en revisión |
| HU13 · Seguimiento de medidas | en revisión | #73 (nueva) | Implementada en la PR #56 sin issue; pendiente de aceptación |

## Correcciones realizadas

- **ClickUp:** se han actualizado los estados de las historias y sus subtareas según el criterio anterior, con un comentario de trazabilidad en cada historia afectada.
- **GitHub:**
  - Se han creado las issues de HU03, HU10 y HU13, con sus tareas cerradas o abiertas según lo que de verdad está implementado.
  - Se han reabierto #8 y #14, que estaban cerradas sin aceptación registrada (ver [cierre del Sprint 1](sprint-1-cierre.md)).
  - Se ha comentado en #17 que la PR #56 se cerró contra ella por error.

## Riesgos abiertos

- **Anonimización (Must Have del ConOps).** El ConOps exige disociar identificadores antes de almacenar cualquier expediente, pero los Casos confirmados guardan su fundamento y las Medidas su descripción en texto libre. La reutilización ya no depende de ello: a las recomendaciones solo llegan datos agregados ([ADR-0002](../adr/0002-precedentes-agregados-sin-texto-libre.md)). Aun así, la HU04 sigue pendiente y debe planificarse.
- **Trabajo sin historia.** La síntesis académica de la PR #54 (práctica 11) se relaciona con HU07 y HU11, pero no está vinculada a ninguna. El Product Owner debe decidir a cuál pertenece.
- **Sprints en ClickUp.** Todo el backlog está en la lista «Sprint 1 (5/10 - 18/10)» y no hay listas para sprints posteriores. Hay que crear la del sprint en curso en el próximo Sprint Planning y mover a ella las historias que entren.
