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
  void actualizaVista(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
    var r = new InMemoryIncidenteRepository();
    var llamadas = new ArrayList<String>();
    var clic = new java.util.concurrent.atomic.AtomicReference<Consumer<Incidente>>();
    var datos = new java.util.concurrent.atomic.AtomicReference<List<Incidente>>();
    var caso = new java.util.concurrent.atomic.AtomicReference<Incidente>();
    new Demo(
            new IncidenteService(
                r,
                new TipoIncidenciaRegistry(),
                new co.edu.unicartagena.poo.radar.io.AppConfig(dir),
                Clock.systemUTC()))
        .generar();
    var v =
        (MapaPort)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {MapaPort.class},
                (p, m, a) -> {
                  llamadas.add(m.getName());
                  if (m.getName().equals("alSeleccionar")) clic.set((Consumer<Incidente>) a[0]);
                  return null;
                });
    var presenter = new MapaPresenter(v, new DirectTaskRunner(), r);
    presenter.observar(datos::set, caso::set);
    presenter.cargar(
        data ->
            presenter.filtrar(data, new MapaPresenter.Filtro("", null, null, null, Instant.EPOCH)));
    assertEquals(List.of("alSeleccionar", "setMarcadores"), llamadas);
    assertEquals(44, datos.get().size());
    var i = datos.get().getFirst();
    clic.get().accept(i);
    assertSame(i, caso.get());
    presenter.filtrar(
        r.findAll(),
        new MapaPresenter.Filtro(
            i.d().titulo().toUpperCase(Locale.ROOT),
            i.tipo(),
            i.d().estado(),
            i.d().nivel(),
            Instant.EPOCH));
    assertTrue(datos.get().contains(i));
    presenter.filtrar(
        r.findAll(),
        new MapaPresenter.Filtro("", null, EstadoIncidente.DESCARTADO, null, Instant.EPOCH));
    assertEquals(6, datos.get().size());
    presenter.filtrar(r.findAll(), new MapaPresenter.Filtro("", null, null, null, Instant.MAX));
    assertTrue(datos.get().isEmpty());
  }
}
