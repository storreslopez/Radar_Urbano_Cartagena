/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import java.nio.file.Path;

/** Respaldo y restitución del conjunto de datos. */
public interface Respaldos {
  Path crear() throws Exception;

  void restaurar(Path archivo) throws Exception;
}
