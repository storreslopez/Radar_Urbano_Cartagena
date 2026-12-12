/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import co.edu.unicartagena.poo.radar.task.*;
import co.edu.unicartagena.poo.radar.ui.mapa.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import org.junit.jupiter.api.*;

class MapaPresenterTest {
  static class DirectTaskRunner implements TaskRunner {
    public <T> void run(Callable<T> j, Consumer<T> d) {
      try {
        d.accept(j.call());
      } catch (Exception e) {
        throw new AssertionError(e);
      }
    }
  }

  @Test
  void actualizaVista() {
    var r = new InMemoryIncidenteRepository();
    var llamadas = new ArrayList<String>();
    var v =
        (MapaPort)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {MapaPort.class},
                (p, m, a) -> {
                  llamadas.add(m.getName());
                  return null;
                });
    var presenter = new MapaPresenter(v, new DirectTaskRunner(), r);
    presenter.cargar(data -> presenter.filtrar(data, x -> true));
    assertEquals(List.of("setMarcadores"), llamadas);
  }
}
