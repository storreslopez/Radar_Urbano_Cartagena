/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.util.*;

/** Registro especializado de daño en la vía. */
public final class DanioVial extends Incidente {
  public DanioVial(Datos d, Map<String, String> m) {
    super("DANIO_VIAL", d, m);
  }

  public Incidente con(Datos d) {
    return new DanioVial(d, detalle());
  }
}
