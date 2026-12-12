/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.util.*;

/** Registro especializado de inundación. */
public final class Inundacion extends Incidente {
  public Inundacion(Datos d, Map<String, String> m) {
    super("INUNDACION", d, m);
  }

  public Incidente con(Datos d) {
    return new Inundacion(d, detalle());
  }
}
