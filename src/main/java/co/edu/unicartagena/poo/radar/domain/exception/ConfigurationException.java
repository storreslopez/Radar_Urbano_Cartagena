/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.exception;

/** Fallo controlado de Configuration. */
public class ConfigurationException extends AppException {
  public ConfigurationException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
