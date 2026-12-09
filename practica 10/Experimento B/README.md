# Experimento B · Modelos de contexto

- [Prompt e indicaciones de generación](prompt.md).
- `codigo/`: proyecto PuntoSeguro reconstruido desde el commit `999801fb6c4744a30b1e1cca5294c24c78fdb260`, con el frontend generado y sus cinco pruebas unitarias.
- `documentacion/`: los dos modelos de entrada, su trazabilidad y el informe de importación.
- `evidencias/`: archivos de la generación inicial, registros y cobertura.
- [Informe del experimento](informe-experimento-B.md).

## Ejecutar la prueba original

Desde `Experimento B`, con Node.js:

```sh
cd codigo/frontend
node --test test/alertFilters.test.js
npm ci
npm run build
```

La prueba unitaria usa el módulo de pruebas de Node.js y se puede ejecutar antes de instalar las dependencias. Para abrir la aplicación completa, ejecuta `docker compose -p pr10-b up --build` desde `codigo/`. La web queda en `http://127.0.0.1:3000`. Detén A antes de arrancar B, ya que las dos copias usan los mismos puertos. Los proyectos de Compose usan volúmenes separados. Las cuentas ficticias se describen en `codigo/README.md`.

La [cobertura original](evidencias/cobertura-seguridad.md) indica qué propiedades del DSM quedaron sin implementar o verificar. La comprobación de la importación en Visual Paradigm se recoge en el [informe de importación](documentacion/informe-importacion-marina.md).
