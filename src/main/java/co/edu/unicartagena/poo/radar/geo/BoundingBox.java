/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.geo;

import co.edu.unicartagena.poo.radar.domain.model.*;

/** Caja de preselección con margen para el redondeo de la escala terrestre. */
public record BoundingBox(double sur, double norte, double oeste, double este) {
  public boolean contiene(Coordenada c) {
    return c.lat() >= sur && c.lat() <= norte && c.lon() >= oeste && c.lon() <= este;
  }

  public static BoundingBox de(Coordenada c, double r) {
    double y = r * 1.002 / 111320,
        x = y / Math.cos(Math.toRadians(Math.min(90, Math.abs(c.lat()) + y)));
    boolean cruza = Math.abs(c.lon()) + x >= 180;
    return new BoundingBox(
        c.lat() - y, c.lat() + y, cruza ? -180 : c.lon() - x, cruza ? 180 : c.lon() + x);
  }
}
