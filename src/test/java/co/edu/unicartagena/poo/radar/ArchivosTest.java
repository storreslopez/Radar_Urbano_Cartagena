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
import co.edu.unicartagena.poo.radar.io.*;
import co.edu.unicartagena.poo.radar.io.AppConfig;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.repository.sqlite.*;
import co.edu.unicartagena.poo.radar.service.*;
import com.fasterxml.jackson.databind.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.zip.*;
import org.apache.commons.csv.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class ArchivosTest {
  @Test
  void intercambio(@TempDir Path dir) throws Exception {
    var cfg = new AppConfig(dir);
    var p = new ConnectionProvider(dir.resolve("data/radar.db"));
    new MigrationRunner(p).iniciar();
    var tipos = new TipoIncidenciaRegistry();
    var r = new SqliteIncidenteRepository(p, tipos);
    var s = new IncidenteService(r, tipos, cfg, Clock.systemUTC());
    new Demo(s).generar();
    var lista = r.findAll();
    var io = new Intercambio(s);
    var c = io.exportar(dir.resolve("r.csv"), "csv", lista);
    var g = io.exportar(dir.resolve("r.geojson"), "geojson", lista);
    var j = io.exportar(dir.resolve("r.json"), "json", lista);
    assertTrue(Files.readString(j).contains("historial"));
    assertTrue(Files.readString(c).startsWith("\ufeffuuid;"));
    var xy = new ObjectMapper().readTree(g.toFile()).at("/features/0/geometry/coordinates");
    assertEquals(lista.getFirst().d().coord().lon(), xy.get(0).asDouble());
    assertEquals(lista.getFirst().d().coord().lat(), xy.get(1).asDouble());
    assertTrue(io.validar(g, "geojson").stream().allMatch(f -> f.motivo().contains("duplicado")));
    var backups = new RespaldoService(p, dir.resolve("backups"));
    var zip = backups.crear();
    s.borrarDemo();
    Files.writeString(c, "incompleta;no\r\n", StandardOpenOption.APPEND);
    var csv = io.validar(c, "csv");
    assertEquals(51, csv.size());
    assertNull(csv.getLast().item());
    assertNotNull(csv.getFirst().item());
    assertFalse(csv.getFirst().valida());
    var filas = io.validar(g, "geojson");
    assertEquals(0, r.findAll().size());
    assertEquals(50, io.confirmar(filas, false));
    backups.restaurar(zip);
    assertEquals(50, r.findAll().size());
    assertTrue(r.findAll().getFirst().d().demo());
    try (var z = new ZipOutputStream(Files.newOutputStream(dir.resolve("bad.zip")))) {
      z.putNextEntry(new ZipEntry("../otro"));
      z.closeEntry();
    }
    assertThrows(IOException.class, () -> backups.restaurar(dir.resolve("bad.zip")));
    assertEquals(50, r.findAll().size());
  }
}
