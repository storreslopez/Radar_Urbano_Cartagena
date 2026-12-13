# Radar Urbano Cartagena

**¿Qué punto de la ciudad conviene atender primero?** Radar Urbano permite registrar basureros satélite, inundaciones y daños viales, comparar su prioridad y seguir cada caso hasta su resolución.

**[Abrir la guía interactiva](https://storreslopez.github.io/Radar_Urbano_Cartagena/)** · [Descargar informe en Word](https://storreslopez.github.io/Radar_Urbano_Cartagena/Radar_Urbano_Cartagena.docx) · [Manual](https://storreslopez.github.io/Radar_Urbano_Cartagena/#11) · [Diagramas UML](https://storreslopez.github.io/Radar_Urbano_Cartagena/#uml) · [Guion de sustentación](https://storreslopez.github.io/Radar_Urbano_Cartagena/#13)

[![Ver la demostración de Radar Urbano Cartagena en 1 minuto y 7 segundos](docs/demo.webp)](https://storreslopez.github.io/Radar_Urbano_Cartagena/#video)

**[▶ Ver la demostración con capítulos](https://storreslopez.github.io/Radar_Urbano_Cartagena/#video)** · [Abrir el MP4 en Full HD](https://storreslopez.github.io/Radar_Urbano_Cartagena/demo.mp4) · [Ver el mapa de incidentes](docs/mapa.webp)

*Aplicación de escritorio desarrollada en Java 21 con Swing, FlatLaf y SQLite. Datos ficticios. Cartografía © [Colaboradores de OpenStreetMap](https://www.openstreetmap.org/copyright).*

## Explorar el proyecto en el navegador

La [guía de Radar Urbano](https://storreslopez.github.io/Radar_Urbano_Cartagena/) reúne el manual, las capturas y la documentación técnica. Pulsa **Ctrl + K** o **⌘ + K** para buscar un tema.

| Para la sustentación | Qué puedes probar |
| --- | --- |
| [Calculadora de prioridad](https://storreslopez.github.io/Radar_Urbano_Cartagena/#PRIORIDAD) | Cambia la severidad, la antigüedad y los riesgos del caso de La Boquilla. |
| [Ciclo de un reporte](https://storreslopez.github.io/Radar_Urbano_Cartagena/#estados) | Verifica un aviso, asigna un área, resuélvelo y prueba a reabrirlo. |
| [Diseño orientado a objetos](https://storreslopez.github.io/Radar_Urbano_Cartagena/#10) | Identifica herencia, polimorfismo y los principios SOLID en el código. |
| [Diagramas UML](https://storreslopez.github.io/Radar_Urbano_Cartagena/#uml) | Amplía las 14 vistas del sistema o descarga sus versiones SVG. |
| [Pruebas](https://storreslopez.github.io/Radar_Urbano_Cartagena/#09) | Consulta los escenarios de validación y la [cobertura por capa](https://storreslopez.github.io/Radar_Urbano_Cartagena/#COBERTURA). |

## Ejecutar la aplicación

Necesitas un **JDK 21** con entorno gráfico y **Maven 3.9**. Comprueba con `mvn -v` que Maven usa Java 21. La primera compilación descarga las dependencias de Maven Central.

```sh
git clone https://github.com/storreslopez/Radar_Urbano_Cartagena.git
cd Radar_Urbano_Cartagena
mvn clean verify
java -jar target/radar.jar
```

Después de compilar, puedes iniciar el JAR con Java 21 sin abrir un IDE. La base de datos, las fotos, las preferencias y la caché se guardan en `~/.radar-urbano-cartagena/`. Si se interrumpe la conexión, el mapa conserva los marcadores y muestra las calles guardadas o una cuadrícula.

## Demostración en clase

En el video puedes ir directamente al [cálculo de prioridad](https://storreslopez.github.io/Radar_Urbano_Cartagena/#video/18), al [registro de un incidente](https://storreslopez.github.io/Radar_Urbano_Cartagena/#video/31.8) o a las [estadísticas](https://storreslopez.github.io/Radar_Urbano_Cartagena/#video/48).

Para ensayar sin modificar el perfil habitual, inicia la aplicación con un directorio independiente.

```sh
java "-Druc.home=ensayo" -jar target/radar.jar
```

1. **Busca La Boquilla.** Al iniciar un perfil nuevo se crean 50 reportes simulados. El mapa muestra 44 porque oculta los seis descartados.
2. **Abre el caso 15.** El basurero de mayor prioridad suma 90 puntos. La severidad aporta 60, la antigüedad 15, la quema 10 y otro reporte cercano 5.
3. **Consulta Estadísticas.** Los 39 reportes activos se agrupan en 23 puntos. La diferencia corresponde a 16 avisos adicionales en esos lugares.
4. **Crea un reporte.** En Mi ubicación, carga el [recorrido GPX simulado](demo/recorrido_demo.gpx). Guarda el aviso, verifícalo y selecciona un área para pasarlo a gestión.
5. **Exporta los resultados.** En Archivos, usa CSV para una hoja de cálculo, GeoJSON para un mapa o JSON para incluir el historial. El respaldo ZIP conserva la base y las fotografías.

## Recursos del proyecto

- [Código fuente](src/main/) y [pruebas JUnit](src/test/). El informe de cobertura queda en `target/site/jacoco/index.html` después de ejecutar `mvn clean verify`.
- [Diagrama de clases editable](diagramas/diagrama_clases.drawio) · [Imagen del diagrama](diagramas/diagrama_clases.png) · [Fuentes PlantUML](diagramas/fuente/).
- [Datos de demostración](demo/) y [ejemplo de extensión para alumbrado](ejemplos/alumbrado/).

---

**Universidad de Cartagena** · Ingeniería de Sistemas · Programación Orientada a Objetos 2026-2

Santiago Torres y Estiben Yesid

Trabajamos con el equipo de la Universidad Andrés Bello de El Salvador. Su aporte no cubría las necesidades de la aplicación local, por lo que no lo incorporamos en la versión final.
