/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.rules;

/** Extensión descubierta mediante los servicios de Java al arrancar la aplicación. */
public interface ProveedorTipo {
  TipoIncidenciaRegistry.Tipo definir();
}
