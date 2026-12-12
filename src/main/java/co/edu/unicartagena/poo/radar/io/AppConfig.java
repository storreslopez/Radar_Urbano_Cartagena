/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Preferencias UTF-8 y rutas relativas al directorio privado de la aplicación. */
public final class AppConfig {
  public final Path home;
  private final Properties p = new Properties();

  public AppConfig(Path root) throws IOException {
    home = root.toAbsolutePath().normalize();
    for (String dir :
        List.of("config", "logs", "exports", "backups", "data/fotos/thumbs", "data/cache/teselas"))
      Files.createDirectories(home.resolve(dir));
    try (var r =
        new InputStreamReader(
            getClass().getResourceAsStream("/app-default.properties"),
            java.nio.charset.StandardCharsets.UTF_8)) {
      p.load(r);
    }
    if (Files.exists(file()))
      try (var r = Files.newBufferedReader(file())) {
        p.load(r);
      }
    else save();
  }

  private Path file() {
    return home.resolve("config/app.properties");
  }

  public String get(String k) {
    return p.getProperty(k, "");
  }

  public double num(String k) {
    return Double.parseDouble(get(k));
  }

  public void set(String k, Object v) {
    p.setProperty(k, v.toString());
  }

  public synchronized void save() throws IOException {
    Path tmp = Files.createTempFile(file().getParent(), "ruc", ".tmp");
    try (var w = Files.newBufferedWriter(tmp)) {
      p.store(w, "RUC");
    }
    try {
      Files.move(tmp, file(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
