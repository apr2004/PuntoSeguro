# HU06 — matriz de aceptación por rol y vínculo

La historia de usuario #25 pide gestionar roles de administración, docencia, alumnado y tutor legal, y vincular cada tutor legal con los alumnos que puede consultar. Esta matriz separa el comportamiento esperado de la evidencia que existe hoy.

## Acceso esperado

| Rol | Sin vínculo a un alumno | Con vínculo al alumno | Gestión de vínculos |
|---|---|---|---|
| CENTRO (administración) | Gestiona cuentas, roles y datos del centro | Puede crear y retirar un vínculo de tutor legal | Permitida; cada cambio debe quedar auditado |
| PROFESOR | Puede consultar y gestionar los datos académicos según las reglas vigentes; las Observaciones siguen limitadas al alumnado asignado | La asignación docente no crea un vínculo de tutor | No puede crear ni alterar vínculos de tutores |
| ESTUDIANTE | Accede a su propia cuenta y a sus propios Reportes | No obtiene acceso a otros alumnos | No puede administrar roles ni vínculos |
| TUTOR_LEGAL | No consulta datos de alumnado | Consulta calificaciones y asistencias únicamente de alumnos vinculados; no Reportes ni Observaciones | No puede crear, ampliar ni transferir sus vínculos |

## Escenarios de aceptación

1. CENTRO crea o cambia un rol permitido; el rol aparece en la sesión autenticada y el usuario solo ve las funciones habilitadas para ese rol.
2. Una cuenta pública no puede autoasignarse CENTRO, PROFESOR ni TUTOR_LEGAL.
3. CENTRO vincula un tutor legal con un alumno; ese tutor puede consultar solo los datos que la historia autorice de ese alumno.
4. El mismo tutor no puede consultar a un alumno sin vínculo; la respuesta no revela si existe ni sus datos.
5. Un tutor vinculado a A no puede consultar B; retirar el vínculo revoca el acceso posterior.
6. Un docente asignado a A conserva únicamente el acceso docente previsto y no obtiene por ello acceso como tutor legal.
7. El acceso no autenticado, un token inválido y cualquier intento de gestión por un rol no autorizado son rechazados.

## Resultado de implementación

La implementación ya está en la rama principal: CENTRO asigna roles y vínculos, el acceso a alumnado se limita por rol y vínculo, y un cambio de rol invalida el JWT anterior. Los tutores legales tienen acceso de solo lectura al alumnado vinculado, sin acceso a Reportes u Observaciones. `StudentAccessIntegrationTest` cubre acceso permitido y denegado, revocación del vínculo y gestión reservada al CENTRO; sus 3 pruebas pasaron el 14/12/2026 con PostgreSQL 17/Testcontainers.

**Estado: implementación y cobertura automatizada presentes; aceptación de equipo pendiente.** Falta demostrar el flujo en la demo y que el equipo/Product Owner acepte los criterios; todavía no se marca HU06 como aceptada.
