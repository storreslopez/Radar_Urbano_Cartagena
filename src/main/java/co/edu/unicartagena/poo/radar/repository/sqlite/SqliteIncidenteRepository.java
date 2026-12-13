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

/** Persistencia relacional con detalle por especialidad e historial atómico. */
public final class SqliteIncidenteRepository extends SqliteRepository
    implements IncidenteRepository {
  private final Map<String, DetalleMapper> detalles = new HashMap<>();

  public SqliteIncidenteRepository(ConnectionProvider p, TipoIncidenciaRegistry r) {
    super(p);
    for (var k : r.claves()) detalles.put(k, new DetalleMapper(r.tipo(k)));
  }

  private static final String COLUMNAS =
      "uuid,tipo,titulo,descripcion,lat,lon,precision_m,fuente_ubicacion,barrio_id,referencia,severidad,estado,area_id,prioridad_puntaje,foto_ruta,es_demo,creado_en,actualizado_en,resuelto_en,origen";

  public Incidente save(Incidente i, CambioEstado cambio) {
    return operar(
        c -> {
          Datos d = i.d();
          if (!d.barrio().isBlank())
            exec(c, "INSERT OR IGNORE INTO barrio(nombre) VALUES(?)", d.barrio());
          Long b =
              d.barrio().isBlank()
                  ? null
                  : valor(c, "SELECT id FROM barrio WHERE nombre=?", d.barrio());
          Long a =
              d.area().isBlank()
                  ? null
                  : valor(c, "SELECT id FROM area_responsable WHERE nombre=?", d.area());
          Object[] datos = {
            d.uuid(),
            i.tipo(),
            d.titulo(),
            d.descripcion(),
            d.coord().lat(),
            d.coord().lon(),
            d.precision(),
            d.fuente(),
            b,
            d.referencia(),
            d.severidad(),
            d.estado().name(),
            a,
            d.prioridad(),
            d.foto(),
            d.demo() ? 1 : 0,
            d.creado().toString(),
            d.actualizado().toString(),
            Objects.toString(d.resuelto(), null),
            d.origen()
          };
          long id = d.id();
          if (id == 0) {
            exec(
                c,
                "INSERT INTO incidente("
                    + COLUMNAS
                    + ") VALUES(?"
                    + ",?".repeat(datos.length - 1)
                    + ")",
                datos);
            id = valor(c, "SELECT last_insert_rowid()");
          } else {
            Object[] params = Arrays.copyOf(datos, datos.length + 2);
            params[datos.length] = id;
            params[datos.length + 1] = d.uuid();
            try (var s =
                stmt(
                    c,
                    "UPDATE incidente SET "
                        + COLUMNAS.replace(",", "=?,")
                        + "=? WHERE id=? AND uuid=?",
                    params)) {
              if (s.executeUpdate() != 1) throw new SQLException("Reporte inexistente");
            }
          }
          var saved = i.con(d.con(id, d.prioridad(), d.estado(), d.area(), d.actualizado()));
          detalles.get(i.tipo()).guardar(c, saved);
          if (cambio != null)
            exec(
                c,
                "INSERT INTO"
                    + " historial_estado(incidente_id,estado_anterior,estado_nuevo,nota,cambiado_en)"
                    + " VALUES(?,?,?,?,?)",
                id,
                cambio.anterior() == null ? null : cambio.anterior().name(),
                cambio.nuevo().name(),
                cambio.nota(),
                cambio.fecha().toString());
          return saved;
        });
  }

  public void deleteById(long id) {
    operar(
        c -> {
          exec(c, "DELETE FROM incidente WHERE id=?", id);
          return null;
        });
  }

  public List<Incidente> findAll() {
    return consulta("1=1");
  }

  public Optional<Incidente> findById(long id) {
    return consulta("i.id=?", id).stream().findFirst();
  }

  public Optional<Incidente> findByUuid(String uuid) {
    return consulta("i.uuid=?", uuid).stream().findFirst();
  }

  public List<Incidente> findEnCaja(BoundingBox b) {
    return consulta(
        "i.lat BETWEEN ? AND ? AND i.lon BETWEEN ? AND ?", b.sur(), b.norte(), b.oeste(), b.este());
  }

  private List<Incidente> consulta(String filtro, Object... params) {
    return operar(
        c -> {
          try (var s =
                  stmt(
                      c,
                      "SELECT i.*,coalesce(b.nombre,'') barrio,coalesce(a.nombre,'') area FROM"
                          + " incidente i LEFT JOIN barrio b ON b.id=i.barrio_id LEFT JOIN"
                          + " area_responsable a ON a.id=i.area_id WHERE "
                          + filtro
                          + " ORDER BY i.prioridad_puntaje DESC,i.id DESC",
                      params);
              var r = s.executeQuery()) {
            var out = new ArrayList<Incidente>();
            while (r.next()) {
              Datos d =
                  new Datos(
                      r.getLong("id"),
                      r.getString("uuid"),
                      r.getString("titulo"),
                      r.getString("descripcion"),
                      new Coordenada(r.getDouble("lat"), r.getDouble("lon")),
                      r.getObject("precision_m") == null ? null : r.getDouble("precision_m"),
                      r.getString("fuente_ubicacion"),
                      r.getString("barrio"),
                      r.getString("referencia"),
                      r.getInt("severidad"),
                      EstadoIncidente.valueOf(r.getString("estado")),
                      r.getString("area"),
                      r.getInt("prioridad_puntaje"),
                      r.getString("foto_ruta"),
                      Instant.parse(r.getString("creado_en")),
                      Instant.parse(r.getString("actualizado_en")),
                      r.getString("resuelto_en") == null
                          ? null
                          : Instant.parse(r.getString("resuelto_en")),
                      r.getBoolean("es_demo"),
                      r.getString("origen"));
              out.add(detalles.get(r.getString("tipo")).leer(c, d));
            }
            return List.copyOf(out);
          }
        });
  }

  public List<CambioEstado> historial(long id) {
    return operar(
        c -> {
          try (var s =
                  stmt(
                      c,
                      "SELECT estado_anterior,estado_nuevo,nota,cambiado_en FROM historial_estado"
                          + " WHERE incidente_id=? ORDER BY id",
                      id);
              var r = s.executeQuery()) {
            var out = new ArrayList<CambioEstado>();
            while (r.next())
              out.add(
                  new CambioEstado(
                      r.getString(1) == null ? null : EstadoIncidente.valueOf(r.getString(1)),
                      EstadoIncidente.valueOf(r.getString(2)),
                      r.getString(3),
                      Instant.parse(r.getString(4))));
            return List.copyOf(out);
          }
        });
  }

  private List<String> nombres(String tabla) {
    return operar(
        c -> {
          try (var s = stmt(c, "SELECT nombre FROM " + tabla + " ORDER BY nombre");
              var r = s.executeQuery()) {
            var l = new ArrayList<String>();
            while (r.next()) l.add(r.getString(1));
            return List.copyOf(l);
          }
        });
  }

  public List<String> barrios() {
    return nombres("barrio");
  }

  @Override
  public Map<String, String> entidades() {
    return operar(
        c -> {
          var datos = new LinkedHashMap<String, String>();
          try (var s =
                  stmt(
                      c,
                      "SELECT nombre,coalesce(entidad_sugerida,'') FROM area_responsable ORDER BY"
                          + " nombre");
              var r = s.executeQuery()) {
            while (r.next()) datos.put(r.getString(1), r.getString(2));
          }
          return Collections.unmodifiableMap(datos);
        });
  }

  @Override
  public void actualizarEntidades(Map<String, String> cambios) {
    operar(
        c -> {
          for (var dato : cambios.entrySet())
            exec(
                c,
                "UPDATE area_responsable SET entidad_sugerida=? WHERE nombre=?",
                dato.getValue(),
                dato.getKey());
          return true;
        });
  }

  public List<String> areas() {
    return nombres("area_responsable");
  }
}
