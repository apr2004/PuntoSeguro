# Comunidad, licencia y colaboración — PuntoSeguro

## Licencia y documentación

Se elige Apache License 2.0 para el código propio: permite uso, modificación y redistribución, incluyendo uso comercial, y concede una licencia expresa de patentes con condiciones. La licencia se ha añadido en `LICENSE`. Esta elección no certifica por sí sola la compatibilidad de dependencias, imágenes, recursos gráficos o documentos de terceros; véase [`technical-readiness.md`](technical-readiness.md). La distribución debe esperar a que esa revisión termine.

El README cubre propósito, arranque local, configuración y límites del prototipo. Antes de una release, mantener claros el uso exclusivo de datos ficticios, el estado experimental y la ausencia de integración institucional validada.

## Reportar y contribuir

- Abrir un Issue para errores o propuestas con pasos reproducibles, versión, resultado esperado/obtenido y datos sintéticos. Nunca adjuntar relatos, capturas ni identificadores reales de alumnos.
- Para vulnerabilidades, seguir `SECURITY.md`; no publicar detalles explotables en un Issue abierto.
- Para un cambio, crear una rama, ejecutar instrucciones de `CONTRIBUTING.md`, explicar el problema y enlazar el Issue. PRs pequeños deben incluir pruebas o justificar por qué no aplican.
- Cambios de permisos, datos, privacidad, seguridad o prompts requieren revisión de una persona mantenedora y evidencia con datos ficticios. La CI debe pasar antes de integrar.
- El equipo debe designar revisores titulares y suplentes antes de anunciar contribuciones externas; no hay una rotación confirmada en este momento.

## Conducta y tareas iniciales

Se propone un espacio respetuoso: comunicación considerada, crítica centrada en el trabajo, tolerancia cero a acoso y discriminación; quienes mantienen pueden moderar, editar o retirar contenido y explicar la decisión. Un canal privado de reporte debe quedar operativo antes de abrir la comunidad.

Tareas apropiadas para `good first issue` una vez que haya mantenedores asignados:

1. Añadir pruebas de interfaz accesibles para filtros de alertas.
2. Mejorar instrucciones de desarrollo para ejecutar backend y frontend sin servicio externo.
3. Documentar ejemplos sintéticos de errores y respuestas de la API.

## Estado

`CONTRIBUTING.md`, `SECURITY.md` y `CODE_OF_CONDUCT.md` están presentes. Faltan activar/verificar los controles de reporte privado, protección de rama, CI de frontend y revisión de derechos/licencias antes de una release.
