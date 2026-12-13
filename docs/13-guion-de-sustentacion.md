# Sustentación de ocho minutos

Santiago Torres, Estiben Yesid y Jeishler Yepes

## Preparación

Abran Radar Urbano con un perfil de ensayo nuevo, como indica el archivo LEEME. Comprueben que la base contiene 50 reportes simulados y que el mapa muestra 44. Recorran La Boquilla en el mapa para conservar las calles en la caché. Tengan a mano el archivo `07_Datos_Demostracion/recorrido_demo.gpx`.

Las gráficas corresponden a la base inicial. Al crear el reporte de prueba, aclaren que los totales en pantalla pueden cambiar. Si falla la conexión, continúen con las calles guardadas o con las capturas de la presentación.

## 1. Radar Urbano Cartagena

**Santiago Torres, de 0:00 a 0:40**

Si mañana volvemos a una esquina y hay bolsas de basura, ¿cómo sabemos si el reporte anterior sigue abierto?

Somos Santiago, Estiben y Jeishler. Desarrollamos una aplicación local en Java Swing para ubicar cada aviso y seguir las decisiones que toma el equipo. El caso que mostraremos es ficticio.

## 2. ¿Qué pasó con el aviso anterior?

**Santiago Torres, de 0:40 a 1:30**

El primer entregable abordó los basureros satélite y recogió antecedentes de El Pozón y del sector Territorio Mío y Villa Rosita. La ilustración representa una esquina ficticia.

Adaptamos la propuesta al trabajo de campo con un portátil. La aplicación usa Java 21, Swing y SQLite. También permite registrar inundaciones y daños viales. La base queda en el equipo, sin cuentas de ciudadanos.

## 3. Los 44 reportes visibles en el mapa

**Santiago Torres, de 1:30 a 2:30**

Seis reportes descartados están ocultos. Los números de los círculos suman los 44 visibles. Al acercarse, el mapa separa los marcadores. Un cuadrado indica un basurero, un círculo una inundación y un triángulo un daño vial.

En el programa, busquen La Boquilla y pulsen Enter. Las calles se cargan automáticamente desde OpenStreetMap. Aquí la indicación Caché muestra que la aplicación recuperó las imágenes guardadas. Donde falte cartografía se conserva la cuadrícula con los marcadores.

Estiben va a abrir el caso de mayor prioridad.

## 4. El caso 15 de La Boquilla

**Estiben Yesid, de 2:30 a 3:40**

En Lista, abran el primer basurero de La Boquilla y pulsen Editar. La tarjeta de la foto identifica una simulación. La aplicación elimina los metadatos EXIF de la copia que guarda.

Para demostrar un alta independiente, cierren la edición sin guardar. En Mi ubicación carguen recorrido_demo.gpx. Creen «Residuos junto al canal» con severidad 4, volumen de 2 m³ y cercanía al agua. Guarden con Ctrl+S.

Volvamos al caso 15. El puntaje que sigue corresponde a la base original, antes de añadir el ejemplo.

## 5. Cómo se obtienen los 90 puntos

**Estiben Yesid, de 3:40 a 4:10**

Multiplicamos la severidad 5 por 12. Sumamos 15 puntos porque el caso lleva abierto más de 15 días, 10 por quema y 5 por un basurero activo a 17 metros.

El propio reporte y los cerrados quedan fuera del cálculo de cercanía. El puntaje sirve para ordenar la revisión.

## 6. Cuatro horas hasta el inicio de la gestión

**Estiben Yesid, de 4:10 a 4:30**

En el reporte recién creado, elijan Verificado y luego En gestión con el área Aseo. El historial de la pantalla corresponde al caso 15. El sistema exige una nota al reabrir o descartar.

Las horas exactas cambian al iniciar un perfil nuevo.

## 7. Herencia y sustitución

**Estiben Yesid, de 4:30 a 5:20**

Incidente es una clase abstracta sellada. Basurero, Inundacion y DanioVial heredan los datos comunes. Coordenada valida los rangos de latitud y longitud. El registro de tipos elige la política de prioridad correspondiente.

La interfaz IncidenteRepository permite cambiar la persistencia sin cambiar el servicio. Esto ilustra inversión de dependencias. ContratoTest comprueba que los dos repositorios se comportan igual.

Jeishler mostrará qué conclusiones permite sacar el conjunto de prueba.

## 8. Reportes, puntos y zonas críticas

**Jeishler Yepes, de 5:20 a 6:20**

En Estadísticas, comparen la base inicial con el perfil de la demostración en vivo. El alta anterior puede cambiar los totales. Para agrupar puntos se exige el mismo barrio y tipo. El radio es de 30 metros para basura y vía, y de 100 metros para inundación.

En La Boquilla, el caso 23 conecta los casos 15 y 7. Está a 17 metros de uno y a 24 del otro. Así, los tres forman un solo punto aunque los extremos estén a 31 metros.

Las reincidencias cuentan avisos adicionales. No demuestran que el sitio se haya limpiado ni cuántas personas lo reportaron.

## 9. Exportación y respaldo

**Jeishler Yepes, de 6:20 a 7:20**

Abran Archivos y exporten la selección visible en GeoJSON. Para el caso 15 el par empieza por −75,493508 y continúa con 10,476786. Ese orden corresponde a longitud y latitud.

Muestren el informe de validación antes de confirmar una importación. Para recuperar también las fotos, creen un respaldo ZIP. Eviten restaurarlo durante la exposición porque reemplaza los datos del perfil.

Las 15 pruebas automatizadas de la entrega pasaron. Una de ellas verifica el rechazo de rutas que intenten salir de la carpeta de restauración.

## 10. ¿Dónde empezar el recorrido?

**Jeishler Yepes, de 7:20 a 8:00**

El coordinador puede justificar por qué eligió un sitio y consultar qué pasó antes. El caso de La Boquilla sirve para explicarlo con datos simulados. Todavía hace falta medir el impacto real.

Como ampliación, ensayamos alumbrado en una copia separada que conservó los 50 casos. Si varios equipos necesitaran compartir registros habría que definir permisos y resolver conflictos. Gracias.
