/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.exception;

/** Fallo controlado de Persistence. */
public class PersistenceException extends AppException {
  public PersistenceException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
