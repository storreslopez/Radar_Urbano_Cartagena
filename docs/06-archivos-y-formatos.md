# Archivos y formatos
Santiago Torres, Estiben Yesid, Jeishler Yepes

Los archivos se agrupan bajo el directorio ruc.home.

|Ruta o formato|Responsable y ciclo de vida|
|---|---|
|config/app.properties|AppConfig superpone preferencias UTF-8 a los valores incluidos y sustituye mediante temporal.|
|data/radar.db|SQLite conserva cabecera, detalles y auditoría. WAL y SHM pueden aparecer mientras hay conexiones.|
|data/fotos y thumbs|FotoService crea JPEG con nombre UUID y miniaturas regenerables.|
|data/cache/teselas|Teselas mantiene los PNG de la navegación. Se pueden limpiar desde Configuración.|
|logs/app.log|Logback rota por fecha y tamaño.|
|exports|Intercambio usa un archivo temporal y lo mueve al finalizar.|
|backups|RespaldoService genera una copia consistente con VACUUM INTO y agrega las fotos.|
|GPX y NMEA|Archivos de lectura. La selección guarda posición, fuente y precisión disponible.|

CSV utiliza punto y coma, BOM UTF-8 y decimales con punto. Las cadenas de texto que parecen fórmulas llevan apóstrofo preventivo. GeoJSON utiliza FeatureCollection y Point en orden longitud, latitud. JSON incluye el detalle y el historial. Las fechas de intercambio son instantes ISO 8601 UTC.

La importación admite hasta 10 MB y 10 000 filas. Primero revisa UUID, coordenadas, severidad, estado y tipo. Si faltan los datos particulares se deben completar en el asistente. Al confirmar se insertan solo filas válidas. Para recuperar el historial y las fotos utilice el ZIP. Véase U4-exportar.
