# Práctica 10 · Organización de la bandeja de alertas

PuntoSeguro permite combinar filtros de estado y urgencia, ver todas las alertas y abrir la conversación asociada. En «Por revisar» aparece primero el riesgo inminente y se ordena por fecha dentro de cada grupo. A partió de instrucciones textuales. B incorporó los modelos y el historial de la sesión.

[Secure Tropos](<Modelos PlantUML/secure-tropos.svg>) ([PlantUML](<Modelos PlantUML/secure-tropos.puml>)) · [DSM](<Modelos PlantUML/security-dsm.svg>) ([PlantUML](<Modelos PlantUML/security-dsm.puml>)) · [Matriz de trazabilidad](<Experimento B/documentacion/matriz-trazabilidad.md>)

## Tabla comparativa

| Aspecto | Experimento A | Experimento B |
| --- | --- | --- |
| Funcionalidad | Filtros, prioridad, aviso sin resultados y conversación. | Mismo alcance. Filtrado y orden en una función independiente. |
| Código y ejecución | Frontend compilado y probado con API y PostgreSQL locales. | Frontend compilado. La verificación posterior de interfaz pasó con API y PostgreSQL locales. |
| Pruebas generadas | Un script Playwright superado en Chrome. | Cinco pruebas unitarias superadas. |
| Cobertura funcional | Filtros, orden, aviso, conversación, actualización y vista móvil. | Filtros, orden, resultado vacío y conservación de los datos. |
| Cobertura de seguridad | Inicio de sesión y consulta de alertas con sesión válida. | Filtrado local y prioridad. Autenticación y autorización sin verificar. |
| Casos negativos y ataques | Combinación sin resultados. | Combinación sin resultados y exclusión de otros estados. |
| Cumplimiento del DSM | Cumplimiento sin verificar. | Ámbito y auditoría sin implementar. Prioridad cubierta parcialmente. |
| Correcciones manuales | Sin registro. | Cero posteriores a la generación inicial. |
| Problemas detectados | La base local estaba vacía. Se usaron alertas ficticias en la interfaz. | El backend no arrancó en la ejecución original. La importación de modelos perdió relaciones. |

[Ejecución de A](<Resultados de las pruebas/Experimento A/evidencia-pr10.txt>) · [Ejecución de B](<Resultados de las pruebas/Experimento B/resultados-tests.txt>) · [Reejecución de B](<Resultados de las pruebas/Experimento B/reejecucion-tests.txt>) · [Compilación de B](<Resultados de las pruebas/Experimento B/resultado-compilacion.txt>)

En la verificación posterior de la entrega también pasaron la prueba de interfaz de B y la comprobación de permisos de lectura de la API. [Registro de integración y roles](<Resultados de las pruebas/verificacion-de-integracion.txt>).

## Análisis y conclusiones

1. **Contexto.** El alcance funcional fue el mismo. B aisló las reglas de filtrado.
2. **Seguridad.** El DSM hizo visibles las carencias de ámbito y auditoría. También especificaba un orden de urgencias distinto al del prompt.
3. **Pruebas.** A cubrió más pasos de usuario. B comprobó la lógica con más detalle. En ambos quedaron pendientes las pruebas de ataques.
4. **Secure Tropos.** Ayudó a distinguir al informante del alumno afectado y a precisar quién debería acceder a cada alerta.
5. **Calidad.** A aporta más evidencia del flujo de usuario. B facilita probar la lógica por separado.
6. **Limitaciones.** Los registros no permiten confirmar la misma línea base ni el modelo exacto. Visual Paradigm perdió parte de las relaciones.
7. **Valoración.** Los modelos ayudan a concretar requisitos y pruebas pendientes. La evidencia disponible no demuestra una mejora de seguridad.
