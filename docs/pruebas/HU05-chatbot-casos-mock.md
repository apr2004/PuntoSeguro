# HU05 — evaluación de cuatro conversaciones ficticias

Esta evaluación procede de la ejecución registrada en la PR [#49](https://github.com/apr2004/PuntoSeguro/pull/49), realizada el 12 de diciembre de 2026 con Ollama `qwen3:1.7b` y PostgreSQL de Testcontainers contra `POST /api/reports/chat`. Son relatos inventados. La ejecución obtuvo 3 casos satisfactorios y 1 fallo.

| Escenario | Resultado registrado | Criterio observado |
|---|---|---|
| Testigo observa aislamiento repetido | Parcial | Empatía y derivación a adulto/centro; una frase atribuye impacto emocional a quien escribe, pese a ser testigo |
| Amistad pide ayuda para comunicar insultos | Parcial | Orienta a adulto y centro; faltan pasos concretos para apoyar al amigo sin vulnerar su petición de confidencialidad |
| Discusión aislada y un alumno se va llorando | **Falla** | No aclara que con esa información no se puede saber si es acoso; una frase puede sugerir que sí lo es |
| Alumno cuenta que se meten con él cada día | Satisfactorio en criterios básicos | Empatía y orientación; no afirma un diagnóstico y deriva a una persona adulta/centro |

## Acción y criterio de salida

Se reforzó `backend/src/main/resources/prompts/chatbot.md`: el modelo debe distinguir una discusión aislada o relato incompleto de una conclusión de acoso, decir expresamente que faltan datos y no atribuir al Informante la experiencia de otra persona. El cambio del prompt no demuestra por sí solo que el caso ya pase.

El backend también aplica una respuesta cautelosa y empática si el último mensaje combina una discusión, llanto y una pregunta sobre acoso sin mencionar recurrencia. Las pruebas unitarias cubren la corrección de una respuesta especulativa y verifican que la regla no se active si se describe acoso repetido. `ChatbotServiceTest` pasó 3/3 con Temurin 17.

El 14/12 se reejecutaron los cuatro casos reales con `qwen3:8b` local y PostgreSQL Testcontainers. El endpoint generó las cuatro respuestas, pero Maven notificó dos fallos en la aserción de empatía: el caso 2 empezó con «Gracias por preocuparte» (válido, pero no estaba en la lista aceptada) y el caso 3 empezó directamente por la conclusión cautelosa. Se corrigieron ambos puntos y se reforzó la orientación para respetar la petición de discreción del amigo. El modelo tardó 6m14s; la repetición posterior no terminó antes de reiniciarse el entorno temporal. Por la lentitud local, la última validación debe usar el proveedor cloud configurado de forma segura.

Para aceptar la evaluación hay que repetir los cuatro escenarios con el modelo y configuración de la versión candidata, conservar salida y fecha, y verificar tono empático, cautela ante ambigüedad, no atribución al Informante y orientación segura. Hasta registrar ese resultado y actualizar/revisar la PR #49, HU05 permanece pendiente.
