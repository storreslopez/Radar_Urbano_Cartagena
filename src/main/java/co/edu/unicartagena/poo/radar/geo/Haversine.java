/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.geo;

import static java.lang.Math.*;

import co.edu.unicartagena.poo.radar.domain.model.*;

/** Distancias sobre una esfera de radio terrestre medio. */
public final class Haversine {
  private Haversine() {}

  public static double metros(Coordenada a, Coordenada b) {
    double h =
        pow(sin(toRadians(b.lat() - a.lat()) / 2), 2)
            + cos(toRadians(a.lat()))
                * cos(toRadians(b.lat()))
                * pow(sin(toRadians(b.lon() - a.lon()) / 2), 2);
    return 12742017.6 * asin(sqrt(min(1, h)));
  }
}
