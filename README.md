# Radar Urbano Cartagena

**Aplicación de escritorio para registrar, ubicar y priorizar incidentes en Cartagena de Indias.** Permite hacer seguimiento a basureros satélite, inundaciones y daños viales desde el primer aviso hasta su resolución.

[Descargar la guía interactiva](https://github.com/storreslopez/Radar_Urbano_Cartagena/raw/refs/heads/main/docs/index.html) · [Ejecutar el proyecto](#ejecutar-el-proyecto) · [Probar la demo](#probar-la-demo) · [Explorar los diagramas](diagramas/export/)

![Mapa de Radar Urbano Cartagena con reportes simulados agrupados por ubicación](tools/web/capturas/city.webp)

*Vista de la aplicación con datos ficticios. Cartografía © [Colaboradores de OpenStreetMap](https://www.openstreetmap.org/copyright).*

## Ejecutar el proyecto

Necesitas un **JDK 21** con entorno gráfico y **Maven 3.9**. La primera compilación descarga las dependencias de Maven Central. Comprueba con `mvn -v` que Maven usa Java 21.

```sh
git clone https://github.com/storreslopez/Radar_Urbano_Cartagena.git
cd Radar_Urbano_Cartagena
mvn clean verify
java -jar target/radar.jar
```

Para los siguientes inicios basta con ejecutar el JAR con Java 21. La base SQLite, las fotos, las preferencias y la caché se guardan en `~/.radar-urbano-cartagena/`. La aplicación funciona en un solo equipo, sin cuentas ni servidor propio.

## Probar la demo

Para ensayar sin modificar tu perfil habitual, inicia la aplicación desde la raíz del proyecto con un directorio independiente.

```sh
java "-Druc.home=target/ensayo" -jar target/radar.jar
```

Este perfil es temporal. El comando `mvn clean` elimina el directorio `target/`.

1. **Ubica un reporte.** Busca *La Boquilla* y pulsa Enter. Un perfil nuevo incluye 50 reportes simulados. La vista inicial oculta los seis descartados.
2. **Revisa la prioridad.** Abre el primer basurero de la lista. El caso 15 obtiene 90 puntos por severidad, antigüedad, quema y cercanía a otro reporte activo.
3. **Compara los resultados.** En Estadísticas, los 39 reportes activos se agrupan en 23 puntos. Las 16 reincidencias cuentan avisos adicionales en esos lugares.
4. **Registra un incidente.** En Mi ubicación, carga el [recorrido GPX de ejemplo](demo/recorrido_demo.gpx). Guarda el aviso, verifícalo y selecciona un área para pasarlo a gestión.
5. **Comparte o respalda.** Exporta la selección desde Archivos. Usa CSV para una hoja de cálculo, GeoJSON para un mapa o JSON para conservar el historial. El respaldo ZIP incluye la base y las fotos.

Sin conexión, la aplicación utiliza las calles guardadas en caché. Donde falten imágenes conserva los marcadores sobre una cuadrícula.

## Guía interactiva

Abre [`docs/index.html`](docs/index.html) en un navegador después de clonar el repositorio o [descarga el HTML](https://github.com/storreslopez/Radar_Urbano_Cartagena/raw/refs/heads/main/docs/index.html). Es un archivo autónomo que funciona sin internet. Usa **Ctrl + K** o **⌘ + K** para buscar.

- **Manual de usuario** con capturas de la aplicación y solución de problemas.
- **Calculadora de prioridad** y **simulador de estados** para ensayar las reglas sin cambiar la base.
- **14 diagramas UML** con zoom y descarga en SVG.
- **Guía técnica** con arquitectura, pruebas, cobertura y ejemplos de SOLID.

<details>
<summary>Publicar la guía en GitHub Pages</summary>

En la [configuración de Pages](https://github.com/storreslopez/Radar_Urbano_Cartagena/settings/pages), selecciona **Deploy from a branch**, elige la rama **main** y la carpeta **/docs**, y pulsa **Save**. Cuando termine el despliegue, la guía estará en [storreslopez.github.io/Radar_Urbano_Cartagena/](https://storreslopez.github.io/Radar_Urbano_Cartagena/).

La carpeta de publicación contiene el HTML y `.nojekyll`. Pages sirve la guía estática. La aplicación Java sigue ejecutándose en el equipo del usuario.

</details>

## Código y pruebas

| Ruta | Contenido |
| --- | --- |
| [src/main](src/main/) | Interfaz Swing y FlatLaf, mapa, reglas del dominio, persistencia y migraciones |
| [src/test](src/test/) | Pruebas JUnit de contratos, geolocalización, archivos, arquitectura y accesibilidad |
| [demo](demo/) | Reportes ficticios, recorrido GPX y sentencias NMEA simuladas |
| [diagramas](diagramas/) | Modelo editable en draw.io y fuentes PlantUML |
| [ejemplos/alumbrado](ejemplos/alumbrado/) | Extensión de ejemplo para incorporar un cuarto tipo de incidente |
| [tools](tools/) | Generación de la guía, diagramas y medición de cobertura |

`mvn clean verify` ejecuta las pruebas y genera el informe de cobertura en `target/site/jacoco/index.html`. Para generar la referencia de la API, ejecuta `mvn javadoc:javadoc`.

<details>
<summary>Actualizar el sitio a partir de la plantilla y los recursos</summary>

Usa Python 3.10 o posterior desde la raíz del repositorio.

```sh
python -m pip install markdown-it-py==4.0.0
python tools/generar_sitio.py
```

El generador conserva los capítulos incluidos en el HTML y actualiza los que tengan una fuente local disponible. También incorpora las capturas, los diagramas y las transiciones de estado. Revisa el resultado en el navegador y guarda los cambios de `docs/index.html` junto con los de la plantilla.

</details>

---

**Universidad de Cartagena** · Ingeniería de Sistemas · Programación Orientada a Objetos 2026-2

Santiago Torres, Estiben Yesid y Jeishler Yepes · [Bibliotecas y licencias](THIRD_PARTY.md)
