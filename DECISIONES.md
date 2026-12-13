# Decisiones de implementación
Santiago Torres, Estiben Yesid, Jeishler Yepes

- El equipo confirmó estos tres nombres y la grafía Jeishler. Tienen prioridad sobre la portada del primer entregable. El encargo final incluye expresamente Word y PowerPoint.
- Se conserva el basurero satélite como caso de exposición y se amplía el modelo a inundaciones y daños viales. El gestor trabaja localmente. Se cuentan observaciones y puntos agrupados sin identificar personas.
- Se tomó el valor predeterminado que admite Maven y bibliotecas de escritorio. La interfaz emplea Swing y FlatLaf. El JAR incluye las dependencias. El entorno Java de Windows se distribuye aparte para permitir el inicio sin alterar el Java instalado.
- La aplicación usa el perfil del usuario. Las pruebas, las capturas y el ensayo de la extensión se ejecutaron con perfiles aislados. La simulación usa fechas relativas al primer inicio. La evidencia sintética evita exponer imágenes personales.
- Se adoptó el encuadre aproximado 10.4270, −75.5230 y zoom 12. Los puntos de referencia ilustran la simulación y carecen de verificación de campo. Las áreas son propuestas editables.
- Por solicitud posterior del equipo, OpenStreetMap funciona desde el primer inicio con un identificador estable y sin exigir correo. Las preferencias permiten desactivar la descarga de teselas y usar la caché o la cuadrícula. La búsqueda en línea y el servicio por IP son optativos.
- El mapa separa su presentador de Swing. En las demás pantallas los controles de Swing delegan en servicios y coordinan parte de la interacción. El catálogo español centraliza la interfaz y los mensajes de validación proceden de las reglas del dominio.
- Las migraciones adicionales se descubren por numeración. La demostración de ALUMBRADO se incluye como extensión separada para evitar alterar las tres especialidades originales.
- Se comprobó el CSV en Excel y el GeoJSON con GDAL. El archivo editable de draw.io se comprobó mediante su XML y referencias y se incluyeron vistas PNG y SVG de los modelos.
- La guía web se genera desde Markdown y recursos del proyecto. El HTML incluye las capturas, el buscador y los diagramas para permitir su consulta sin conexión. Los simuladores son ejercicios independientes y no escriben en la base de datos.
- El informe y la presentación usan el mismo perfil de demostración como referencia para los cálculos. Las tres ilustraciones se generaron para la exposición y representan escenas ficticias. Las capturas muestran la aplicación en funcionamiento.
