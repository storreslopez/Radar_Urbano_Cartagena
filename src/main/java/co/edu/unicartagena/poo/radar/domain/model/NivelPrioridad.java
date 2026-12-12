/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

/** Clasificación del puntaje de atención. */
public enum NivelPrioridad {
  BAJA,
  MEDIA,
  ALTA,
  CRITICA;

  public static NivelPrioridad de(int n) {
    return n < 35 ? BAJA : n < 60 ? MEDIA : n < 80 ? ALTA : CRITICA;
  }
}
