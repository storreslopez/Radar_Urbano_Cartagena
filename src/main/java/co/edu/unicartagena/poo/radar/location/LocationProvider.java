/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;

import co.edu.unicartagena.poo.radar.domain.model.Coordenada;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Fuente de alternativas de posición para confirmación del operador. */
@FunctionalInterface
public interface LocationProvider {
  List<Posicion> localizar() throws Exception;

  /** Estimación de precisión opcional en metros. */
  record Posicion(Coordenada coord, String fuente, Double metros) {
    public String toString() {
      return fuente
          + "   "
          + coord
          + "   "
          + (metros == null ? "± —" : String.format(Locale.ROOT, "± %.1f m", metros));
    }
  }
}
