# SOLID y programación orientada a objetos
Santiago Torres, Estiben Yesid, Jeishler Yepes

|Principio|Evidencia verificable|
|---|---|
|Responsabilidad única|FotoService.guardar procesa la imagen. ValidadorIncidente.validar comprueba rangos. La transacción corresponde a SqliteRepository.operar.|
|Abierto y cerrado|ExporterFactory.registrar incorpora una estrategia y TipoIncidenciaRegistry.registrar incorpora una plantilla. El esquema de tipos se amplía con migraciones.|
|Sustitución|ContratoTest.servicios invoca el mismo contrato con InMemoryIncidenteRepository y SqliteIncidenteRepository.|
|Segregación|TaskRunner.run encapsula ejecución y LocationProvider.localizar solo ofrece posiciones.|
|Inversión|IncidenteService recibe IncidenteRepository. MapaPresenter recibe MapaPort y TaskRunner. App elige implementaciones.|
|Abstracción|Incidente define la información común y con(Datos) produce una nueva versión.|
|Encapsulamiento|Coordenada rechaza valores no finitos y el detalle se conserva con Map.copyOf.|
|Herencia|Basurero, Inundacion y DanioVial especializan Incidente. MigrationRunner y el repositorio heredan la plantilla JDBC.|
|Polimorfismo|El formulario y el menú pueden usar ubicaciones GPX, EXIF y NMEA mediante el mismo método localizar.|

La guía AGREGAR_TIPO.md explica qué extensiones acompañan al modelo. Los archivos y métodos se ubican en REFERENCIAS.md.
