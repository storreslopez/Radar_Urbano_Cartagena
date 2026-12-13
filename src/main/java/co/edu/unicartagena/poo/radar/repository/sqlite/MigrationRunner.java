/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.repository.sqlite;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import java.io.*;
import java.nio.charset.*;
import java.sql.*;
import java.time.*;
import java.util.*;

/** Aplica scripts versionados y siembra catálogos una sola vez. */
public final class MigrationRunner extends SqliteRepository {
  public MigrationRunner(ConnectionProvider p) {
    super(p);
  }

  private String leer(String path) {
    try (var in = getClass().getResourceAsStream("/" + path)) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new ConfigurationException("Recurso incompleto", e);
    }
  }

  /** Reconoce scripts consecutivos sin modificar la lista de migraciones iniciales. */
  static List<String> scripts() {
    var archivos = new ArrayList<>(List.of("V001__esquema_inicial.sql", "V002__origen.sql"));
    for (int n = 3; ; n++) {
      String nombre = String.format(Locale.ROOT, "V%03d__extension.sql", n);
      if (MigrationRunner.class.getResource("/db/migrations/" + nombre) == null) return archivos;
      archivos.add(nombre);
    }
  }

  public void iniciar() {
    operar(
        c -> {
          exec(
              c,
              "CREATE TABLE IF NOT EXISTS esquema_version(version INTEGER PRIMARY KEY, aplicada_en"
                  + " TEXT NOT NULL)");
          int v = 0;
          var scripts = scripts();
          if (valor(c, "SELECT coalesce(max(version),0) FROM esquema_version") > scripts.size())
            throw new SQLException(
                "Se necesita una versión más reciente o la extensión instalada en esta base.");
          for (String archivo : scripts) {
            v++;
            if (valor(c, "SELECT count(*) FROM esquema_version WHERE version=?", v) > 0) continue;
            for (String sql :
                leer("db/migrations/" + archivo).replaceAll("(?m)--.*$", "").split(";"))
              if (!sql.isBlank()) exec(c, sql);
            if (v == 1) {
              for (var fila : leer("data/barrios.csv").lines().skip(1).toList())
                exec(c, "INSERT OR IGNORE INTO barrio(nombre) VALUES(?)", fila.split(";")[0]);
              for (var fila : leer("data/areas.csv").lines().skip(1).toList())
                exec(
                    c,
                    "INSERT OR IGNORE INTO area_responsable(clave,nombre,entidad_sugerida)"
                        + " VALUES(?,?,?)",
                    (Object[]) fila.split(";"));
            }
            exec(c, "INSERT INTO esquema_version VALUES(?,?)", v, Instant.now().toString());
          }
          return null;
        });
  }
}
