/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.exception;

/** Fallo controlado de TransicionInvalida. */
public class TransicionInvalidaException extends AppException {
  public TransicionInvalidaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
