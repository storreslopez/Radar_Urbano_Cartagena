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

/** Decodifica GGA y RMC con verificación XOR y control de fix. */
public record NmeaLocationProvider(NmeaSource fuente) implements LocationProvider {
  public List<Posicion> localizar() throws IOException {
    return fuente.leer().stream()
        .map(NmeaLocationProvider::parse)
        .flatMap(Optional::stream)
        .toList();
  }

  public static Optional<Posicion> parse(String s) {
    try {
      int fin = s.indexOf('*');
      if (!s.startsWith("$") || fin < 7 || fin != s.length() - 3) return Optional.empty();
      int xor = 0;
      for (int n = 1; n < fin; n++) xor ^= s.charAt(n);
      if (xor != Integer.parseInt(s.substring(fin + 1), 16)) return Optional.empty();
      String[] a = s.substring(1, fin).split(",", -1);
      if (!a[0].matches("G[PN](GGA|RMC)")) return Optional.empty();
      boolean g = a[0].endsWith("GGA");
      if (g ? Integer.parseInt(a[6]) <= 0 : !a[2].equals("A")) return Optional.empty();
      int k = g ? 2 : 3;
      Double m = g && !a[8].isBlank() ? Double.parseDouble(a[8]) * 5 : null;
      if (m != null && (!Double.isFinite(m) || m < 0)) return Optional.empty();
      return Optional.of(
          new Posicion(
              new Coordenada(grados(a[k], a[k + 1], "NS"), grados(a[k + 2], a[k + 3], "EW")),
              "GPS_NMEA",
              m));
    } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
      return Optional.empty();
    }
  }

  private static double grados(String v, String h, String hemis) {
    double n = Double.parseDouble(v);
    if (h.length() != 1 || !hemis.contains(h) || n < 0 || n % 100 >= 60)
      throw new IllegalArgumentException();
    return (hemis.startsWith(h) ? 1 : -1) * ((int) (n / 100) + n % 100 / 60);
  }
}
