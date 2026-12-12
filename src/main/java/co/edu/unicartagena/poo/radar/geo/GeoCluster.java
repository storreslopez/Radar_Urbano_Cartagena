/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.geo;

import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import java.time.*;
import java.util.*;

/** Componentes conexas por distancia y tipo, con preselección por latitud. */
public final class GeoCluster {
  private GeoCluster() {}

  /** Resumen de un conjunto de reportes conectados. */
  public record Zona(String tipo, Coordenada centro, int cantidad, int maxima, String barrio) {}

  public static List<Zona> agrupar(List<Incidente> datos, double metros, int minimo) {
    var mapa = new TreeMap<Double, Set<Incidente>>();
    for (var i : datos)
      if (i.d().estado().activo())
        mapa.computeIfAbsent(i.d().coord().lat(), k -> new LinkedHashSet<>()).add(i);
    var out = new ArrayList<Zona>();
    for (var inicio : datos) {
      if (!inicio.d().estado().activo() || !mapa.get(inicio.d().coord().lat()).remove(inicio))
        continue;
      var cola = new ArrayDeque<Incidente>();
      cola.add(inicio);
      int n = 0, max = 0;
      double lat = 0, lon = 0;
      while (!cola.isEmpty()) {
        var d = cola.remove().d();
        lat += d.coord().lat();
        lon += d.coord().lon();
        n++;
        max = Math.max(max, d.prioridad());
        var b = BoundingBox.de(d.coord(), metros);
        for (var vecinos : mapa.subMap(b.sur(), true, b.norte(), true).values())
          vecinos.removeIf(
              v -> {
                if (v.tipo().equals(inicio.tipo())
                    && b.contiene(v.d().coord())
                    && Haversine.metros(d.coord(), v.d().coord()) <= metros) {
                  cola.add(v);
                  return true;
                }
                return false;
              });
      }
      if (n >= minimo)
        out.add(
            new Zona(inicio.tipo(), new Coordenada(lat / n, lon / n), n, max, inicio.d().barrio()));
    }
    return out.stream().sorted(Comparator.comparingInt(Zona::maxima).reversed()).toList();
  }
}
