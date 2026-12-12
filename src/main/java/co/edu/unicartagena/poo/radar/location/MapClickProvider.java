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

/** Posición indicada explícitamente por el operador. */
public record MapClickProvider(Coordenada c) implements LocationProvider {
  public List<Posicion> localizar() {
    return List.of(new Posicion(c, "MAPA", null));
  }
}
