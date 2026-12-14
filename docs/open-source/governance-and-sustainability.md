# Gobernanza y sostenibilidad — PuntoSeguro

## Gobernanza propuesta

Para el prototipo se propone un modelo colegiado ligero: el equipo mantenedor revisa y acepta cambios por mayoría simple; una persona responsable de producto prioriza el backlog; cambios de autenticación, permisos, datos o prompts necesitan una revisión adicional de otra persona. Las decisiones que afecten a privacidad o seguridad se documentan en un ADR. El desacuerdo se resuelve primero con una propuesta escrita y evidencia; si persiste, vota el equipo mantenedor y registra el motivo.

La gobernanza aún no está adoptada formalmente: no hay consejo ni titulares/suplentes designados en este repositorio. Antes de recibir contribuciones externas, publicar nombres/roles de mantenimiento y proteger `main` con revisión y CI obligatorias.

## Continuidad

| Riesgo | Mitigación propuesta |
|---|---|
| Una sola persona concentra permisos del repositorio | Acordar al menos dos mantenedores con permisos y recuperación de acceso |
| Conocimiento de privacidad o prompts concentrado | Doble revisión, documentación de decisiones y pruebas sintéticas compartidas |
| Equipo académico deja de mantenerlo | Definir un proceso de sucesión, archivar si no hay responsable y no aceptar despliegues reales sin soporte |
| Dependencia de una integración o financiador | Mantener interfaces sustituibles y no prometer integración PASEN hasta contar con autorización |

## Sostenibilidad

Si una entidad adopta el proyecto, priorizar subvención o convenio institucional transparente y servicios opcionales de instalación/formación. No vender funciones de seguridad infantil ni convertir datos sensibles en un modelo SaaS centralizado. Las donaciones pueden cubrir gastos menores, pero no se consideran financiación estable.

## Acciones pendientes

Antes de una release: nombrar mantenedores, aprobar este modelo, publicar proceso de desacuerdo, habilitar CI/protección de rama y acordar quién atenderá reportes de seguridad. Tras publicar: revisar trimestralmente respuesta a Issues, distribución de contribuciones y carga de mantenimiento.
