# La anonimización se aplica al repositorio reutilizable, no al expediente del centro

El ConOps pedía disociar los identificadores «antes de almacenar cualquier expediente». La HU10, en cambio, exige que el Caso confirmado quede asociado al alumno y en su historial, porque es el expediente con el que el centro trabaja. Las dos cosas no pueden cumplirse a la vez. Decidimos distinguir dos almacenes:

- **Expediente del centro** (Caso confirmado, Medidas y sus descripciones): identificado, asociado al alumno y protegido por los permisos por rol y asignación (HU06). Solo lo consultan el centro y los docentes asignados.
- **Repositorio reutilizable** (Precedentes, HU04 y HU12): es lo único que se reutiliza para orientar otros casos y lo único que llega al LLM. Contiene solo categorías agrupadas: tipo de acoso, Reiteración, tipo de Medida y resultado.

## Reglas de anonimización (HU04)

- **Identificadores directos** (nombre, apellidos, identificadores de alumno o de usuario, correo): nunca entran en el repositorio reutilizable.
- **Identificadores indirectos** (texto libre, fechas, curso, grupo, lugar, centro): tampoco entran. El texto libre se descarta entero en lugar de filtrarse, porque un filtro no garantiza que no se escape un detalle reconocible.
- **Solo casos confirmados:** solo se incorporan los Casos confirmados que el centro marca como reutilizables y que tienen Medidas aplicadas. Los Reportes sin confirmar y las Observaciones nunca se incorporan.
- **Umbral mínimo:** un grupo de Precedentes solo se muestra si reúne al menos tres alumnos distintos, y un resultado solo se muestra si también lo alcanza. Si no se llega al mínimo, no se puede asegurar la anonimización y el grupo no se incorpora.
- **Sin el caso propio:** los casos del propio alumno nunca cuentan como Precedentes suyos.

## Considered Options

- **Cifrar o seudonimizar el expediente completo.** Contradice la HU10 y no protege el texto libre, que puede nombrar a otras personas.
- **Anonimizar el texto libre con un filtro y reutilizarlo.** Ver el ADR-0002: el riesgo de que se escape un detalle es irreversible.

## Consequences

- El requisito Must Have «Módulo de anonimización obligatoria» del ConOps (§5.2.1) se precisa en este sentido.
- El repositorio reutilizable no es una tabla aparte, sino una consulta agregada (`CaseMeasureRepository.findPrecedents`). Por eso un cambio en un expediente (por ejemplo, el resultado de una Medida) se refleja en los Precedentes sin copiar datos.
