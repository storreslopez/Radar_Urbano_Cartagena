# Requisitos y trazabilidad
Santiago Torres, Estiben Yesid, Jeishler Yepes

Los códigos RF identifican funciones y RN los criterios técnicos. Cada fila combina una comprobación automatizada con la pantalla donde se observa el resultado.

|ID y prioridad|Criterio de aceptación|Clase|Prueba|Vista|
|---|---|---|---|---|
|RF01 Alta|Guardar los tres tipos y recuperarlos por UUID|SqliteIncidenteRepository|ContratoTest|Registro|
|RF02 Alta|Limitar estados y exigir motivo|ValidadorIncidente|CalidadTest|Detalle|
|RF03 Alta|Calcular la prioridad y buscar en metros|IncidenteService|ContratoTest|Mapa|
|RF04 Alta|Filtrar marcadores desde el presentador|MapaPresenter|MapaPresenterTest|Mapa|
|RF05 Alta|Leer rutas y validar el checksum|NmeaLocationProvider, GpxLocationProvider|UbicacionTest|Mi ubicación|
|RF06 Alta|Conservar JPEG sin coordenadas EXIF|FotoService|CalidadTest|Registro|
|RF07 Alta|Exportar con longitud primero y validar duplicados|Intercambio|ArchivosTest|Archivos|
|RF08 Alta|Recuperar fotos y base desde copia válida|RespaldoService|ArchivosTest|Archivos|
|RF09 Media|Distinguir reportes, puntos y zonas|EstadisticasService|EstadisticasTest|Estadísticas|
|RN01 Alta|Respetar dependencias|IncidenteRepository|ArquitecturaTest|Todas|
|RN02 Alta|Presentar créditos completos|App|EncabezadosTest|Acerca de|
|RN03 Alta|Conservar contraste en ambos temas|ThemeManager|ContrasteTest|Todas|
|RN04 Alta|Mantener clases y relaciones documentadas|Incidente|UmlConsistenciaTest|U1 y U2|

Las pruebas sobre servicios se complementan con el recorrido visual del capítulo 14. La lectura física del puerto y los servicios externos requieren una comprobación en el entorno de uso.
