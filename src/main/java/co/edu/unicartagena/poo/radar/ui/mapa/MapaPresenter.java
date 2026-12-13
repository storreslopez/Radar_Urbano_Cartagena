/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui.mapa;

import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.task.*;
import java.time.*;
import java.util.*;
import java.util.function.*;

/** Carga y filtra reportes antes de actualizar la vista. */
public final class MapaPresenter {
  private final MapaPort vista;
  private final TaskRunner tasks;
  private final IncidenteRepository repo;
  private final java.beans.PropertyChangeSupport cambios =
      new java.beans.PropertyChangeSupport(this);
  private List<Incidente> visibles = List.of();

  public MapaPresenter(MapaPort vista, TaskRunner tasks, IncidenteRepository repo) {
    this.vista = vista;
    this.tasks = tasks;
    this.repo = repo;
  }

  /** Criterios comunes a lista, mapa y exportación de la vista filtrada. */
  public record Filtro(
      String texto, String tipo, EstadoIncidente estado, NivelPrioridad nivel, Instant desde) {
    boolean coincide(Incidente i) {
      var d = i.d();
      return !d.creado().isBefore(desde)
          && (tipo == null || tipo.equals(i.tipo()))
          && (estado == null ? d.estado() != EstadoIncidente.DESCARTADO : d.estado() == estado)
          && (nivel == null || d.nivel() == nivel)
          && (d.titulo() + " " + d.barrio() + " " + d.referencia())
              .toLowerCase(Locale.ROOT)
              .contains(texto.strip().toLowerCase(Locale.ROOT));
    }
  }

  public void cargar(Consumer<List<Incidente>> done) {
    tasks.run(repo::findAll, done);
  }

  public void observar(Consumer<List<Incidente>> filtro, Consumer<Incidente> seleccion) {
    cambios.addPropertyChangeListener("filtro", ev -> filtro.accept(visibles));
    cambios.addPropertyChangeListener(
        "seleccion", ev -> seleccion.accept((Incidente) ev.getNewValue()));
    vista.alSeleccionar(i -> cambios.firePropertyChange("seleccion", null, i));
  }

  public void filtrar(List<Incidente> datos, Filtro filtro) {
    visibles = datos.stream().filter(filtro::coincide).toList();
    vista.setMarcadores(visibles);
    cambios.firePropertyChange("filtro", null, visibles);
  }
}
