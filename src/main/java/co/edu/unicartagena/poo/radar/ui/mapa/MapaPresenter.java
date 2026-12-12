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
public record MapaPresenter(MapaPort vista, TaskRunner tasks, IncidenteRepository repo) {
  public void cargar(Consumer<List<Incidente>> done) {
    tasks.run(repo::findAll, done);
  }

  public void filtrar(List<Incidente> datos, Predicate<Incidente> filtro) {
    vista.setMarcadores(datos.stream().filter(filtro).toList());
  }
}
