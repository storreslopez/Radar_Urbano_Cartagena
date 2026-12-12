/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.apache.commons.csv.*;

/** Intercambio validado en dos fases. Los detalles ausentes requieren entrada explícita. */
public final class Intercambio {
  private final IncidenteService s;
  private final AppConfig cfg;
  private final ObjectMapper json =
      new ObjectMapper()
          .registerModule(new JavaTimeModule())
          .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
  private final ExporterFactory salidas = new ExporterFactory();
  private final Map<String, Importer> entradas = new HashMap<>();
  private static final String[] columnas =
      "uuid;tipo;titulo;estado;prioridad_nivel;prioridad_puntaje;severidad;lat;lon;precision_m;fuente_ubicacion;barrio;referencia;area;creado_en;actualizado_en;resuelto_en;descripcion"
          .split(";");

  public Intercambio(IncidenteService service) {
    s = service;
    cfg = s.cfg();
    salidas.registrar("csv", this::csv);
    salidas.registrar("geojson", (w, l) -> formatoJson(w, l, true));
    salidas.registrar("json", (w, l) -> formatoJson(w, l, false));
    entradas.put("csv", this::desdeCsv);
    entradas.put("geojson", this::desdeGeo);
  }

  /** Resultado de validar una línea o una entidad. */
  public record Fila(long numero, Incidente item, String motivo) {
    public boolean valida() {
      return item != null && motivo.isBlank();
    }
  }

  private CSVFormat dialecto() {
    return CSVFormat.RFC4180.builder().setDelimiter(cfg.get("separador").charAt(0)).get();
  }

  public static String seguro(String s) {
    return s != null && s.matches("(?s)^[=+@\\-\\t\\r].*") ? "'" + s : s;
  }

  private void csv(Writer out, List<Incidente> lista) throws IOException {
    if (Boolean.parseBoolean(cfg.get("bom"))) out.write('\ufeff');
    var csv = new CSVPrinter(out, dialecto());
    csv.printRecord((Object[]) columnas);
    for (var i : lista) {
      var d = i.d();
      csv.printRecord(
          d.uuid(),
          i.tipo(),
          seguro(d.titulo()),
          d.estado().name(),
          d.nivel(),
          d.prioridad(),
          d.severidad(),
          d.coord().lat(),
          d.coord().lon(),
          d.precision(),
          d.fuente(),
          seguro(d.barrio()),
          seguro(d.referencia()),
          seguro(d.area()),
          d.creado(),
          d.actualizado(),
          d.resuelto(),
          seguro(d.descripcion()));
    }
    csv.flush();
  }

  private void formatoJson(Writer out, List<Incidente> lista, boolean geo) throws IOException {
    var root =
        json.createObjectNode().put("autores", "Santiago Torres, Estiben Yesid, Jeishler Yepes");
    if (geo) root.put("type", "FeatureCollection");
    var elementos = root.putArray(geo ? "features" : "incidentes");
    for (var i : lista) {
      var d = i.d();
      var o = elementos.addObject();
      if (geo) {
        o.put("type", "Feature");
        o.putObject("geometry")
            .put("type", "Point")
            .putArray("coordinates")
            .add(d.coord().lon())
            .add(d.coord().lat());
        var p = o.putObject("properties");
        p.put("uuid", d.uuid())
            .put("tipo", i.tipo())
            .put("titulo", d.titulo())
            .put("estado", d.estado().name())
            .put("prioridad", d.prioridad())
            .put("severidad", d.severidad())
            .put("barrio", d.barrio())
            .put("fuente_ubicacion", d.fuente())
            .put("creado_en", d.creado().toString())
            .put("area", d.area())
            .put("actualizado_en", d.actualizado().toString())
            .put("resuelto_en", Objects.toString(d.resuelto(), ""))
            .put("referencia", d.referencia())
            .put("descripcion", d.descripcion())
            .put("precision_m", Objects.toString(d.precision(), ""));
        i.detalle().forEach(p::put);
      } else {
        o.put("tipo", i.tipo());
        o.set("datos", json.valueToTree(d));
        o.set("detalle", json.valueToTree(i.detalle()));
        o.set("historial", json.valueToTree(s.repo().historial(d.id())));
      }
    }
    json.writerWithDefaultPrettyPrinter().writeValue(out, root);
  }

