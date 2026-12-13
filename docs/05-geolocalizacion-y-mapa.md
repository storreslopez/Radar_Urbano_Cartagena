# Geolocalización y mapa
Santiago Torres, Estiben Yesid, Jeishler Yepes

Se utilizan grados decimales WGS84. El formulario admite texto con latitud y longitud separadas por coma. GeoJSON invierte ese orden. El rectángulo inicial cubre de 10,28 a 10,52 de latitud y de −75,62 a −75,40 de longitud. Es una referencia urbana aproximada y configurable. Salir del rectángulo requiere confirmación. No sustituye límites administrativos.

U2-location compara la selección manual con GPX, NMEA, EXIF e IP. U4-registro muestra el alta desde archivo. El GPX admite wpt, rtept y trkpt. Para NMEA se comprueban XOR, fix, minutos y hemisferio. La conexión serie usa 4800 baudios. Véase UBICACION.md para las limitaciones.

La caché predeterminada ocupa hasta 200 MB y conserva teselas de navegación interactiva. Tras siete días se revalida el recurso. El mapa solicita automáticamente las calles sin correo. La búsqueda de direcciones es independiente y requiere configurar un contacto público autorizado. Si se habilita Nominatim, escriba una búsqueda pública y pulse Enter. Hay un límite de una consulta por segundo y memoria de consultas. Evite incluir datos personales.

Políticas de referencia: [teselas](https://operations.osmfoundation.org/policies/tiles/) y [geocodificación](https://operations.osmfoundation.org/policies/nominatim/).
