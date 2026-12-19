# Los Precedentes llegan al LLM solo como datos agregados, sin texto libre

Para que las Recomendaciones de actuación (HU12) aprovechen los casos anteriores, el LLM recibe de cada Precedente solo datos estructurados y agregados: tipo de Medida, factores de coincidencia (tipo de acoso y Reiteración) y recuento de resultados. Cada grupo debe reunir al menos tres alumnos distintos. Nunca recibe el fundamento del caso, la descripción de las Medidas, fechas ni identificadores. Así la anonimización queda garantizada por diseño y no depende de un filtro que censure texto libre: ese filtro es difícil de hacer fiable y, según el [ADR-0001](0001-llm-externo-gratuito.md), el texto saldría hacia un proveedor externo.

## Considered Options

- **Pasar el texto libre tras un paso de anonimización** (quitar nombres, cursos, fechas y lugares). Daría recomendaciones más ricas, pero un nombre o un detalle reconocible que se escape del filtro ya no se puede recuperar. Las reglas de anonimización de la HU04 están en el [ADR-0003](0003-anonimizacion-por-disociacion-en-la-reutilizacion.md).

## Consequences

- El sistema mejora con el uso sin reentrenar ningún modelo: cada Caso confirmado reutilizable con Medidas aplicadas y su resultado pasa a contar como Precedente en las recomendaciones posteriores.
- Las recomendaciones son tan finas como las categorías de Medida; los matices del caso los aporta el personal del centro, no los Precedentes.
- Si el LLM no está disponible, se muestran los Precedentes agregados sin redactar, como ya hace la búsqueda actual.
