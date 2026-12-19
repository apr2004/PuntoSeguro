# Estrategia Open Source — PuntoSeguro

## Objetivo y alcance

Abrir el código para que estudiantes, desarrolladores y profesionales de orientación puedan estudiar, auditar y mejorar un prototipo educativo. La apertura permite revisar los permisos y las respuestas del chatbot; no convierte el sistema en una herramienta validada para centros ni habilita datos reales de menores.

| Publicar en una distribución limpia | Excluir hasta autorización o saneamiento |
|---|---|
| Código fuente, migraciones, pruebas con relatos inventados, prompts, documentación técnica y ejemplos de configuración sin secretos | Archivos `.env`, claves y volcados reales, datos/conversaciones de menores, audio/transcripciones de reuniones y material de terceros sin permiso comprobado |
| Datos de prueba solo si son claramente sintéticos y usan credenciales locales no reutilizables | Historial de Git hasta completar auditoría y decidir si requiere saneamiento |

Colaboradores esperados: desarrolladores Java/Spring y React; revisores de seguridad, accesibilidad y privacidad; personal educativo que aporte criterios sin enviar datos de alumnos. La contribución se hará mediante Issues y Pull Requests.

## Madurez y prioridades

PuntoSeguro es un prototipo académico funcional, no un producto apto para producción: no integra PASEN y usa servicios LLM configurables. La rama principal implementa el rol de tutor legal y sus vínculos; HU05 y HU06 están aceptadas por el Product Owner desde el 18/12/2026 ([registro de aceptación](../sprints/aceptacion-po-2026-12-18.md)). La primera evaluación real de HU05 registró un caso ambiguo fallido; se añadió una regla de cautela determinista y la reevaluación del 18/12/2026 con Groq cumplió los criterios de contenido.

1. Bloquear la publicación hasta concluir la revisión de datos, secretos e historial.
2. Confirmar la licencia de terceros y los derechos sobre todos los materiales antes de distribuir.
3. Completar la seguridad de producción y las advertencias de uso.

## Riesgos

| Riesgo | Acción |
|---|---|
| Se filtran nombres, secretos o datos personales por archivos o historia Git | Excluir transcripciones, escanear todas las referencias y sanear la historia con las personas mantenedoras antes de una release |
| Un usuario interpreta las orientaciones del prototipo como diagnóstico | Mantener el aviso de prototipo y el lenguaje de Categorización orientativa; no usar con relatos reales |
| Dependencias o materiales de terceros no permiten la distribución prevista | Mantener abierto el gate de licencia hasta completar el inventario y los avisos requeridos |
| No hay mantenimiento después de la asignatura | Asignar titulares y suplentes, triage rotatorio y revisión periódica de actividad |

## Estado actual

El repositorio ya está accesible en GitHub. Este plan no recomienda publicar una nueva versión todavía: la revisión encontró transcripciones identificables en archivos/historial, la cobertura de escaneo histórico necesita confirmación y la compatibilidad completa de licencias sigue pendiente. Ver [`technical-readiness.md`](technical-readiness.md) y [`open-source-launch-plan.md`](open-source-launch-plan.md).