  public Path exportar(Path archivo, String formato, List<Incidente> lista) throws IOException {
    var tmp = Files.createTempFile(archivo.toAbsolutePath().getParent(), "ruc", ".part");
    try {
      try (var out = Files.newBufferedWriter(tmp)) {
        salidas.crear(formato).escribir(out, lista);
      }
      return Files.move(tmp, archivo, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }

  public List<Fila> validar(Path p, String formato) throws IOException {
    if (Files.size(p) > 10000000) throw new IOException("Límite de importación de 10 MB.");
    var filas = entradas.get(formato).leer(p);
    var vistos = new HashSet<String>();
    var out = new ArrayList<Fila>();
    for (var f : filas) {
      if (f.item() != null) {
        var uuid = f.item().d().uuid();
        if (!vistos.add(uuid) || s.repo().findByUuid(uuid).isPresent()) {
          out.add(new Fila(f.numero(), null, "UUID duplicado"));
          continue;
        }
      }
      out.add(f);
    }
    return out;
  }

  private List<Fila> desdeCsv(Path p) throws IOException {
    var out = new ArrayList<Fila>();
    try (var parser =
        CSVParser.parse(
            Files.readString(p).replaceFirst("^\ufeff", ""),
            dialecto().builder().setHeader().setSkipHeaderRecord(true).get())) {
      for (var r : parser) {
        if (out.size() >= 10000) throw new IOException("Máximo 10 000 registros.");
        out.add(
            r.isConsistent()
                ? fila(parser.getCurrentLineNumber(), r.toMap(), "CSV")
                : new Fila(parser.getCurrentLineNumber(), null, "Cantidad de campos incorrecta"));
      }
    }
    return out;
  }

  private List<Fila> desdeGeo(Path p) throws IOException {
    var root = json.readTree(p.toFile());
    if (!"FeatureCollection".equals(root.path("type").asText())
        || !root.path("features").isArray()
        || root.path("features").size() > 10000)
      throw new IOException("Se requiere una colección de hasta 10 000 puntos.");
    var out = new ArrayList<Fila>();
    for (var obj : root.get("features")) {
      int n = out.size() + 1;
      var g = obj.path("geometry");
      var xy = g.path("coordinates");
      if (!g.path("type").asText().equals("Point")
          || !xy.path(0).isNumber()
          || !xy.path(1).isNumber()) {
        out.add(new Fila(n, null, "Geometría inválida"));
        continue;
      }
      var m = new HashMap<String, String>();
      obj.path("properties").properties().forEach(e -> m.put(e.getKey(), e.getValue().asText()));
      m.put("lat", xy.get(1).asText());
      m.put("lon", xy.get(0).asText());
      out.add(fila(n, m, "GeoJSON"));
    }
    return out;
  }

  private Fila fila(long n, Map<String, String> m, String origen) {
    try {
      var tipo = s.tipos().tipo(m.get("tipo"));
      var c = new Coordenada(Double.parseDouble(m.get("lat")), Double.parseDouble(m.get("lon")));
      var inicio = Instant.parse(m.getOrDefault("creado_en", Instant.now().toString()));
      String fin = m.getOrDefault("resuelto_en", "");
      var estado = EstadoIncidente.valueOf(m.getOrDefault("estado", "NUEVO"));
      String precision = m.getOrDefault("precision_m", "");
      var d =
          new Datos(
              0,
              UUID.fromString(m.get("uuid")).toString(),
              m.getOrDefault("titulo", ""),
              m.getOrDefault("descripcion", ""),
              c,
              precision.isBlank() ? null : Double.valueOf(precision),
              m.getOrDefault("fuente_ubicacion", "MANUAL"),
              m.getOrDefault("barrio", ""),
              m.getOrDefault("referencia", ""),
              Integer.parseInt(m.get("severidad")),
              estado,
              m.getOrDefault("area", ""),
              0,
              "",
              inicio,
              Instant.parse(m.getOrDefault("actualizado_en", inicio.toString())),
              fin.isBlank() ? null : Instant.parse(fin),
              false,
              origen);
      if (!d.area().isBlank() && !s.repo().areas().contains(d.area()))
        return new Fila(n, null, "Área desconocida");
      if ((estado == EstadoIncidente.RESUELTO) != (d.resuelto() != null))
        return new Fila(n, null, "Revise fecha de resolución");
      var detalle = tipo.inicial();
      boolean falta = false;
      for (String k : detalle.keySet()) {
        if (m.containsKey(k)) detalle.put(k, m.get(k));
        else falta = true;
      }
      var i = tipo.fabrica().apply(d, detalle);
      ValidadorIncidente.validar(i, s.tipos());
      return new Fila(n, i, falta ? "Complete los campos del tipo" : "");
    } catch (RuntimeException e) {
      return new Fila(
          n,
          null,
          e instanceof ValidationException
              ? e.getMessage()
              : "Revise UUID, tipo, fechas, coordenadas y severidad");
    }
  }

  public int confirmar(List<Fila> filas, boolean fuera) {
    return s.repo()
        .transaccion(
            () -> {
              int n = 0;
              for (var f : filas)
                if (f.valida()) {
                  s.guardar(f.item(), fuera);
                  n++;
                }
              return n;
            });
  }
}
