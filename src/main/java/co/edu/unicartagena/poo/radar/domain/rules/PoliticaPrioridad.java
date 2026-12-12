/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.rules;

import co.edu.unicartagena.poo.radar.domain.model.Incidente;

/** Evalúa el riesgo adicional propio de una categoría. */
@FunctionalInterface
public interface PoliticaPrioridad {
  boolean urgente(Incidente i);

  default int calcular(
      Incidente i, long dias, int cercanos, int peso, int edad, int recurrencia, int bono) {
    return (int)
        Math.clamp(
            (long) i.d().severidad() * peso
                + Math.min(edad, Math.max(0, dias))
                + Math.min(15L, (long) cercanos * recurrencia)
                + (urgente(i) ? bono : 0),
            0,
            100);
  }
}
