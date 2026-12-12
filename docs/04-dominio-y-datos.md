# Dominio y datos
Santiago Torres, Estiben Yesid, Jeishler Yepes

U1 y U2 describen Incidente y sus subtipos. Datos encapsula la identidad, coordenada, tiempos, estado y puntaje. Las cantidades tienen límites por tipo. La severidad admite enteros de 1 a 5. El título requiere de 3 a 120 caracteres y la descripción admite hasta 1000.

## Tablas y claves

|Tabla|Responsabilidad y relación|
|---|---|
|incidente|Clave local id y uuid único de intercambio. Conserva tipo, posición, precisión, estado, origen, evidencia y tiempos.|
|barrio|Nombre único, localidad y centroide opcionales.|
|area_responsable|Clave de categoría, nombre y entidad sugerida sin verificar.|
|detalle_basurero|Residuo, volumen en m³, quema y proximidad al agua.|
|detalle_inundacion|Nivel en cm, bloqueo, viviendas afectadas y causa.|
|detalle_danio_vial|Ancho y profundidad en cm, vía principal y riesgo.|
|historial_estado|Secuencia de cambios por id de reporte, nota e instante UTC.|
|esquema_version|Identificador y fecha de aplicación de cada migración.|

U8 muestra las claves. Cada detalle comparte clave con incidente y se elimina en cascada. V001 crea el esquema y V002 agrega el origen. Los índices geográfico y de estado acotan consultas. La primera escritura registra el estado inicial con origen nulo en la transición.

## Seguimiento

U5 admite verificar o descartar un caso nuevo. Al verificar se permite asignar gestión o descartar. La gestión exige un área y puede volver a verificación o resolverse. Una reapertura devuelve el caso a gestión y elimina la fecha de resolución. Reabrir y descartar requieren motivo. Descartado es terminal.

Consulte PRIORIDAD.md y ZONAS.md para las reglas de cálculo. U4 ilustra cambios de estado y revisión de vecinos.
