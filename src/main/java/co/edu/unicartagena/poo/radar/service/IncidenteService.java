/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.service;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.io.AppConfig;
import co.edu.unicartagena.poo.radar.repository.*;
import java.time.*;
import java.util.*;

/** Coordina reglas, persistencia y actualización de vecinos en una transacción. */
public record IncidenteService(
    IncidenteRepository repo, TipoIncidenciaRegistry tipos, AppConfig cfg, Clock reloj) {
  public BoundingBox ciudad() {
    return new BoundingBox(cfg.num("sur"), cfg.num("norte"), cfg.num("oeste"), cfg.num("este"));
  }

  public List<Incidente> cerca(Incidente i) {
    return repo.findCercanos(i.d().coord(), cfg.num(i.tipo()), i.tipo(), i.d().id());
  }

  public Incidente calcular(Incidente i) {
    var d = i.d();
    long dias = d.estado().activo() ? Duration.between(d.creado(), reloj.instant()).toDays() : 0;
    int p =
        tipos
            .tipo(i.tipo())
            .politica()
            .calcular(
                i,
                dias,
                cerca(i).size(),
                (int) cfg.num("peso"),
                (int) cfg.num("edad"),
                (int) cfg.num("recurrencia"),
                (int) cfg.num("bono"));
    return i.con(d.con(d.id(), p, d.estado(), d.area(), d.actualizado()));
  }

  public void recalcular() {
    repo.transaccion(
        () -> {
          for (var i : repo.findAll()) revisar(i);
          return true;
        });
  }

  private void revisar(Incidente i) {
    var nuevo = calcular(i);
    if (nuevo.d().prioridad() != i.d().prioridad()) repo.save(nuevo, null);
  }

  public Incidente guardar(Incidente i, boolean fuera) {
    ValidadorIncidente.validar(i, tipos);
    var d = i.d();
    if (!fuera && !ciudad().contiene(d.coord()))
      throw new ValidationException("coord", "Confirme el punto fuera de Cartagena.");
    return repo.transaccion(
        () -> {
          var previo = repo.findById(d.id());
          if (d.id() > 0
              && (previo.isEmpty()
                  || previo.get().d().estado() != d.estado()
                  || !previo.get().tipo().equals(i.tipo())))
            throw new ValidationException("estado", "Recargue el reporte antes de editar.");
          var saved =
              repo.save(
                  calcular(i),
                  d.id() == 0 ? new CambioEstado(null, d.estado(), d.origen(), d.creado()) : null);
          previo.ifPresent(x -> cerca(x).forEach(this::revisar));
          cerca(saved).forEach(this::revisar);
          return saved;
        });
  }

  public Incidente cambiar(long id, EstadoIncidente estado, String nota, String area) {
    return repo.transaccion(
        () -> {
          var i = repo.findById(id).orElseThrow();
          var d = i.d();
          ValidadorIncidente.cambio(d, estado, nota, area);
          var fecha = reloj.instant();
          var saved =
              repo.save(
                  calcular(i.con(d.con(id, 0, estado, area, fecha))),
                  new CambioEstado(d.estado(), estado, nota, fecha));
          cerca(saved).forEach(this::revisar);
          return saved;
        });
  }

  public void borrarDemo() {
    repo.transaccion(
        () -> {
          for (var x : repo.findAll()) if (x.d().demo()) repo.deleteById(x.d().id());
          recalcular();
          return true;
        });
  }
}
