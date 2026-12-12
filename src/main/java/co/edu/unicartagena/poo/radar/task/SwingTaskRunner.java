/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.task;

import java.util.concurrent.*;
import java.util.function.Consumer;
import javax.swing.*;

/** Ejecuta fuera del EDT y notifica en el hilo de Swing. */
public final class SwingTaskRunner implements TaskRunner {
  private final Consumer<Throwable> error;
  private final Consumer<Boolean> busy;

  public SwingTaskRunner(Consumer<Throwable> e, Consumer<Boolean> b) {
    error = e;
    busy = b;
  }

  public <T> void run(Callable<T> job, Consumer<T> done) {
    var delay = new Timer(300, e -> busy.accept(true));
    delay.setRepeats(false);
    delay.start();
    new SwingWorker<T, Void>() {
      protected T doInBackground() throws Exception {
        return job.call();
      }

      protected void done() {
        delay.stop();
        busy.accept(false);
        try {
          done.accept(get());
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
          error.accept(e.getCause());
        }
      }
    }.execute();
  }
}
