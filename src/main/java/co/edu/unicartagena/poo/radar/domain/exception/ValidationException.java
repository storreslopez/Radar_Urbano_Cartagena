/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.exception;

/** Error que la vista puede asociar al campo correspondiente. */
public final class ValidationException extends AppException {
  public final String campo;

  public ValidationException(String campo, String mensaje) {
    super(mensaje, null);
    this.campo = campo;
  }
}
