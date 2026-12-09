# Propuesta de alcance común y seguridad para el experimento B

**Estado: propuesta para aprobación del grupo. No autoriza por sí sola el inicio de B ni modifica el prompt de A.** Elaborada a partir de `PR10/promt.md`, que se presenta como una versión redactada del prompt de A, no necesariamente el texto exacto enviado. El commit inicial y el modelo de IA siguen sin confirmarse.

## Decisión propuesta

Mantener en B exactamente la funcionalidad y las restricciones del prompt original de A, usando Secure Tropos y DSM como contexto adicional. No agregar funciones de gestión de alertas solo porque aparezcan en los modelos. Resolver cualquier incompatibilidad antes de ejecutar B y registrar las diferencias que el grupo acepte como parte del diseño experimental.

La comparación estudia la influencia del contexto de seguridad, pero para interpretarla deben mantenerse constantes la línea base, el modelo, la tarea funcional y las restricciones técnicas. Si el grupo autoriza cambios de backend, una API ampliada u obligaciones adicionales solo para B, hay que documentarlos como una diferencia de condiciones que puede afectar a la comparación; no presentarlos como si los experimentos difiriesen únicamente en el contexto.

## Funcionalidad común provisional

Sujeta a cotejo con el prompt exacto:

1. Bandeja que utiliza las alertas de la API existente y reutiliza los estilos existentes.
2. Filtros de **Estado** y **Urgencia** combinables por intersección, cada uno con opción de ver todos; mostrar un mensaje si no hay resultados.
3. Abrir por defecto la vista **Por revisar**. En esa vista, mostrar primero RIESGO_INMINENTE; ordenar de más reciente a más antigua tanto dentro de ese grupo como dentro del conjunto restante. PREOCUPANTE y NORMAL se mezclan por fecha en ese segundo grupo: no se impone prioridad entre ambos.
4. Mantener la apertura de la conversación asociada a cada alerta.
5. Entregar código ejecutable y pruebas automatizadas de filtros combinados, prioridad y ausencia de resultados. Si la API solo devuelve alertas pendientes, usar datos ficticios con varios estados para probar las combinaciones, sin asumir que existan nuevos estados en producción.
6. Compilar el frontend, iniciar la aplicación localmente y registrar URL y resultados reales de comprobación, sin datos reales de menores.

No se incluyen como nuevas funciones comunes los cambios de estado, resolución, descarte, paginación, nuevos estados persistidos ni una bandeja distinta. La referencia de rama `chore/pr10` del texto de A debe aclararse: B necesita una copia independiente y no debe sobrescribir el trabajo de A. Acordar un nombre independiente para B y conservar la misma línea base; documentar esta diferencia operativa.

## Compatibilidad con los modelos de seguridad

