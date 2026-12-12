/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.util.*;

/** Ciclo de seguimiento y destinos permitidos. */
public enum EstadoIncidente {
  NUEVO,
  VERIFICADO,
  EN_GESTION,
  RESUELTO,
  DESCARTADO;

  public boolean activo() {
    return this != RESUELTO && this != DESCARTADO;
  }

  public List<EstadoIncidente> siguientes() {
    return switch (this) {
      case NUEVO -> List.of(VERIFICADO, DESCARTADO);
      case VERIFICADO -> List.of(EN_GESTION, DESCARTADO);
      case EN_GESTION -> List.of(RESUELTO, VERIFICADO);
      case RESUELTO -> List.of(EN_GESTION);
      case DESCARTADO -> List.of();
    };
  }

  public String toString() {
    return name().replace('_', ' ');
  }
}
