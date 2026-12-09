# Experimento B — organización de alertas

## Funcionalidad y contexto

Se amplió la bandeja de PuntoSeguro con filtros combinables de estado y urgencia, opciones para ver todos y un mensaje sin coincidencias. La vista por revisar coloca primero el riesgo inminente y ordena por fecha descendente dentro de ese grupo y del resto. Se conserva el acceso a la conversación. Los datos con varios estados empleados en pruebas son ficticios.

El contexto utilizado incluyó el prompt funcional disponible, los modelos Secure Tropos y DSM y el historial de esta conversación. Secure Tropos relaciona actores, acceso, amenazas y privacidad; el DSM enumera controles P1–P7 y pruebas T1–T9. La copia independiente parte de `999801fb6c4744a30b1e1cca5294c24c78fdb260`; el usuario confirmó que las condiciones coincidían con A.

## Metodología e implementación

Se modificó el frontend existente y se conservaron los archivos generados inicialmente antes de ejecutar pruebas. No se agregaron cambios de estado ni backend. Los detalles están en `evidencias/cambios-realizados.md`; el prompt está transcrito en `prompt.md`.

## Pruebas y resultados

Cinco pruebas unitarias verificaron filtros combinados, ausencia de coincidencias, orden de prioridad y fecha, opción de ver todos y conservación de los datos originales: cinco superadas, ninguna fallida u omitida. `npm run build` finalizó correctamente. Vite sirvió la página local, pero no se verificó la interfaz con datos ni se pudo probar la aplicación completa porque Docker, PostgreSQL y el backend no estaban disponibles. Los registros reales se conservan en `evidencias/`.

## Seguridad y limitaciones

Las pruebas no verifican JWT, roles, aislamiento de ámbitos, casos de testigos, manipulación del servidor ni auditoría. P3 y P7 no se implementaron; el filtrado de frontend no constituye un control de acceso. P5 no se aplica a operaciones nuevas porque no se añadieron. La ordenación implementada sigue el prompt, pero difiere del DSM que ordena las tres urgencias estrictamente. El detalle figura en `cobertura-seguridad.md`. No se han hecho pruebas de mutación ni se afirma seguridad integral.

La importación definitiva de los modelos en Visual Paradigm sigue pendiente; la prueba de Marina perdió relaciones y direcciones. La generación de B se realizó independientemente de A. La revisión de ambos resultados figura en el informe comparativo.

## Comparación con el experimento A

La tabla completa, el análisis y las conclusiones están en el [informe comparativo](<../Informe comparativo.md>).
