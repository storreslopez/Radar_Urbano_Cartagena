# ADR 0004. Cartografía
Santiago Torres, Estiben Yesid, Jeishler Yepes

Decisión aceptada para la versión 1.0.0.

JXMapViewer2 proyecta posiciones. El adaptador solicita teselas visibles y permite cuadrícula.

Se evaluó la siguiente alternativa. Mapa dependiente de navegador.

El equipo eligió activar el mapa desde el primer inicio. El identificador estable de Radar Urbano permite solicitar las teselas sin correo. Se conserva el contacto opcional y un control para desactivar las solicitudes. La búsqueda de direcciones sigue siendo optativa y requiere un contacto en esta versión. Véase la [política de OpenStreetMap](https://operations.osmfoundation.org/policies/tiles/).
