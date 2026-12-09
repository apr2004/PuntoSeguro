# Experimento A · Instrucciones textuales

La carpeta `codigo/` contiene PuntoSeguro reconstruido desde el commit
`4df8e4e1b9010e7d42d01cde736b7403d92f7c55`, que consta en el registro de ejecución de A.
En `codigo/frontend/src/` se han integrado `Alerts.jsx` y `report.css` tal como se entregaron.
El [prompt](prompt.md) es la versión redactada disponible. La [evidencia original](<../Resultados de las pruebas/Experimento A/evidencia-pr10.txt>) indica que el test termina con código 0 y distingue las llamadas reales a la API de los datos ficticios de interfaz.

## Ejecutar la prueba original

Para ejecutar la prueba necesitas Docker con Compose, Node.js y Google Chrome. Desde esta carpeta, arranca el proyecto en una terminal:

```sh
cd codigo
docker compose -p pr10-a up --build
```

Con la aplicación disponible en `http://127.0.0.1:3000`, desde `Experimento A` en otra terminal:

```sh
cd tests
npm install --no-save --no-package-lock playwright@1.65.2
node verify-pr10.cjs
```

La prueba usa la cuenta `centro@puntoseguro.local` del perfil de desarrollo. Requiere tener libres los puertos 3000, 8080 y 5432 al arrancar. La prueba comprueba el inicio de sesión y la consulta de alertas reales. Después intercepta la lista y una conversación con datos ficticios para verificar la interfaz. El flujo de prueba funciona sin clave de LLM.
