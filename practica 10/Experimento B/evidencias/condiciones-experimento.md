# Condiciones del experimento B

- Inicio de la copia independiente: commit `999801fb6c4744a30b1e1cca5294c24c78fdb260`, en `experimento-B/PuntoSeguro/`. La copia local original tenía una modificación sin confirmar en un test de backend, que no se incorporó al clon ni se modificó.
- El usuario confirmó que las condiciones coincidían con A. El identificador y configuración concretos del modelo de A no constan en los materiales disponibles; no se ha inventado un nombre.
- Contexto funcional: `PR10/promt.md`, transcrito en `../prompt.md`. El archivo se presenta como versión redactada. Se utilizaron también los dos PlantUML, el historial y las instrucciones de esta conversación.
- Los modelos indican medidas de seguridad y una priorización por tres niveles; el prompt funcional ordena primero riesgo inminente y el resto por fecha. Se siguió este último para la interfaz y se registra la diferencia en cobertura.
- No se ha consultado ni reutilizado código o pruebas generadas en A. El código de B y sus pruebas están en una copia independiente.
- Resultado generado antes de correcciones: `evidencias/generacion-inicial/`. No hubo cambios de código posteriores a esa copia.
- No se inició backend ni PostgreSQL. El servidor de Docker no está disponible. Las verificaciones efectuadas y sus límites se describen en los archivos de resultados.
