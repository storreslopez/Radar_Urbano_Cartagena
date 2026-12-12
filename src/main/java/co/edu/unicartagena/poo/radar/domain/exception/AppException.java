/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.exception;

/** Error del que se puede informar al operador. */
public class AppException extends RuntimeException {
  public AppException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }

  public String codigo() {
    return getClass().getSimpleName();
  }
}
