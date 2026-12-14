# Contribuir a PuntoSeguro

PuntoSeguro es un prototipo académico. Usa solo datos inventados; no envíes relatos, nombres, capturas ni información de alumnos reales.

## Antes de empezar

1. Busca un Issue existente o abre uno con pasos reproducibles, versión, resultado esperado y resultado observado.
2. Para cambios grandes, confirma primero el alcance en el Issue.
3. No publiques detalles de vulnerabilidades en Issues públicos; consulta [SECURITY.md](SECURITY.md).

## Desarrollo local

- Backend: Java 17, PostgreSQL y Spring Boot. Desde `backend/`: `bash ./mvnw test`.
- Frontend: desde `frontend/`: `npm ci` y `npm run build`.
- Arranque integrado: `docker compose up --build` desde la raíz. El perfil local crea cuentas ficticias; no reutilices sus contraseñas.
- No añadas claves a Git. Copia `.env.example` a `.env` y sustituye los secretos de desarrollo.

## Pull Requests

- Crea una rama por cambio y enlaza el Issue relacionado.
- Explica el problema, el cambio y cualquier limitación. Incluye pasos manuales y pruebas con datos sintéticos.
- Mantén el cambio acotado y actualiza la documentación afectada.
- Espera a que CI pase y a que una persona distinta revise el cambio antes de integrar.
- Cambios de autenticación, permisos, datos, privacidad o prompts requieren revisión adicional y escenarios permitidos y denegados.
- No afirmes que una HU está aceptada si una prueba relevante falla, se omitió o no se ejecutó.

Al enviar una contribución, se ofrece bajo Apache License 2.0, salvo acuerdo explícito distinto.
