/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.repository.sqlite;

import java.nio.file.Path;
import java.sql.*;

/** Abre conexiones cortas con restricciones referenciales y escritura WAL. */
public record ConnectionProvider(Path archivo) {
  public Connection abrir() throws SQLException {
    var c = DriverManager.getConnection("jdbc:sqlite:" + archivo);
    try {
      for (String p :
          new String[] {
            "foreign_keys=ON", "busy_timeout=5000", "journal_mode=WAL", "synchronous=NORMAL"
          })
        try (var s = c.prepareStatement("PRAGMA " + p)) {
          s.execute();
        }
      return c;
    } catch (SQLException e) {
      c.close();
      throw e;
    }
  }
}
