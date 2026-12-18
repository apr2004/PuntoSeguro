# PuntoSeguro

Módulo de asistencia integrado en PASEN para la prevención, detección y orientación ante situaciones de acoso escolar y abandono académico.

## Reportes del alumnado

**Reporte**:
Conversación completa en la que un alumno comunica una situación de posible acoso, que le afecte a él o que haya observado. No es un Caso confirmado hasta que el centro lo valida.
_Avoid_: Denuncia, incidencia, consulta (cuando se habla de lo que comunica el alumnado)

**Informante**:
Persona que realiza el Reporte. Nunca se asume que sea la víctima.
_Avoid_: Víctima, denunciante, usuario (cuando se refiere a quien reporta)

**Relación del informante**:
Vínculo del Informante con la situación reportada: afectado directo, testigo o no especificado. Solo se registra cuando el Informante lo expresa; por defecto es "no especificado".
_Avoid_: Rol de víctima

**Testigo**:
Informante que ha observado una situación de posible acoso que afecta a otra persona.
_Avoid_: Observador, espectador

**Tipo de acoso**:
Forma en que se manifiesta la situación reportada: físico, verbal, social/exclusión, ciberacoso u otro/no está claro.

**Reiteración**:
Si la conducta reportada se repite en el tiempo. Es parte de la definición de acoso escolar; puede ser desconocida.

**Nivel de urgencia**:
Gravedad estimada de un Reporte: normal, preocupante o riesgo inminente.

**Riesgo inminente**:
Nivel de urgencia de un Reporte que indica peligro inmediato para la integridad de un alumno y exige avisar de inmediato al centro.
_Avoid_: Emergencia (como término técnico)

**Categorización**:
Resultado de interpretar un Reporte: si trata de acoso, Tipo de acoso, Relación del informante, Reiteración y Nivel de urgencia. Es orientativa y nunca constituye un diagnóstico.
_Avoid_: Diagnóstico, clasificación del alumno

## Seguimiento del alumnado

**Docente asignado**:
Docente al que el centro ha asignado expresamente el seguimiento de un alumno. La asignación la decide el centro; no se deduce de la tutoría del grupo ni de las asignaturas que imparte.
_Avoid_: Tutor (se confunde con el tutor de grupo y con el tutor legal), profesor del alumno

**Observación**:
Anotación que un docente registra sobre la evolución de un alumno, con su autor y la fecha en que se registra. Es información de seguimiento: nunca constituye por sí misma un Caso confirmado.
_Avoid_: Incidencia, parte, denuncia; también "observaciones" para referirse a los comentarios de un registro de asistencia o calificación (eso es un comentario)

## Centro

**Caso confirmado**:
Registro formal validado por el equipo directivo y el departamento de orientación que acredita, tras aplicar el protocolo oficial, una situación de conflicto grave o acoso.
_Avoid_: Caso (a secas, cuando aún no está confirmado)

**Medida**:
Actuación que el centro adopta en un Caso confirmado (entrevista, seguimiento, supervisión, apoyo de orientación, contacto con la familia u otra), con su estado y, una vez aplicada, su resultado: favorable, sin mejora o desconocido.
_Avoid_: Sanción, acción

**Precedente**:
Caso confirmado que el centro ha autorizado reutilizar y cuyas Medidas aplicadas, con sus resultados, sirven para orientar casos posteriores de otros alumnos. Solo se consulta de forma agregada y sin nada que permita reconocer a las personas. Un Reporte sin confirmar o una Observación nunca es un Precedente.
_Avoid_: Caso antiguo, caso similar, antecedente

**Recomendación de actuación**:
Propuesta orientativa de Medidas que recibe el personal autorizado del centro para un Caso confirmado, basada en el contexto del alumno y en los Precedentes comparables. Sin Precedentes comparables, se limita a pautas generales. Nunca aplica una Medida ni sustituye la decisión del centro.
_Avoid_: Pauta de actuación (es la orientación que reciben alumnado y docentes ante una situación), diagnóstico

**Repositorio reutilizable**:
Conjunto de Precedentes, siempre agregados y sin nada que permita reconocer a las personas, que el sistema usa para orientar casos posteriores. Es distinto del expediente del centro, que sí identifica al alumno.
_Avoid_: Base de casos, historial (cuando se habla de lo que se reutiliza)
