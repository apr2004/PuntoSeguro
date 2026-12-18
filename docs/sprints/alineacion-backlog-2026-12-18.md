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
| HU04 · Anonimizar casos antes de reutilizarlos | en curso | #92 (nueva) | Reglas en el ADR-0003; tareas cubiertas por las PR #56 y #67 |
| HU05 · Comunicación de posibles casos | en curso | #14 (reabierta) | Falta repetir la evaluación del chatbot con resultado satisfactorio |
| HU06 · Usuarios y permisos | en revisión | #25 | Implementada; pendiente de aceptación |
| HU07 · Información actual del alumno | en curso | #85 (nueva) | Implementada en las PR #24, #37 y #54 sin issue; falta la fecha de actualización (PR #91) |
| HU08, HU09, HU11, HU14 | pendiente / backlog | — | Sin empezar |
| HU10 · Registrar caso con fundamento | pendiente / backlog | #77 (nueva) | Parcial (PR #56): falta vincular evidencias |
| HU12 · Recomendaciones de actuación | en curso | #60 | Repriorizada ([registro](repriorizacion-hu12.md)); PR #67 en revisión |
| HU13 · Seguimiento de medidas | en revisión | #73 (nueva) | Implementada en la PR #56 sin issue; pendiente de aceptación |

## Correcciones realizadas

- **ClickUp:** se han actualizado los estados de las historias y sus subtareas según el criterio anterior, con un comentario de trazabilidad en cada historia afectada.
- **GitHub:**
  - Se han creado las issues de HU03, HU04, HU07, HU10 y HU13, con sus tareas cerradas o abiertas según lo que de verdad está implementado.
  - La PR #54 (síntesis académica de la práctica 11), de Javier, queda enlazada a la HU07.
  - Se han reabierto #8 y #14, que estaban cerradas sin aceptación registrada (ver [cierre del Sprint 1](sprint-1-cierre.md)).
  - Se ha comentado en #17 que la PR #56 se cerró contra ella por error.

## Decisiones

- **Sprints en ClickUp.** El equipo mantiene todo el backlog en una única lista, «Sprint 1 (5/10 - 18/10)». Lo que se está trabajando se distingue por el estado (*sprint backlog*, *en curso*, *en revisión*), no por la lista.
- **Anonimización.** El Must Have del ConOps se precisa en el [ADR-0003](../adr/0003-anonimizacion-por-disociacion-en-la-reutilizacion.md). La anonimización se aplica al repositorio reutilizable, que solo contiene categorías agregadas de al menos tres alumnos. El expediente del centro sigue asociado al alumno, como exige la HU10, y lo protegen los permisos.

## Pendiente

- Aceptar en Sprint Review, con demo y datos ficticios, las historias *en revisión*, y cerrar sus issues.
- HU05: repetir la evaluación del chatbot con resultado satisfactorio.
- HU10: vincular evidencias del historial del alumno al caso (#80 a #83).
