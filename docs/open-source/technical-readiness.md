# Preparación técnica y seguridad — PuntoSeguro

**Revisión de trabajo:** 14 de diciembre de 2026. **Resultado:** no listo para una release externa.

## Repositorio y datos

- Backend Java/Spring, frontend React/Vite, PostgreSQL, migraciones Flyway y CI de backend. El frontend no declara suite de pruebas automatizadas propia.
- `.env.example` contiene una clave JWT fija de desarrollo y la configuración Compose crea cuentas de prueba con contraseña conocida. No se encontró una clave personal de proveedor LLM en el ejemplo inspeccionado. Estos valores son únicamente locales y deben cambiarse antes de cualquier entorno no desechable.
- Las transcripciones del 10/11 y 22/11 contienen nombres de integrantes y conversación interna identificable. La del 10/11 se retiró del árbol de trabajo y se conserva en `.local/private-review/` (ignorado por Git). Se preparó `/tmp/puntoseguro-sanitized.git`, una copia bare con las 25 referencias locales reescritas; se verificó que ambas rutas no aparecen en objetos alcanzables. Las ramas originales y GitHub no se han reescrito. Para una publicación, acordar con las personas mantenedoras el cambio coordinado a esta historia saneada y avisar a quienes tengan clones.
- Se recorrieron los 80 commits alcanzables en la inspección local con búsquedas de patrones comunes de credenciales. Las coincidencias observadas eran campos de formulario, usuarios/contraseñas ficticios y la clave JWT de ejemplo; esto no acredita una auditoría exhaustiva de todos los formatos de secreto ni de cada objeto remoto. No se detectó una credencial personal confirmada. Repetir con un escáner de secretos sobre todas las ramas y etiquetas de la release candidata.

## Licencias y dependencias

Se incorpora Apache License 2.0 para el código del proyecto, en línea con la decisión de P9. El `frontend/package-lock.json` actual declara licencias para sus 115 paquetes: MIT (107), ISC (5), Apache-2.0 (1), CC-BY-4.0 (1) y BSD-3-Clause (1). Debe conservarse la atribución exigida por CC-BY-4.0 y revisar cómo se presenta en distribuciones del frontend.

El classpath archivado por Surefire para el último build backend disponible contiene 147 artefactos Maven, y el `pom.xml` no ha cambiado sus dependencias desde ese build. Se revisó cada POM y su cadena de POM padre: todos declaran metadatos de licencia. La mayoría usa Apache-2.0; también aparecen MIT, BSD y EPL. Se identificaron tres artefactos con alternativas EPL/GPL con excepción de classpath o LGPL/Apache: `jakarta.annotation-api`, `jakarta.transaction-api` y `jna`. JNA declara opción Apache-2.0; las dos API Jakarta declaran EPL-2.0 o GPL-2.0 con Classpath Exception. Registrar la opción distribuida, conservar sus textos y verificar obligaciones de atribución/NOTICE en el paquete.

**La compatibilidad total aún requiere el inventario de entrega.** El classpath se toma del último reporte backend existente, no de una nueva auditoría de licencias de artefacto. También deben inventariarse imágenes Docker y las fuentes DM Sans/DM Serif importadas desde Google Fonts. Los metadatos encontrados permiten enfocar la revisión, pero no acreditan todavía que todos los textos y avisos necesarios estén incluidos en un artefacto de release.

## Configuración, seguridad y comprobaciones

Compose es de desarrollo, activa `dev`, expone PostgreSQL y contiene valores de ejemplo. No existe configuración de producción validada. Mantener el uso de datos ficticios; no enviar historias reales a un proveedor externo. Antes de publicar una versión candidata:

- completar auditoría de secretos y acordar la sustitución coordinada de ramas remotas por la historia saneada;
- retirar transcripciones y datos identificables del paquete distribuible;
- revisar vulnerabilidades y licencias actuales del backend, frontend e imágenes;
- exigir secrets únicos fuera del repositorio y una configuración segura de producción;
- ejecutar CI completa, build del frontend, pruebas de permisos y los cuatro escenarios HU05 con modelo identificado;
- registrar resultados, versión exacta y limitaciones en la release.

CI existente ejecuta Maven en GitHub Actions. No se ha verificado un escaneo automático de secretos, licencias ni imágenes, ni una política completa de soporte de seguridad. El 14/12/2026 la suite backend pasó con PostgreSQL 17/Testcontainers: 59 pruebas, 0 fallos y 10 omitidas. Las pruebas de HU06 (`StudentAccessIntegrationTest`) pasaron; las omitidas fueron las evaluaciones de LLM real, que requieren configuración explícita. No se ejecutó Ollama ni se validó la respuesta final del chatbot tras los últimos cambios. La anterior evaluación HU05 con `qwen3:8b` tardó 6m14s y tuvo dos fallos de tono; usar un proveedor cloud con clave protegida para repetir los cuatro casos ficticios y registrar la salida antes de publicar.

## Bloqueos de publicación

1. Las ramas remotas todavía conservan la historia antigua; sustituirlas por la copia saneada requiere coordinación con mantenedores y colaboradores.
2. Licencias de los artefactos Maven tienen metadatos inventariados; falta verificar textos, avisos y recursos de terceros en el paquete candidato.
3. La corrección de HU05 pasó sus pruebas unitarias, pero la reevaluación posterior del modelo quedó incompleta; repetir los cuatro casos en un modelo cloud con clave segura.
4. HU06 pasó la prueba de integración; falta demo y aceptación del equipo para cerrarla.
5. Hace falta definir configuración y operación seguras para una distribución de producción.
