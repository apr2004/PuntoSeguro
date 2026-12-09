# Comprobación posterior de la interfaz de B

`verificar-interfaz-b.cjs` se preparó durante la revisión de la entrega a partir del test de interfaz de A, adaptando el valor de «Todos» y el selector del mensaje vacío. El script comprueba también el texto de la cabecera al mostrar todos los estados. Las cinco pruebas originales de B siguen en `Experimento B/codigo/frontend/test/alertFilters.test.js`.

Con el proyecto B disponible en `http://127.0.0.1:3000`, ejecuta desde esta carpeta con Node.js y Google Chrome:

```sh
npm install --no-save --no-package-lock playwright@1.65.2
node verificar-interfaz-b.cjs
```

La variable `PR10_URL` permite indicar otra URL local. El [registro](<../verificacion-de-integracion.txt>) incluye la comprobación de la API y las pruebas de interfaz con datos ficticios.
