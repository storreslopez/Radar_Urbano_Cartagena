/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

/** Posición geográfica WGS84 en grados. */
public record Coordenada(double lat, double lon) {
  public Coordenada {
    if (!Double.isFinite(lat) || !Double.isFinite(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180)
      throw new IllegalArgumentException("Coordenada no válida");
  }

  public String toString() {
    return String.format(java.util.Locale.ROOT, "%.6f, %.6f", lat, lon);
  }
}
