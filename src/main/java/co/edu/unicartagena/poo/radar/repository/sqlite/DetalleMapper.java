/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.repository.sqlite;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.domain.rules.TipoIncidenciaRegistry.Tipo;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import java.sql.*;
import java.time.*;
import java.util.*;

/** Convierte una plantilla registrada a columnas SQL controladas por el programa. */
record DetalleMapper(Tipo tipo) {
  private String tabla() {
    return "detalle_" + tipo.clave().toLowerCase(Locale.ROOT);
  }

  void guardar(Connection c, Incidente i) throws SQLException {
    var args = new ArrayList<Object>();
    args.add(i.d().id());
    var cols = new StringBuilder("incidente_id");
    for (var f : tipo.campos()) {
      args.add(i.valor(f.clave()));
      cols.append(",").append(f.clave());
    }
    SqliteRepository.exec(
        c,
        "INSERT OR REPLACE INTO "
            + tabla()
            + "("
            + cols
            + ") VALUES(?"
            + ",?".repeat(args.size() - 1)
            + ")",
        args.toArray());
  }

  Incidente leer(Connection c, Datos d) throws SQLException {
    try (var s =
            SqliteRepository.stmt(c, "SELECT * FROM " + tabla() + " WHERE incidente_id=?", d.id());
        var rs = s.executeQuery()) {
      if (!rs.next()) throw new SQLException("Detalle ausente");
      var m = tipo.inicial();
      for (var k : m.keySet()) m.put(k, rs.getString(k));
      return tipo.fabrica().apply(d, m);
    }
  }
}