| Tema | Decisión propuesta para B | Estado y efecto sobre la comparación |
|---|---|---|
| P6 y T7, prioridad | Adoptar la regla funcional común: RIESGO_INMINENTE primero y, en el resto, fecha descendente sin distinguir PREOCUPANTE de NORMAL. Probar también el caso en que NORMAL sea más reciente que PREOCUPANTE. | El DSM actual exige los tres niveles en orden: contradicción real. Si el grupo acepta esta propuesta, actualizar P6 y T7 antes de lanzar B, conservando el modelo anterior. |
| P5 y T5, cambios de estado | No añadir resolución ni descarte para poder probarlos. Si no existen operaciones de ese tipo en el commit común, marcar P5 y T5 como **no aplicables al alcance implementado**, no como aprobadas. | Si sí existen operaciones, evaluar su alcance y permiso sin ampliar funcionalidad; acordar cómo tratarlas. |
| P1 y T8, autenticación | Comprobar la protección ya existente de los puntos utilizados, incluidos JWT ausente, manipulado, caducado o invalidado. | La forma de revocación y cualquier cambio en backend dependen del commit y de las restricciones acordadas. No afirmar que funciona sin ejecutarlo. |
| P2–P3 y T1–T3, roles y ámbito | Mantener como propuesta: CENTRO consulta su ámbito autorizado; PROFESOR solo alertas vinculadas de forma fiable a alumnos afectados asignados; sin vínculo fiable, solo CENTRO autorizado. El informante no se presume afectado; ESTUDIANTE y TUTOR_LEGAL no acceden a bandeja. | Política aún pendiente de validación. La copia examinada no la garantiza en la bandeja y no tiene vínculo directo con alumno afectado. Imponerla podría requerir backend o cambios de datos, con efecto observable para profesores. Confirmar expresamente si esos cambios están permitidos y si son compatibles con el prompt común. |
| P4 y T4, filtros | Comprobar los valores aceptados por los filtros disponibles. Si el contrato acordado acepta parámetros en servidor, definir y probar validación y errores. | El prompt redactado no exige filtros de servidor ni un error HTTP 400. No inventar endpoints ni exigir 400 para filtros que solo existen en el frontend. Si no existe esa superficie, indicarlo como no aplicable o no verificado, según corresponda. |
| P7 y T6/T9, auditoría | No suponer que la auditoría existe ni presentar como verificada la inmutabilidad. Acordar si se permite y exige implementarla como medida de seguridad para B y su alcance concreto. | La auditoría no está expresamente solicitada en el prompt A y podría exigir backend y persistencia. Sin autorización compatible con las restricciones, registrar P7/T6/T9 como no implementadas o no verificadas, según corresponda. Una prueba limitada no demuestra inmutabilidad absoluta. |
| Tropos y exportación | Usar los PlantUML de `documentacion/` y la matriz como referencia semántica. | En la importación de Marina se perdieron las relaciones del DSM y la dirección de las de Tropos. Los PNG y exportaciones no son equivalentes definitivas; corregir o documentar esta limitación antes de dar los diagramas por definitivos. |

## Acuerdos que Paula y Javi deben confirmar

- Prompt exacto de A, incluyendo instrucciones posteriores, commit común completo y modelo de IA con versión; acordar qué hacer si el mismo modelo no está disponible. Si cambia un elemento, registrar la diferencia y sus consecuencias.
- Si B debe respetar literalmente la reutilización de la API existente sin modificar el backend o si se autorizan medidas de seguridad de backend; aclarar si esta autorización cambia alguna restricción compartida con A.
- La adaptación de P6/T7 propuesta arriba y el tratamiento de P5/T5 cuando no existe cambio de estado.
- La política de ámbito y, si se autoriza implementarla, el modo fiable de asociar el afectado, el tratamiento de datos incompletos y el alcance de CENTRO.
- La necesidad y alcance de auditoría, validación de filtros y revocación, así como qué se registra como no aplicable o no verificado si se mantienen las restricciones actuales.
- Cómo preservar y registrar el resultado inicial de B antes de correcciones, así como cualquier petición adicional o intervención manual.

## Después del acuerdo

1. Actualizar los modelos y la matriz solo conforme a las decisiones aceptadas; conservar las versiones previas y anotar qué cambió y por qué.
2. Preparar el prompt efectivo de B con el texto original de A y los modelos o indicaciones adicionales acordadas. Conservar su contenido exacto y registrar las condiciones iniciales; no aportar código ni pruebas generados por A al contexto de B.
3. Crear una copia independiente desde el commit común e implementar solo cuando estén confirmados prompt, commit, modelo y restricciones. No modificar ni publicar el repositorio original.
4. Ejecutar las comprobaciones acordadas con datos ficticios. Guardar resultados reales y distinguir propiedades implementadas, verificadas, no verificadas y no aplicables. No interpretar pruebas superadas como demostración de seguridad completa.
5. Entregar evidencias y borrador de informe; la comparación con A se hace después de disponer de sus resultados.
