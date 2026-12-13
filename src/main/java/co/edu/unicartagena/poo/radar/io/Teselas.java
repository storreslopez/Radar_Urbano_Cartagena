/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Caché limitada para peticiones interactivas de teselas visibles. */
public final class Teselas {
  private final AppConfig c;
  private final Path dir;
  private final Transporte transporte;
  private final java.util.concurrent.Semaphore cupos = new java.util.concurrent.Semaphore(3, true);

  /** Adaptador de red sustituible para probar la caché sin consultar servidores públicos. */
  @FunctionalInterface
  public interface Transporte {
    Respuesta pedir(HttpRequest solicitud) throws IOException, InterruptedException;
  }

  /** Estado HTTP y contenido binario de la tesela. */
  public record Respuesta(int estado, byte[] datos) {}

  private static Transporte cliente() {
    var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    return req -> {
      var r = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
      return new Respuesta(r.statusCode(), r.body());
    };
  }

  public Teselas(AppConfig cfg) {
    this(cfg, cliente());
  }

  public Teselas(AppConfig cfg, Transporte transporte) {
    this.transporte = transporte;
    c = cfg;
    dir = c.home.resolve("data/cache/teselas");
  }

  public String agente() {
    String contacto = c.get("contacto").strip();
    return "RadarUrbanoCartagena/1.0" + (contacto.isBlank() ? "" : " (" + contacto + ")");
  }

  /** Imagen y procedencia para la barra de estado. */
  public record Imagen(BufferedImage img, boolean red) {}

  public Imagen leer(String key) {
    var servidor = c.get("teselas");
    var p = dir.resolve(Integer.toHexString(servidor.hashCode()) + "-" + key + ".png");
    try {
      boolean existe = Files.isRegularFile(p);
      if (Boolean.parseBoolean(c.get("mapaEnLinea"))
          && (!existe
              || Files.getLastModifiedTime(p).toMillis()
                  < System.currentTimeMillis() - 604800000L)) {
        String[] xyz = key.split("-");
        String url = servidor.replace("{z}", xyz[0]).replace("{x}", xyz[1]).replace("{y}", xyz[2]);
        if (!url.startsWith("https://")) throw new IOException();
        var req =
            HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(6))
                .header("User-Agent", agente());
        if (existe)
          req.header(
              "If-Modified-Since",
              java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME.format(
                  Files.getLastModifiedTime(p).toInstant().atZone(ZoneOffset.UTC)));
        Respuesta res;
        cupos.acquire();
        try {
          res = transporte.pedir(req.build());
        } finally {
          cupos.release();
        }
        if (res.estado() == 304)
          Files.setLastModifiedTime(p, java.nio.file.attribute.FileTime.from(Instant.now()));
        if (res.estado() >= 400)
          org.slf4j.LoggerFactory.getLogger(Teselas.class)
              .debug("Mapa no disponible, HTTP {}", res.estado());
        if (res.estado() == 200 && res.datos().length < 2000000) {
          var img = ImageIO.read(new ByteArrayInputStream(res.datos()));
          if (img != null) {
            Files.write(p, res.datos());
            limpiar((long) c.num("cache") * 1048576);
            return new Imagen(img, true);
          }
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      org.slf4j.LoggerFactory.getLogger(Teselas.class)
          .debug("Tesela no disponible: {}", e.getClass().getSimpleName());
    }
    try {
      return new Imagen(Files.exists(p) ? ImageIO.read(p.toFile()) : null, false);
    } catch (IOException e) {
      return new Imagen(null, false);
    }
  }

  public synchronized void limpiar(long limite) throws IOException {
    try (var fs = Files.list(dir)) {
      long total = 0;
      for (var f :
          fs.filter(p -> p.toString().endsWith(".png"))
              .map(Path::toFile)
              .sorted(Comparator.comparingLong(File::lastModified).reversed())
              .toList()) {
        total += f.length();
        if (total > limite) Files.deleteIfExists(f.toPath());
      }
    }
  }
}
