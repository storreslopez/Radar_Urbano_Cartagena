# Estrategia de pruebas
Santiago Torres, Estiben Yesid, Jeishler Yepes

Ejecute mvn clean verify con JDK 21. Surefire genera resultados individuales en target/surefire-reports y JaCoCo escribe target/site/jacoco/index.html. Las pruebas emplean carpetas temporales y datos sintéticos. Ninguna necesita un dispositivo GPS.

ContratoTest corre el mismo recorrido con memoria y SQLite. CalidadTest recorre 25 combinaciones de estado y genera una fotografía con un bloque EXIF GPS. ArchivosTest verifica la reimportación, los duplicados y el rechazo de una ruta fuera del respaldo. EstadisticasTest compara dos métricas con SQL. Consulte la matriz del capítulo 02 y el archivo COBERTURA.md.

## Verificación manual

1. Iniciar un perfil nuevo sin conexión y confirmar 50 reportes, incluidos los descartados.
2. Abrir Lista, ordenar por prioridad y mostrar el primer caso. Comprobar el historial.
3. Registrar cada tipo con una posición manual. Probar una coordenada fuera del área y cancelar.
4. Probar archivos de demostración, cambiar de tema y reiniciar.
5. Exportar y revisar el CSV en Excel y GeoJSON en un visor geográfico.
6. Respaldar el perfil de prueba, modificar un reporte y restaurar la copia. Nunca usar datos de producción en esta prueba.
