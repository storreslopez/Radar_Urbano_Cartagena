/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import java.time.*;
import java.util.*;

class InMemoryIncidenteRepository implements IncidenteRepository {
  private final Map<Long, Incidente> datos = new LinkedHashMap<>();
  private final Map<Long, List<CambioEstado>> cambios = new HashMap<>();
  private long seq;

  public Incidente save(Incidente i, CambioEstado e) {
    var d = i.d();
    long id = d.id() == 0 ? ++seq : d.id();
    var x = i.con(d.con(id, d.prioridad(), d.estado(), d.area(), d.actualizado()));
    datos.put(id, x);
    if (e != null) cambios.computeIfAbsent(id, k -> new ArrayList<>()).add(e);
    return x;
  }

  public void deleteById(long id) {
    datos.remove(id);
    cambios.remove(id);
  }

  public List<Incidente> findAll() {
    return List.copyOf(datos.values());
  }

  public List<CambioEstado> historial(long id) {
    return cambios.getOrDefault(id, List.of());
  }
}
