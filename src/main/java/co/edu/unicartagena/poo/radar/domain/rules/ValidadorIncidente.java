/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.rules;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import java.util.*;

/** Restricciones del formulario y de los importadores. */
public final class ValidadorIncidente {
  private ValidadorIncidente() {}

  public static void validar(Incidente i, TipoIncidenciaRegistry r) {
    var d = i.d();
    int n = d.titulo().strip().length();
    if (n < 3 || n > 120) throw new ValidationException("titulo", "Escriba de 3 a 120 caracteres.");
    if (d.descripcion().length() > 1000)
      throw new ValidationException("descripcion", "Máximo 1000 caracteres.");
    if (d.severidad() < 1 || d.severidad() > 5)
      throw new ValidationException("severidad", "Indique un nivel de 1 a 5.");
    if (d.coord() == null
        || d.precision() != null && (!Double.isFinite(d.precision()) || d.precision() < 0))
      throw new ValidationException("coord", "Revise la posición o su precisión.");
    if (!Set.of("GPX", "EXIF", "GPS_NMEA", "IP", "MAPA", "MANUAL").contains(d.fuente()))
      throw new ValidationException("fuente", "Fuente desconocida.");
    if (d.estado() == EstadoIncidente.EN_GESTION && d.area().isBlank())
      throw new ValidationException("area", "Asigne un área.");
    for (var c : r.tipo(i.tipo()).campos()) {
      String s = i.valor(c.clave());
      boolean ok;
      try {
        if (c.max() < 0) ok = List.of(c.opciones()).contains(s);
        else if (c.max() == 0) ok = s.equals("0") || s.equals("1");
        else {
          double x = c.clave().equals("volumen_m3") ? Double.parseDouble(s) : Integer.parseInt(s);
          ok = x >= 0 && x <= c.max();
        }
      } catch (NumberFormatException e) {
        ok = false;
      }
      if (!ok)
        throw new ValidationException(
            c.clave(),
            c.max() > 0 ? "Valor entre 0 y " + c.max() : "Seleccione una opción válida.");
    }
  }

  public static void cambio(Datos d, EstadoIncidente e, String nota, String area) {
    if (!d.estado().siguientes().contains(e))
      throw new TransicionInvalidaException("Cambio de estado no permitido.", null);
    if ((e == EstadoIncidente.DESCARTADO || d.estado() == EstadoIncidente.RESUELTO)
        && nota.isBlank()) throw new ValidationException("nota", "Escriba el motivo.");
    if (e == EstadoIncidente.EN_GESTION && area.isBlank())
      throw new ValidationException("area", "Seleccione el área responsable.");
  }
}
