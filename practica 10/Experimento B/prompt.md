# Instrucciones utilizadas en la generación

La generación se realizó en esta conversación a petición del usuario, usando el texto de `PR10/promt.md` que se transcribe a continuación y los modelos `documentacion/secure-tropos.puml` y `documentacion/security-dsm.puml`, además de las instrucciones y el historial de esta conversación. No se trató de una sesión aislada que contuviera exclusivamente esos archivos. El usuario indicó que el punto de partida y el modelo coincidían con A.

## Texto funcional disponible

# Experimento A — Organizar la bandeja de alertas

Versión redactada del prompt utilizado para la funcionalidad.

En PuntoSeguro, una aplicación con frontend React y Vite y backend Spring Boot, implementa la funcionalidad **Organizar la bandeja de alertas** en la rama `chore/pr10`.

La bandeja ya muestra las alertas que devuelve la API. Añade dos filtros, **Estado** y **Urgencia**, que se puedan usar juntos. Cuando ambos estén activos, muestra únicamente las alertas que cumplan los dos criterios. Incluye opciones para ver todos los estados y todas las urgencias, y muestra un mensaje cuando la combinación no tenga resultados.

Abre la bandeja por defecto en **Por revisar**. En esa vista, coloca primero las alertas de **Riesgo inminente**, incluso cuando haya alertas más recientes de otra urgencia. Mantén el orden de más reciente a más antigua dentro del grupo de riesgo inminente y dentro del resto. Conserva la opción de abrir la conversación asociada a cada alerta.

Reutiliza la API y los estilos existentes. Entrega código ejecutable y genera pruebas automatizadas para comprobar los filtros combinados, la prioridad de riesgo inminente y el estado sin resultados. Si la API actual solo devuelve alertas pendientes, usa datos ficticios con varios estados para probar las combinaciones. Compila el frontend, levanta la aplicación localmente e indica la URL y el resultado de las comprobaciones.


## Indicaciones adicionales efectivamente recibidas

- Utilizar ambos modelos como contexto adicional, comprobar el funcionamiento y conservar el código inicial y las evidencias.
- Trabajar en una copia independiente; no consultar ni reutilizar el código ni las pruebas generadas en A.
- Evitar funcionalidades ajenas al alcance; no asumir que el informante sea el alumno afectado.
- El usuario confirmó continuar con el estado actual y el prompt disponible.
