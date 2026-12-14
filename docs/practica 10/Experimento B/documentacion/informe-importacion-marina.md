# Comprobación de importación en Visual Paradigm — P10

Fecha: 9 de diciembre de 2026. Aplicación: Visual Paradigm Professional 17.0, plugin PlantUML instalado. Se utilizó la opción de importar un diagrama individual «without semantics». Los resultados son experimentales: **no se ha conseguido una conversión totalmente equivalente**.

## Conservación y archivos

Todos los archivos extraídos de `documentacion.zip` se han comparado byte a byte con los contenidos del ZIP: coinciden, incluidos ambos modelos y `originales/`. Las importaciones y exportaciones se han hecho fuera de esa carpeta. No se ha sobrescrito ningún proyecto anterior.

- `modelos-importados.vpp`: proyecto independiente con los dos modelos importados directamente.
- `security-dsm.png` y `secure-tropos.png`: imágenes exportadas desde Visual Paradigm de las importaciones directas.
- `security_dsm.puml` y `secure_tropos.puml`: exportaciones del plugin, respectivamente; el plugin transforma guiones del nombre en guiones bajos.
- `project_semantics_semantics.puml`: archivo auxiliar creado por el plugin; no reemplaza los modelos de entrada.
- `prueba-dsm-asociaciones.puml`: copia de prueba derivada del DSM de entrada.
- `prueba-dsm-asociaciones.vpp` y `prueba_dsm_asociaciones.puml`: proyecto y exportación de esa prueba, separados de la importación directa.

## DSM: entrada frente a importación directa

Se ven las cinco clases BandejaAlertas, ControlAcceso, Auditoria, Pruebas y Cobertura. En el archivo reexportado aparecen los 47 textos de atributos de entrada, incluyendo los textos de P1–P7, T1–T9 y cobertura. Los textos se convierten en atributos privados (`-`) de clases públicas (`+class`); esta representación no equivale por sí sola a una validación de su semántica. Visualmente se aprecian las clases y los contenidos, aunque la inspección de la totalidad del texto se ha hecho sobre la exportación, no leyendo cada línea en el lienzo.

**Se perdieron las siete relaciones dirigidas:** el diagrama importado no las muestra y el archivo reexportado no contiene ninguna. Son BandejaAlertas → ControlAcceso y → Auditoria (aplica); ControlAcceso → Pruebas y Auditoria → Pruebas (verifica); Cobertura → ControlAcceso, → Auditoria y → Pruebas (relaciona). Por ello el proyecto y la imagen directos no son equivalentes al original.

## Secure Tropos: entrada frente a importación directa

La exportación contiene los cinco actores y los 23 textos de casos de uso originales. Una comparación textual normalizada por alias encuentra los mismos extremos y etiquetas en las 42 relaciones, sin tener en cuenta dirección. No hay relaciones adicionales detectadas con ese criterio.

**Las 42 flechas dirigidas `-->` pasaron a asociaciones sin dirección `--`.** Por ejemplo, `ConsultarAlertas --> Autenticar : requiere` se exporta como `Exigir_autenticacion_valida -- Consultar_alertas_autorizadas : requiere`. Se conservan extremos y etiqueta, pero no se puede recuperar la dirección exclusivamente de la asociación exportada. El orden textual también se invierte, por lo que no debe interpretarse como orientación. En la vista importada algunos textos se muestran abreviados con puntos suspensivos y el diagrama excede la ventana; que los textos completos aparezcan en PlantUML no implica que sean legibles en el PNG.

El archivo utiliza actores y casos de uso UML como representación del modelo; esta importación no demuestra soporte de elementos nativos ni de la semántica formal de Secure Tropos.

## Prueba de sintaxis para el DSM

En una copia se sustituyeron las siete flechas `-->` por asociaciones `--`, sin modificar los textos ni los archivos recibidos. Visual Paradigm sí mostró líneas etiquetadas y su reexportación contiene siete asociaciones con extremos y etiquetas correspondientes. **La dirección original se pierde deliberadamente en esa prueba:** es una solución parcial para visualizar la conectividad, no una conversión equivalente ni una decisión de seguridad aprobada. El original y la matriz de trazabilidad deben seguir siendo la referencia para el sentido de las relaciones.

## Alcance y trabajo pendiente

No se han cambiado requisitos ni decisiones; la política de ámbito continúa pendiente de validación por el grupo. No se han ejecutado T1–T9, implementado la funcionalidad ni realizado el experimento B. Queda por resolver una conversión que preserve la dirección y comprobarla de nuevo; si se necesita una representación fiel y legible en Visual Paradigm, revisar además el tamaño y distribución de los elementos. El prompt del experimento A, el commit inicial común y el modelo de IA siguen pendientes.
