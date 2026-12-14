# Incidencias y limitaciones

- Los modelos y el prompt difieren en el orden de las urgencias. Se implementó el orden descrito en el prompt; la regla de P6 que da prioridad estricta a PREOCUPANTE sobre NORMAL no queda satisfecha.
- El control de ámbito por alumno afectado y la auditoría no se han implementado ni verificado. La funcionalidad de filtrado en cliente no proporciona seguridad frente a solicitudes directas.
- En el sandbox, la instalación de dependencias no terminó y el primer intento de compilación falló porque Vite no estaba instalado. La instalación posterior con acceso de red autorizado terminó correctamente y la compilación pasó. No se modificó código para superar las pruebas.
- El servidor Docker no estaba disponible incluso al comprobarlo fuera del sandbox. No se arrancaron PostgreSQL ni backend; no se pudieron comprobar autenticación, datos ni flujos completos. Vite responde en `http://127.0.0.1:5173/`, pero sin backend la aplicación no puede iniciar sesión ni cargar alertas.
- Se crearon cinco pruebas unitarias y se ejecutaron con éxito; no se ejecutaron pruebas automatizadas de seguridad ni de integración. No se han realizado fallos controlados ni comparación con el resultado de A.
- La importación definitiva en Visual Paradigm está pendiente. El informe de Marina identifica pérdidas de relaciones y dirección en exportaciones previas.
- Los modelos se recuperaron desde `P10-modelos-para-Antonio.zip`; se conservan los originales. No se conoce la causa de la desaparición anterior de la carpeta.
- La sesión incluyó el historial de preparación además del prompt y los modelos. Se documenta para reproducibilidad.
