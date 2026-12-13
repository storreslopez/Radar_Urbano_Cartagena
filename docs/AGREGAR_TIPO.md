# Extensión ALUMBRADO
Santiago Torres, Estiben Yesid, Jeishler Yepes

El ejemplo compilable está en `ejemplos/alumbrado` dentro de las fuentes. La aplicación base ofrece tres tipos. Para probar un cuarto en un perfil independiente, ejecute estos comandos desde la raíz del código en PowerShell con JDK 21 y Maven 3.9.

```powershell
mvn -q clean verify
javac -encoding UTF-8 -cp target/radar.jar -d target/ampliacion ejemplos/alumbrado/src/main/java/ejemplo/ProveedorAlumbrado.java
java "-Druc.home=ensayo-luz" -cp "target/radar.jar;target/ampliacion;ejemplos/alumbrado/src/main/resources" co.edu.unicartagena.poo.radar.App
```

En Linux y macOS use dos puntos entre las tres rutas del parámetro `-cp`. Para el ensayo de migración, abra primero ese perfil con el JAR base, ciérrelo y ejecute el tercer comando. Conserve un respaldo previo. El esquema 3 necesita la extensión para volver a abrirse.

1. **Herencia.** ProveedorAlumbrado.Alumbrado extiende Incidente.Extension. Implementa con para crear una versión con los nuevos datos comunes.
2. **Registro.** META-INF/services declara el proveedor. App lo descubre mediante ServiceLoader. El proveedor define la fábrica, los campos luminarias y zona_oscura y la bonificación por zona oscura. El radio inicial de extensiones es 30 m y se puede cambiar en Configuración.
3. **Persistencia.** MigrationRunner detecta V003__extension.sql. Dentro de la transacción copia los detalles y el historial a tablas temporales, reconstruye la tabla común y sus índices, restituye las filas y crea detalle_alumbrado. DetalleMapper deriva las columnas de la plantilla. Los siguientes scripts siguen el patrón V004__extension.sql y así sucesivamente.
4. **Interfaz.** Seleccione el cuarto tipo en el formulario. El registro genera los campos y el mapa reserva el rombo para extensiones. Las etiquetas sin traducción se forman separando las palabras de la clave.
5. **Comprobación.** El ensayo en Windows conservó los 50 casos base, añadió un caso de alumbrado desde Swing y dejó la comprobación de claves foráneas sin errores. Los diagramas y el informe corresponden a la distribución de tres tipos.
