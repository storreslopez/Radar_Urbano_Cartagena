# Radar Urbano Cartagena
Santiago Torres, Estiben Yesid, Jeishler Yepes

Aplicación local de escritorio para registrar y priorizar basureros satélite, inundaciones y daños viales. Usa Java 21, Swing y SQLite.

## Documentación interactiva

Descarga [la guía en HTML](docs/index.html) y abre el archivo en un navegador. Funciona sin conexión y contiene el manual, los diagramas UML, un simulador de estados y una calculadora de prioridad. Pulsa **Ctrl + K** para buscar. En macOS usa **⌘ + K**.

Para actualizar la guía después de editar los capítulos Markdown, los diagramas o la plantilla de `tools/web`, ejecuta estos comandos desde la raíz del repositorio con Python 3.10 o posterior.

```sh
python -m pip install markdown-it-py==4.0.0
python tools/generar_sitio.py
```

El generador crea `docs/index.html`. Guarda el archivo actualizado junto con las fuentes. Para añadir una sección nueva, registra su clave en `GROUPS` dentro del generador. El sitio puede servirse directamente desde `docs/`.

## Compilar y ejecutar

Verifique con `mvn -v` que Maven 3.9 esté usando JDK 21. La primera compilación necesita acceso a Maven Central. Desde esta carpeta ejecute lo siguiente.

```sh
mvn clean verify
java -jar target/radar.jar
```

Para aislar una prueba use `java "-Druc.home=prueba" -jar target/radar.jar`. El perfil habitual está en `~/.radar-urbano-cartagena`. El primer inicio genera 50 reportes ficticios. OpenStreetMap muestra las calles automáticamente sin correo. La caché, la cuadrícula y los marcadores funcionan sin internet.

## Consultar las evidencias

- [Índice de los 16 capítulos](docs/00-indice.md) y [manual](docs/11-manual-de-usuario.md)
- [Diseño y SOLID](docs/10-solid-y-poo.md) y [ejemplo compilable de alumbrado](docs/AGREGAR_TIPO.md)
- [Guion](docs/13-guion-de-sustentacion.md) y [procedencia](docs/DATOS.md)
- [Pruebas](docs/09-pruebas.md) y [decisiones](DECISIONES.md)

Use `mvn javadoc:javadoc` para generar la referencia de la API. Después de verify, `python tools/medir.py` calcula la cobertura de las capas requeridas y actualiza las referencias al código. El listado detallado de pruebas queda en target/surefire-reports.

La herramienta de empaquetado es para preparar la distribución académica desde el proyecto de autoría. Requiere los archivos de Office y el lanzador en entregables, las imágenes UML en diagramas, Javadoc y un entorno Java para Windows indicado con `--java`. Estos recursos de distribución se suministran por separado en las carpetas 01, 02, 04, 05 y 06 del ZIP. Maven solo necesita la carpeta de código.
