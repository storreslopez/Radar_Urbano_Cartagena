# Extensión ALUMBRADO
Santiago Torres, Estiben Yesid, Jeishler Yepes

1. Añadir una migración V003 al listado de MigrationRunner. En SQLite reconstruir la restricción de incidente.tipo conservando filas, índices y referencias. Añadir detalle_alumbrado con incidente_id como clave primaria foránea, luminarias INTEGER y zona_oscura INTEGER.
2. Crear Alumbrado que extienda Incidente.Extension. Su constructor pasa ALUMBRADO, Datos y un mapa de detalles. El método con devuelve una instancia nueva.
3. Registrar una plantilla Tipo con Alumbrado::new, la política que devuelve si("zona_oscura") y los campos luminarias y zona_oscura con máximo positivo y cero respectivamente. Hacerlo al componer el registro antes de crear el repositorio. El mapper y el formulario usan los nombres registrados.
4. Agregar radio ALUMBRADO a preferencias y las claves campo.luminarias y campo.zona_oscura al catálogo español. Elegir una forma de marcador propia para distinguir el tipo. Actualizar la versión aceptada al restaurar copias.
5. Verificar un alta, detalle, transición, búsqueda de vecinos, ida y vuelta GeoJSON y migración de una copia anterior. Actualizar U1, U2, U8 y los casos de prueba.

La rama extensible evita cambiar la raíz sellada. La versión actual exige actualizar la composición y las migraciones. El cuarto tipo es una guía de extensión, no un incidente activo.
