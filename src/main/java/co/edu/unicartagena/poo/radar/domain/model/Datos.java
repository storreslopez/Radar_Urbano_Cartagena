/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.time.*;
import java.util.*;

/** Información común de un reporte. Las modificaciones generan copias. */
public record Datos(
    long id,
    String uuid,
    String titulo,
    String descripcion,
    Coordenada coord,
    Double precision,
    String fuente,
    String barrio,
    String referencia,
    int severidad,
    EstadoIncidente estado,
    String area,
    int prioridad,
    String foto,
    Instant creado,
    Instant actualizado,
    Instant resuelto,
    boolean demo,
    String origen) {
  public Datos con(
      long clave, int puntos, EstadoIncidente destino, String asignada, Instant fecha) {
    return new Datos(
        clave,
        uuid,
        titulo,
        descripcion,
        coord,
        precision,
        fuente,
        barrio,
        referencia,
        severidad,
        destino,
        asignada,
        puntos,
        foto,
        creado,
        fecha,
        destino == EstadoIncidente.RESUELTO ? (resuelto == null ? fecha : resuelto) : null,
        demo,
        origen);
  }

  public NivelPrioridad nivel() {
    return NivelPrioridad.de(prioridad);
  }
}
