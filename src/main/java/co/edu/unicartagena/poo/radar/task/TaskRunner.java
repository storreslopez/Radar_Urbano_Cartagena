/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Ejecuta operaciones externas y entrega el resultado a la vista. */
public interface TaskRunner {
  <T> void run(Callable<T> job, Consumer<T> done);
}
