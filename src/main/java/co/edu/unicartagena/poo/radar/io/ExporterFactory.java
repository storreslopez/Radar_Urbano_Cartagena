/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import java.util.*;

/** Selección ampliable de formatos de salida. */
public final class ExporterFactory {
  private final Map<String, Exporter> formatos = new LinkedHashMap<>();

  public void registrar(String nombre, Exporter e) {
    formatos.put(nombre, e);
  }

  public Exporter crear(String nombre) {
    return Objects.requireNonNull(formatos.get(nombre));
  }

  public Set<String> formatos() {
    return Set.copyOf(formatos.keySet());
  }
}
