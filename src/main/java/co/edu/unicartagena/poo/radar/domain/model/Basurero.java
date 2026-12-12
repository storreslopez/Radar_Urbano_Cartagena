/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.util.*;

/** Registro especializado de residuos. */
public final class Basurero extends Incidente {
  public Basurero(Datos d, Map<String, String> m) {
    super("BASURERO", d, m);
  }

  public Incidente con(Datos d) {
    return new Basurero(d, detalle());
  }
}
