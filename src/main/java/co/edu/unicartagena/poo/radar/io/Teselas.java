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
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();

  public Teselas(AppConfig cfg) {
    c = cfg;
    dir = c.home.resolve("data/cache/teselas");
  }

  public String agente() {
    return "RadarUrbanoCartagena/1.0 (" + c.get("contacto") + ")";
  }

  /** Imagen y procedencia para la barra de estado. */
  public record Imagen(BufferedImage img, boolean red) {}

  public Imagen leer(String key) {
    var p = dir.resolve(Integer.toHexString(c.get("teselas").hashCode()) + "-" + key + ".png");
    try {
      boolean existe = Files.isRegularFile(p);
      if (!c.get("contacto").isBlank()
          && (!existe
              || Files.getLastModifiedTime(p).toMillis()
                  < System.currentTimeMillis() - 604800000L)) {
        String[] xyz = key.split("-");
        String url =
            c.get("teselas").replace("{z}", xyz[0]).replace("{x}", xyz[1]).replace("{y}", xyz[2]);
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
        var res = http.send(req.build(), HttpResponse.BodyHandlers.ofByteArray());
        if (res.statusCode() == 304)
          Files.setLastModifiedTime(p, java.nio.file.attribute.FileTime.from(Instant.now()));
        if (res.statusCode() == 200 && res.body().length < 2000000) {
          var img = ImageIO.read(new ByteArrayInputStream(res.body()));
          if (img != null) {
            Files.write(p, res.body());
            limpiar((long) c.num("cache") * 1048576);
            return new Imagen(img, true);
          }
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      org.slf4j.LoggerFactory.getLogger(Teselas.class).debug("Tesela no disponible");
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
