# PuntoSeguro

**Detección temprana del acoso escolar y del riesgo de abandono académico**

PuntoSeguro es un prototipo web desarrollado en **Gestión de Proyectos Software**. Permite al alumnado contar lo que le ocurre o lo que ha presenciado y al equipo educativo revisar esas comunicaciones junto con la evolución académica de cada estudiante. El proyecto contempla su integración con PASEN. La versión actual trabaja con datos locales y carece de sincronización externa.

[Prácticas](#prácticas) · [Arranque local](#arranque-local) · [Demostración](#demostración) · [Configuración de IA](#configuración-de-ia) · [Desarrollo y pruebas](#desarrollo-y-pruebas) · [Alertas y seguimiento](#alertas-y-seguimiento) · [Contribuciones y licencia](#contribuciones-y-licencia)

## Cómo funciona

- **Convivencia.** El chat orienta al alumno. Cuando decide enviar el reporte, el sistema guarda la conversación y abre una alerta pendiente de revisión. El centro valora los indicios y decide si confirma un caso y qué medidas tomar.
- **Seguimiento académico.** La aplicación combina ausencias, notas y observaciones docentes mediante reglas configurables. Cada alerta explica qué factores la activaron. El equipo educativo puede solicitar una síntesis con IA para preparar el seguimiento.

El [documento de concepto de operaciones](docs/documento-conops.md) describe los escenarios de uso. El [diagrama](docs/conops-diagrama.jpg) muestra los actores y el [glosario](GLOSSARY.md) define los términos del proyecto.

## Prácticas

| Práctica | Trabajo realizado | Entregas y evidencias |
| --- | --- | --- |
| **P3 · Requisitos y priorización** | Descomposición de historias de usuario en tareas, priorización del backlog y selección del sprint. | [Backlog en ClickUp](https://app.clickup.com/90122154140/v/l/6-901222966787-1) · [HU01 - Integración de calificaciones y asistencia](https://app.clickup.com/90122154140/t/869fc6fee) |
| **P4 · Planificación del sprint** | Estimación del esfuerzo, reparto de carga y análisis de dependencias y riesgos. | [Planificación en ClickUp](https://app.clickup.com/90122154140/v/l/6-901222966787-1) · [Tareas del sprint 1 en GitHub](https://github.com/apr2004/PuntoSeguro/issues?q=is%3Aissue%20label%3Asprint-1) |
| **P5 · Métricas y KPIs** | Definición de indicadores, responsables y decisiones ante desviaciones del plan. | [Control de la planificación](docs/control-planificacion-metricas-kpis.md) · [Validar el informe y comunicar cambios de planificación](https://app.clickup.com/90122154140/t/1amfa064t3u) |
| **P6 · Transformación ágil** | Adaptación de Scrum al equipo, reparto de roles, reuniones y desarrollo guiado por pruebas (TDD). | [Proceso de desarrollo ágil](docs/Práctica%206%20-%20Transformación%20en%20proyecto%20ágil%20.md) |
| **P8 · Cierre del sprint 1** | Reconstrucción del trabajo del sprint, evaluación del chatbot y comprobación de permisos por rol y vínculo. | [Cierre del sprint](docs/sprints/sprint-1-cierre.md) · [HU05 · Chatbot](docs/pruebas/HU05-chatbot-casos-mock.md) · [HU06 · Matriz de aceptación](docs/sprints/hu06-aceptacion.md) |
| **P9 · Preparación para código abierto** | Evaluación de la preparación técnica y comunitaria, la gobernanza y la sostenibilidad. | [Plan de lanzamiento](docs/open-source/open-source-launch-plan.md) · [Documentos de trabajo](docs/open-source/) · [Contribuciones y licencia](#contribuciones-y-licencia) |
| **P10 · Desarrollo asistido por IA** | Comparación de dos implementaciones de la bandeja de alertas, con y sin modelos de seguridad como contexto. | [Informe comparativo](docs/practica%2010/Informe%20comparativo.md) · [Experimento A](docs/practica%2010/Experimento%20A/) · [Experimento B](docs/practica%2010/Experimento%20B/) · [Pruebas](docs/practica%2010/Resultados%20de%20las%20pruebas/) |
| **P11 · Integración de IA** | Generación de una síntesis de notas, asistencia y observaciones desde la ficha del estudiante. | [Memoria de integración](docs/PR_11.md) · [Interfaz de la síntesis](frontend/src/StudentSummary.jsx) |

P3 y P4 comparten la lista de ClickUp. Para consultarla hace falta acceso al espacio del equipo. En [GitHub Issues](https://github.com/apr2004/PuntoSeguro/issues?q=is%3Aissue) se puede seguir la implementación, incluidas las tareas cerradas.

## Arranque local

Con Docker y Docker Compose instalados, ejecuta desde la raíz del repositorio

```sh
docker compose up --build
```

Abre la [aplicación web](http://localhost:3000) o explora la [API en Swagger UI](http://localhost:8080/swagger-ui.html). PostgreSQL escucha en el puerto `5432`. Para detener los servicios y conservar los datos en el volumen `puntoseguro-db`, ejecuta `docker compose down`.

## Demostración

El perfil `dev` crea las cuentas de prueba con la contraseña inicial `puntoseguro` y carga datos ficticios si no hay estudiantes. El registro público solo crea cuentas de estudiante.

| Cuenta | Acceso |
| --- | --- |
| `centro@puntoseguro.local` | Gestiona fichas, catálogos, roles, vínculos, alertas y casos. |
| `profesor@puntoseguro.local` | Registra notas, asistencia y observaciones del alumnado asignado y consulta sus alertas académicas. |
| `estudiante@puntoseguro.local` | Consulta su ficha vinculada y utiliza el chat de apoyo. |
| `tutor_legal@puntoseguro.local` | Solo puede leer las fichas vinculadas a su cuenta. Los reportes y las observaciones quedan excluidos. |

1. Entra como **centro** y abre **Estudiantes**. Elige una ficha ficticia y revisa sus calificaciones y asistencias. Para probar otros perfiles, crea los vínculos o asignaciones correspondientes. Cambiar un rol elimina las asociaciones anteriores y exige iniciar sesión de nuevo.
2. Abre **Alertas** para revisar los factores de riesgo de abandono. Puedes probar este recorrido sin configurar IA.
3. Con la IA configurada, pulsa **Generar síntesis** en una ficha. Para probar el circuito de convivencia, entra como estudiante, cuenta una situación ficticia en el **Chat de apoyo** y envía el reporte. Vuelve como centro y abre la alerta pendiente.

## Configuración de IA

> Utiliza exclusivamente datos ficticios. La configuración predeterminada envía información a Groq. Guarda las claves en `.env` en la raíz y evita compartirlas o incluirlas en Git.

Parte de [.env.example](.env.example). Sin clave, la aplicación arranca y las peticiones de chat y categorización devuelven HTTP 503.

**Groq.** Genera una [clave personal](https://console.groq.com/keys), asigna su valor a `PUNTOSEGURO_LLM_API_KEY` y ejecuta `docker compose up --build -d api`. El modelo predeterminado es `openai/gpt-oss-20b`.

**Ollama local.** Para usar el perfil local, configura juntas estas tres variables en `.env`

```dotenv
PUNTOSEGURO_LLM_URL=http://ollama:11434/v1
PUNTOSEGURO_LLM_MODELO=qwen3:1.7b
PUNTOSEGURO_LLM_API_KEY=ollama
```

Ejecuta `docker compose --profile ollama up --build`. El primer arranque descarga el modelo. Compose expone Ollama en el puerto `11435` del equipo. `PUNTOSEGURO_LLM_TIMEOUT` limita cada llamada a 60 segundos por defecto.

Consulta la [decisión sobre el proveedor](docs/adr/0001-llm-externo-gratuito.md), los [prompts](backend/src/main/resources/prompts/) y la [lista de indicios de riesgo inminente](backend/src/main/resources/categorization/palabras_riesgo.txt).

## Desarrollo y pruebas

El [frontend](frontend/) usa React y Vite. La [API](backend/) usa Spring Boot con Java 17 y persiste en PostgreSQL. [Compose](compose.yml) conecta los servicios.

- **Base de datos.** Flyway aplica las [migraciones](backend/src/main/resources/db/migration/) al arrancar. Añade una nueva para cada cambio. El [esquema original](database/schema.sql) contiene instrucciones `DROP` que pueden borrar datos. El [script de ejemplo](database/datos_prueba.sql) es opcional y no se ejecuta automáticamente. Para cambiar la contraseña local antes del primer arranque, define `POSTGRES_PASSWORD`.
- **Sesión.** La API ofrece `POST /api/auth/register`, `POST /api/auth/login` y `GET /api/auth/me`. El cliente conserva el JWT en `sessionStorage` y lo envía como `Authorization: Bearer <token>`. Fuera de Compose, configura `PUNTOSEGURO_JWT_SECRET` con al menos 32 bytes aleatorios codificados en Base64. Las credenciales y la clave predeterminada de desarrollo son exclusivas del entorno local.
- **Reportes.** `POST /api/reports/chat` genera orientación y `POST /api/reports/categorization` clasifica el relato sin guardarlo. `POST /api/reports` registra el envío y crea la alerta `PENDIENTE_REVISION`. La revisión utiliza `GET /api/alerts` y `GET /api/reports/{id}`.

| Comprobación | Desde | Comando |
| --- | --- | --- |
| Pruebas del backend con JDK 17 | `backend/` | `./mvnw test` o `.\mvnw.cmd test` en PowerShell |
| Compilación web con Node.js y npm | `frontend/` | `npm ci` y después `npm run build` |

### Pruebas con un modelo real

Los [escenarios de prueba](docs/pruebas/) utilizan datos ficticios. Para ejecutarlos con un modelo real, define `PUNTOSEGURO_LLM_API_KEY` en la terminal desde la que lanzas Maven. Sin esa variable se omiten las dos pruebas siguientes. Ejecuta desde `backend/` con Docker activo para que Testcontainers pueda iniciar PostgreSQL para el chatbot.

```sh
./mvnw test -Dtest=FictitiousCasesTest
./mvnw test -Dtest=ChatbotFictitiousCasesTest
```

En PowerShell sustituye `./mvnw` por `.\mvnw.cmd`. Si usas Ollama con Compose y ejecutas Maven desde el equipo anfitrión, configura en esa terminal `PUNTOSEGURO_LLM_URL=http://localhost:11435/v1`, `PUNTOSEGURO_LLM_MODELO=qwen3:1.7b` y `PUNTOSEGURO_LLM_API_KEY=ollama`.

## Alertas y seguimiento

- En **Alertas**, el centro consulta los reportes enviados y el riesgo de abandono del alumnado. El docente ve las alertas de abandono de sus estudiantes asignados. Cada alerta académica enumera los factores que dispararon la revisión.
- Las reglas iniciales de abandono usan 30 días y requieren dos factores. Cuentan tres días distintos con asistencia de tipo «Falta» o «Falta injustificada», una media inferior a 5 con al menos dos calificaciones, y las observaciones que un docente marque expresamente como indicio. Las faltas justificadas y los datos ausentes no suman. Ajusta estas reglas de demostración en `.env` con `PUNTOSEGURO_DROPOUT_WINDOW_DAYS`, `PUNTOSEGURO_DROPOUT_ABSENT_DAYS`, `PUNTOSEGURO_DROPOUT_GRADE_SAMPLE`, `PUNTOSEGURO_DROPOUT_GRADE_THRESHOLD` y `PUNTOSEGURO_DROPOUT_MINIMUM_SIGNALS`.
- En **Estudiantes → Casos confirmados y medidas**, el centro registra los casos que ha validado. El centro y los docentes asignados pueden registrar medidas y consultar su autoría, aplicación e historial.
- Si el centro autoriza reutilizar un caso, la búsqueda compara el tipo de acoso y la reiteración con casos anteriores de otros estudiantes. Muestra categorías de medidas aplicadas en grupos de al menos tres estudiantes y solo muestra resultados que alcancen ese mismo mínimo. Las comparaciones no incluyen expedientes, fechas, identificadores ni texto libre. Si faltan precedentes comparables, se muestran pautas generales.

## Estado del sprint 1

El [registro del sprint](docs/sprints/sprint-1-cierre.md) reconstruye el trabajo a partir de las evidencias disponibles. Estas son las comprobaciones pendientes de HU05 y HU06.

- **[HU05 · Chatbot](docs/pruebas/HU05-chatbot-casos-mock.md).** En una prueba, la respuesta podía sugerir que una discusión aislada era acoso. El equipo ajustó las instrucciones del modelo y la respuesta del chatbot. Falta repetir la evaluación con el modelo tras los cambios.
- **[HU06 · Permisos](docs/sprints/hu06-aceptacion.md).** Pasaron las tres pruebas de integración de acceso por rol y vínculo. Quedan pendientes la demostración y la aceptación del equipo.

## Contribuciones y licencia

El proyecto utiliza la [licencia Apache 2.0](LICENSE). Antes de enviar cambios, consulta la [guía de contribución](CONTRIBUTING.md) y el [código de conducta](CODE_OF_CONDUCT.md). Para comunicar una vulnerabilidad, sigue la [política de seguridad](SECURITY.md) y evita publicar detalles en una incidencia pública.

> **Publicación pendiente.** Antes de distribuir una versión, hay que revisar las licencias de dependencias y materiales de terceros, limpiar el historial de Git y completar la configuración de producción. Los archivos de reuniones y su historial deben quedar fuera de la distribución. El [plan de lanzamiento](docs/open-source/open-source-launch-plan.md) recoge los pasos pendientes.
