# Arquitectura y despliegue
Santiago Torres, Estiben Yesid, Jeishler Yepes

## Contexto y contenedores

U7 muestra un proceso Java 21 para una persona y un directorio privado con la base, los archivos de apoyo y las preferencias. El servidor de teselas es externo y opcional. No hay servidor del equipo. En comparación con la propuesta inicial, se retiran el cliente de API remota, la cola de pendientes y la sincronización. En su lugar, el intercambio se realiza con archivos y se añade localización mediante estrategias.

## Componentes

App conecta la persistencia, las vistas y los servicios. MainFrame contiene las secciones con CardLayout. Escritorio coordina mapa, filtros y lista. MapaPresenter recibe un puerto y el ejecutor de tareas. MapaAdapter traduce entre GeoPosition y Coordenada. SwingTaskRunner lanza SwingWorker y devuelve la respuesta al hilo de eventos. Los formularios recogen la entrada y delegan la validación al dominio.

La capa service conoce el contrato IncidenteRepository. La implementación JDBC mantiene la conexión de cada transacción en el hilo que la inicia. Así se incluye en la misma confirmación la escritura de cabecera, detalle y cambio, además de la revisión de vecinos. Al fallar, la operación revierte. Véanse U6 y los ADR 0001 a 0007.
