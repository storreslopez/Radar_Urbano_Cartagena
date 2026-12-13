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
import co.edu.unicartagena.poo.radar.repository.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

/** Indicadores de gestión calculados sobre una sola lectura de los reportes. */
public record EstadisticasService(IncidenteService servicio) {
  /** Métricas de todos los reportes y agrupaciones de activos. */
  public record Informe(
      long abiertos,
      long criticos,
      long resueltos,
      OptionalDouble horas,
      List<GeoCluster.Zona> zonas,
      Map<String, Long> puntos,
      Map<String, Long> reincidencias,
      Map<String, Long> tipos,
      Map<String, Long> barrios,
      Map<String, Long> meses,
      Map<String, Long> prioridades) {}

  public Informe consultar(List<Incidente> l) {
    var zona = ZoneId.of("America/Bogota");
    var mes = YearMonth.now(servicio.reloj().withZone(zona));
    var cfg = servicio.cfg();
    var activos = l.stream().filter(i -> i.d().estado().activo()).toList();
    var fin = l.stream().map(Incidente::d).filter(d -> d.resuelto() != null).toList();
    var puntos = new TreeMap<String, Long>();
    var reincidencias = new TreeMap<String, Long>();
    for (String t : servicio.tipos().claves()) {
      var porBarrio =
          activos.stream()
              .filter(i -> i.tipo().equals(t))
              .collect(Collectors.groupingBy(i -> i.d().barrio()));
      porBarrio.forEach(
          (b, x) -> {
            long cantidad = GeoCluster.agrupar(x, cfg.num(t), 1).size();
            puntos.merge(b, cantidad, Long::sum);
            reincidencias.merge(b, x.size() - cantidad, Long::sum);
          });
    }
    return new Informe(
        activos.size(),
        activos.stream().filter(i -> i.d().prioridad() >= 80).count(),
        fin.stream().filter(d -> YearMonth.from(d.resuelto().atZone(zona)).equals(mes)).count(),
        fin.stream()
            .mapToDouble(d -> Duration.between(d.creado(), d.resuelto()).toMinutes() / 60d)
            .average(),
        GeoCluster.agrupar(activos, cfg.num("radioZona"), (int) cfg.num("minZona")),
        puntos,
        reincidencias,
        conteo(l, Incidente::tipo),
        conteo(l, i -> i.d().barrio()),
        conteo(l, i -> YearMonth.from(i.d().creado().atZone(zona)).toString()),
        conteo(l, i -> i.d().nivel().name()));
  }

  private Map<String, Long> conteo(
      List<Incidente> l, java.util.function.Function<Incidente, String> f) {
    return l.stream().collect(Collectors.groupingBy(f, TreeMap::new, Collectors.counting()));
  }
}
