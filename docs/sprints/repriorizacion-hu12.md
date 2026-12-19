# Cambio de prioridad: HU12 — Recomendaciones de actuación

**Fecha:** 18/12/2026 · **Decide:** Product Owner · **Procedimiento:** «Cambios de requisito» del acuerdo de trabajo (Práctica 6)

## Qué cambia

La HU12 ([ClickUp](https://app.clickup.com/t/869fc76kq), [#60](https://github.com/apr2004/PuntoSeguro/issues/60)) pasa de *pendiente / backlog* con prioridad alta a *sprint backlog* con prioridad urgente. El equipo mantiene todo el backlog en una única lista de ClickUp, «Sprint 1 (5/10 - 18/10)», y el estado indica qué se está trabajando; la HU12 sigue en esa lista.

No es un requisito nuevo. El ConOps ya lo recoge:
- el objetivo «obtener orientación basada en información de casos anteriores» (§4.3);
- el «motor basado en el feedback y correspondencia de casos» (§5.1);
- el ejemplo de trazabilidad «Anonimización de casos» de la Práctica 6.

Lo que cambia es su prioridad. En la priorización MoSCoW del ConOps (§5.2) se promueven de **Should Have** a **Must Have** el «Motor de contraste y recomendación por casos análogos» y la «Explicación al recomendar una medida», que son los requisitos que cubre la HU12.

## Por qué

El ConOps plantea que el sistema mejore con el uso apoyándose en los casos ya confirmados y resueltos por el centro. Hoy eso no ocurre:

- La PR #56 implementó la búsqueda de Precedentes. Agrupa las Medidas de Casos confirmados reutilizables por tipo de acoso y Reiteración, con un mínimo de tres alumnos por grupo. Pero es una estadística que el LLM no usa.
- No se puede marcar una recomendación como aplicada o descartada, así que el resultado de lo que se hace no vuelve al sistema.

Es la diferencia más visible entre el producto y el ConOps. Por eso se adelanta frente al resto del backlog pendiente.

## Decisiones asociadas

- **Privacidad:** al LLM solo le llegan datos agregados de los Precedentes, nunca texto libre, fechas ni identificadores ([ADR-0002](../adr/0002-precedentes-agregados-sin-texto-libre.md)). La HU04 (anonimización, #92) se trabaja junto a la HU12: sus reglas quedan en el [ADR-0003](../adr/0003-anonimizacion-por-disociacion-en-la-reutilizacion.md), que también precisa el requisito Must Have de anonimización del ConOps.
- **Vocabulario:** se añaden al [glosario](../../GLOSSARY.md) los términos *Medida*, *Precedente* y *Recomendación de actuación*.
- **Criterios de aceptación:** los del checklist de la HU12 en ClickUp, sin cambios. La issue #60 los copia.

## Estado de las tareas

| Tarea | GitHub | ClickUp | Estado |
|---|---|---|---|
| Buscar y comparar con casos confirmados anonimizados | #61 | en revisión | Implementada en la PR #56 |
| Explicar los factores de coincidencia y los resultados conocidos | #62 | en revisión | Implementada en la PR #56 |
| Preparar la respuesta cuando no hay precedentes adecuados | #63 | en revisión | Implementada en la PR #56 |
| Redactar con el LLM la recomendación a partir de los Precedentes y del contexto del alumno | #64 | en revisión | Implementada en la PR #67 |
| Probar con casos ficticios que la recomendación no revela identidades y solo usa Precedentes | #65 | en revisión | Implementada en la PR #67; evaluación en `docs/pruebas/HU12-recomendaciones-casos-ficticios.md` |
| Permitir marcar una recomendación como aplicada o descartada con una observación | #66 | en revisión | Implementada en la PR #67 |

En ClickUp, *en revisión* significa «implementada, pendiente de aceptación en Sprint Review». La HU12 sigue *en curso* hasta que se acepte.

La PR #56 indicaba `Closes #17` (HU05), pero también incluía trabajo de HU03 (#68), HU10 (#77, parcial), HU12 y HU13 (#73). Se ha dejado constancia en #17 y ese trabajo tiene ahora su issue en GitHub.

## Pendiente

- Aceptación de la HU12 y la HU04 en Sprint Review, con una demo con datos ficticios.
