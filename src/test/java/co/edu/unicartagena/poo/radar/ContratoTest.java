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
import co.edu.unicartagena.poo.radar.io.AppConfig;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.repository.sqlite.*;
import co.edu.unicartagena.poo.radar.service.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class ContratoTest {
  @TempDir Path dir;

  @Test
  void servicios() throws Exception {
    var cfg = new AppConfig(dir);
    var r = new TipoIncidenciaRegistry();
    var p = new ConnectionProvider(dir.resolve("data/radar.db"));
    var migrar = new MigrationRunner(p);
    migrar.iniciar();
    migrar.iniciar();
    var sqlite = new SqliteIncidenteRepository(p, r);
    assertEquals(5, sqlite.entidades().size());
    sqlite.actualizarEntidades(Map.of("Aseo", "Ejemplo ficticio"));
    assertEquals("Ejemplo ficticio", sqlite.entidades().get("Aseo"));
    for (IncidenteRepository repo :
        List.<IncidenteRepository>of(sqlite, new InMemoryIncidenteRepository())) {
      var s = new IncidenteService(repo, r, cfg, Clock.systemUTC());
      new Demo(s).generar();
      assertEquals(50, repo.findAll().size());
      assertEquals(3, repo.contarPorTipo().size());
      assertEquals(5, repo.contarPorEstado().size());
      assertEquals(8, repo.contarPorBarrio().size());
      assertFalse(repo.serieMensual().isEmpty());
      for (var i : repo.findAll()) {
        ValidadorIncidente.validar(i, r);
        assertEquals(i.tipo(), repo.findByUuid(i.d().uuid()).orElseThrow().tipo());
      }
      var i = repo.findById(1).orElseThrow();
      assertEquals(2, s.cerca(i).size());
      s.guardar(i, false);
      assertThrows(
          TransicionInvalidaException.class, () -> s.cambiar(1, EstadoIncidente.RESUELTO, "", ""));
      assertThrows(
          ValidationException.class, () -> s.cambiar(1, EstadoIncidente.DESCARTADO, "", ""));
      s.cambiar(1, EstadoIncidente.VERIFICADO, "", "");
      assertThrows(
          ValidationException.class, () -> s.cambiar(1, EstadoIncidente.EN_GESTION, "", ""));
      s.cambiar(1, EstadoIncidente.EN_GESTION, "", "Aseo");
      assertNotNull(s.cambiar(1, EstadoIncidente.RESUELTO, "", "Aseo").d().resuelto());
      assertNull(s.cambiar(1, EstadoIncidente.EN_GESTION, "nuevo", "Aseo").d().resuelto());
      assertEquals(5, repo.historial(1).size());
      if (repo == sqlite) {
        assertThrows(
            IllegalStateException.class,
            () ->
                repo.transaccion(
                    () -> {
                      repo.deleteById(1);
                      throw new IllegalStateException();
                    }));
        assertEquals(5, repo.historial(1).size());
      }
      s.borrarDemo();
      assertTrue(repo.findAll().isEmpty());
    }
  }

  @Test
  void geo() {
    assertEquals(100, Haversine.metros(new Coordenada(10, -75), new Coordenada(10.0009, -75)), 1);
    assertThrows(IllegalArgumentException.class, () -> new Coordenada(Double.NaN, 0));
    assertEquals(NivelPrioridad.CRITICA, NivelPrioridad.de(80));
  }
}
