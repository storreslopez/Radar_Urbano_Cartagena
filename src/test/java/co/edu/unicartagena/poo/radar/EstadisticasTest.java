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
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class EstadisticasTest {
  @Test
  void controlSql(@TempDir Path dir) throws Exception {
    var cfg = new AppConfig(dir);
    var p = new ConnectionProvider(dir.resolve("data/radar.db"));
    new MigrationRunner(p).iniciar();
    var tipos = new TipoIncidenciaRegistry();
    var r = new SqliteIncidenteRepository(p, tipos);
    var s = new IncidenteService(r, tipos, cfg, Clock.systemUTC());
    new Demo(s).generar();
    var info = new EstadisticasService(s).consultar(r.findAll());
    try (var c = p.abrir();
        var q =
            c.prepareStatement(
                "SELECT count(*),sum(prioridad_puntaje>=80) FROM incidente WHERE estado NOT IN"
                    + " ('RESUELTO','DESCARTADO')");
        var x = q.executeQuery()) {
      assertTrue(x.next());
      assertEquals(x.getLong(1), info.abiertos());
      assertEquals(x.getLong(2), info.criticos());
    }
    assertEquals(39, info.abiertos());
    assertEquals(23, info.puntos().values().stream().mapToLong(n -> n).sum());
    assertEquals(16, info.reincidencias().values().stream().mapToLong(n -> n).sum());
    assertEquals(r.contarPorBarrio(), info.barrios());
    assertEquals(r.serieMensual(), info.meses());
    assertTrue(info.zonas().size() >= 8);
    assertTrue(info.puntos().values().stream().mapToLong(n -> n).sum() < info.abiertos());
  }
}
