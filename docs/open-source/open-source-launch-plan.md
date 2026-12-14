# Plan de preparación y lanzamiento Open Source — PuntoSeguro

## Visión y estado

Abrir PuntoSeguro permite auditar y mejorar un prototipo educativo por desarrolladores, especialistas en privacidad/accesibilidad y profesionales educativos. Se distribuirían código, pruebas ficticias, migraciones, prompts y documentación. Se excluirán secretos, volcados reales, datos de menores, transcripciones no autorizadas y materiales de terceros sin permiso.

El proyecto está en fase de prototipo: no integra PASEN, no debe procesar relatos reales y la evidencia actual deja HU05 parcialmente fallida. HU06 está implementada en la rama principal y cuenta con pruebas de integración, pero sigue pendiente de demo y aceptación del equipo. Las personas externas encontrarán un stack multicomponente, configuración LLM opcional y falta de configuración de producción. Estado actual: **no publicar una nueva release**.

## Coherencia entre decisiones

- Apache-2.0 es la licencia elegida para código propio y `LICENSE` ya está incorporado; la compatibilidad de las dependencias/materiales queda expresamente **pendiente**, no resuelta.
- Las transcripciones identificables se quitaron del árbol de trabajo. Hay una copia bare saneada en `/tmp/puntoseguro-sanitized.git`; sustituir las ramas remotas por ella requiere coordinación de mantenedores y colaboradores antes de una release.
- El prompt del chatbot se endureció para el caso ambiguo, pero HU05 no se acepta hasta repetir la evaluación con resultado satisfactorio.
- La matriz HU06 documenta el acceso por rol y vínculo; falta demo y aceptación del equipo, por lo que no se declara aceptada.
- La política de colaboración y seguridad está documentada, aunque hace falta designar mantenedores y habilitar el canal privado de vulnerabilidades.

## Roadmap

| Fase | Trabajo | Salida verificable |
|---|---|---|
| Antes de versión candidata | Auditar todas las ramas/etiquetas, secretos y materiales; sustituir historia con transcripciones por la copia saneada con coordinación de mantenedores; completar inventario/licencias/NOTICE; repetir HU05; aceptar HU06; definir configuración de producción | Checklist firmado contra un commit/tag candidato, informes y CI en verde |
| Primera release | Publicar una versión alpha solo si pasan los bloqueos; notas que indiquen prototipo y datos ficticios; activar Issues/PR y reportes privados; ofrecer issues iniciales | Tag, notas, guías, responsable de triage y canal verificado |
| Mantenimiento | Revisar Issues/PR semanalmente, dependencias mensualmente e indicadores trimestralmente; publicar correcciones con changelog | Respuestas registradas, CI y avisos revisados, responsables suplentes |

## Indicadores de salud

| Indicador | Señal | Respuesta |
|---|---|---|
| Tiempo hasta primera respuesta | Más de 5 días laborables | Repartir turnos y reducir backlog sin dueño |
| Concentración de revisiones/contribuciones | Una persona supera 70 % durante un trimestre | Capacitar suplentes y repartir revisión |
| Nuevos colaboradores | Cero colaboradores externos a los 2 meses de la alpha | Mejorar instalación y tareas iniciales |
| Mantenimiento/CI | Más de 30 días sin mantenimiento o checks rojos sin atender | Reducir alcance, nombrar responsable o pausar releases |

## Cierre

No está preparado para una nueva publicación hoy. El riesgo principal es divulgar información identificable del equipo/historial o que se use con relatos reales de menores; la licencia de dependencias también necesita evidencia. La primera tarea es acordar el plan de saneamiento del historial y completar la auditoría de licencias antes de etiquetar una release. El proyecto podría fracasar aunque el código sea visible si no hay mantenedores, soporte ni adopción responsable.
