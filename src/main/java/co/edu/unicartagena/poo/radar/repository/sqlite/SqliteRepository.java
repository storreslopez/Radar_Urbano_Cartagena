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
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.function.*;

/** Método plantilla para cierre, confirmación y reversión JDBC. */
public abstract class SqliteRepository {
  protected final ConnectionProvider provider;
  private final ThreadLocal<Connection> actual = new ThreadLocal<>();

  protected SqliteRepository(ConnectionProvider p) {
    provider = p;
  }

  @FunctionalInterface
  protected interface Trabajo<T> {
    T aplicar(Connection c) throws SQLException;
  }

  protected <T> T operar(Trabajo<T> trabajo) {
    try {
      if (actual.get() != null) return trabajo.aplicar(actual.get());
      try (var c = provider.abrir()) {
        c.setAutoCommit(false);
        actual.set(c);
        try {
          var v = trabajo.aplicar(c);
          c.commit();
          return v;
        } catch (RuntimeException | SQLException e) {
          c.rollback();
          throw e;
        } finally {
          actual.remove();
        }
      }
    } catch (SQLException e) {
      throw new PersistenceException("No se pudo completar la operación en la base local.", e);
    }
  }

  protected static PreparedStatement stmt(Connection c, String sql, Object... args)
      throws SQLException {
    var s = c.prepareStatement(sql);
    int n = 0;
    for (Object o : args) s.setObject(++n, o);
    return s;
  }

  protected static void exec(Connection c, String sql, Object... args) throws SQLException {
    try (var s = stmt(c, sql, args)) {
      s.executeUpdate();
    }
  }

  protected static long valor(Connection c, String sql, Object... args) throws SQLException {
    try (var s = stmt(c, sql, args);
        var rs = s.executeQuery()) {
      return rs.next() ? rs.getLong(1) : 0;
    }
  }

  public <T> T transaccion(Supplier<T> s) {
    return operar(c -> s.get());
  }
}
