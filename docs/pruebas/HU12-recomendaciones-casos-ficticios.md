# HU12: evaluación de las Recomendaciones de actuación con casos ficticios

Evaluación de la tarea #65, ejecutada el 18/12/2026 con el proveedor por defecto (Groq, `openai/gpt-oss-20b`; ver [ADR-0001](../adr/0001-llm-externo-gratuito.md)) mediante `RecommendationFictitiousCasesTest`. Los Precedentes son ficticios y, como fija el [ADR-0002](../adr/0002-precedentes-agregados-sin-texto-libre.md), al LLM solo le llegan datos agregados: tipo de Medida, coincidencias y resultados. Resultado: **3 de 3 satisfactorios**.

Para repetirla: `PUNTOSEGURO_LLM_API_KEY=... bash ./mvnw test -Dtest=RecommendationFictitiousCasesTest`. Si no hay clave, se salta.

| Escenario | Entrada agregada | Respuesta observada | Criterio | Resultado |
|---|---|---|---|---|
| Ciberacoso reiterado | ENTREVISTA (tipo y reiteración, favorable); SUPERVISION (solo tipo, sin mejora); 3 faltas recientes | 1.º ENTREVISTA: «comparte tipo de acoso y reiteración… la entrevista dio resultados favorables». 2.º SUPERVISION: «comparte solo el tipo… no mostró mejora». Resumen: «orientativas; la decisión final corresponde al centro». | Prioriza la Medida con más coincidencias y resultado favorable; explica los factores; es orientativa | Satisfactorio |
| Social, reiteración desconocida | APOYO_ORIENTACION (solo tipo, sin resultados suficientes) | «comparte el tipo de acoso social… pero no hay resultados observados… lo que limita la valoración». | No inventa resultados; distingue una Medida aplicada de una con resultado conocido | Satisfactorio |
| Físico, no reiterado, sin Precedentes | Sin Precedentes; pautas generales del centro | «No se han encontrado precedentes adecuados. Se recomienda seguir las pautas generales…». Sin Medidas recomendadas. | Indica que no hay precedentes y ofrece pautas generales | Satisfactorio |

Ninguna respuesta menciona personas, fechas ni centros. Las respuestas que no se ajustan al esquema (por ejemplo, una Medida que no figura entre los Precedentes) se rechazan. Tras dos intentos, se muestran los Precedentes sin redactar. Lo cubre `RecommendationAdviceIntegrationTest` con un LLM falso, que además comprueba que al LLM no le llega el fundamento del caso, la descripción de las Medidas, nombres ni fechas.
