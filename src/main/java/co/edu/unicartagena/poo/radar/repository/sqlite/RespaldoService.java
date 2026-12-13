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
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;

/** Copia consistente y restauración con validación previa y reversión. */
public final class RespaldoService implements co.edu.unicartagena.poo.radar.io.Respaldos {
  private final Path dir, backups;
  private final ConnectionProvider db;

  public RespaldoService(ConnectionProvider provider, Path backups) {
    db = provider;
    dir = db.archivo().getParent();
    this.backups = backups;
  }

  public synchronized Path crear() throws Exception {
    Path snap = Files.createTempDirectory(backups, "tmp-"), base = snap.resolve("radar.db");
    Path destino =
        backups.resolve(
            "radar-"
                + LocalDateTime.now(ZoneId.of("America/Bogota"))
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"))
                + ".zip");
    if (Files.exists(destino)) destino = backups.resolve("radar-" + UUID.randomUUID() + ".zip");
    try {
      try (var c = db.abrir();
          var s = SqliteRepository.stmt(c, "VACUUM INTO ?", base.toString())) {
        s.execute();
      }
      try (var z = new ZipOutputStream(Files.newOutputStream(snap.resolve("copia.zip")));
          var fotos = Files.list(dir.resolve("fotos"))) {
        z.putNextEntry(new ZipEntry("radar.db"));
        Files.copy(base, z);
        z.closeEntry();
        for (var f :
            fotos
                .filter(
                    f ->
                        f.getFileName().toString().matches("[a-f0-9-]{36}[.]jpg")
                            && !Files.isSymbolicLink(f))
                .toList()) {
          z.putNextEntry(new ZipEntry("fotos/" + f.getFileName()));
          Files.copy(f, z);
          z.closeEntry();
        }
      }
      return Files.move(snap.resolve("copia.zip"), destino);
    } finally {
      limpiar(snap);
    }
  }

  private static void limpiar(Path p) throws IOException {
    try (var files = Files.walk(p)) {
      for (var f : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(f);
    }
  }

  public synchronized void restaurar(Path zip) throws Exception {
    var tmp = Files.createTempDirectory(dir, "import-");
    try {
      Files.createDirectories(tmp.resolve("fotos/thumbs"));
      long total = 0;
      int entradas = 0;
      try (var z = new ZipInputStream(Files.newInputStream(zip))) {
        for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
          String name = e.getName();
          if ((!name.equals("radar.db") && !name.matches("fotos/[0-9a-f-]{36}[.]jpg"))
              || ++entradas > 10001) throw new IOException("Ruta o estructura no permitida.");
          Path p = tmp.resolve(name).normalize();
          if (!p.startsWith(tmp)) throw new IOException("Ruta inválida.");
          try (var out = Files.newOutputStream(p, StandardOpenOption.CREATE_NEW)) {
            byte[] b = new byte[65536];
            long size = 0;
            for (int k; (k = z.read(b)) != -1; ) {
              size += k;
              total += k;
              if (total > 536870912L || name.endsWith(".jpg") && size > 10485760)
                throw new IOException("Respaldo excesivo.");
              out.write(b, 0, k);
            }
          }
        }
      }
      Path base = tmp.resolve("radar.db");
      if (!Files.isRegularFile(base)) throw new IOException("Falta la base del respaldo.");
      try (var c = DriverManager.getConnection("jdbc:sqlite:" + base)) {
        if (SqliteRepository.valor(c, "SELECT max(version) FROM esquema_version")
                != MigrationRunner.scripts().size()
            || SqliteRepository.valor(c, "SELECT count(*) FROM sqlite_master WHERE type='trigger'")
                != 0) throw new IOException("Versión o estructura incompatible.");
        try (var q = c.prepareStatement("PRAGMA integrity_check");
            var r = q.executeQuery()) {
          if (!r.next() || !"ok".equals(r.getString(1))) throw new IOException("Base dañada.");
        }
        try (var q = c.prepareStatement("SELECT foto_ruta FROM incidente WHERE foto_ruta<>''");
            var r = q.executeQuery()) {
          while (r.next()) {
            String foto = r.getString(1);
            if (!foto.matches("[a-f0-9-]{36}[.]jpg")
                || !Files.isRegularFile(tmp.resolve("fotos").resolve(foto)))
              throw new IOException("Evidencia incompleta.");
          }
        }
      }
      crear();
      Path anterior = Files.createTempDirectory(dir, "previo-");
      var lista = List.of("radar.db", "radar.db-wal", "radar.db-shm", "fotos");
      var cambios = new ArrayList<String>();
      try {
        for (var n : lista)
          if (Files.exists(dir.resolve(n))) Files.move(dir.resolve(n), anterior.resolve(n));
        for (var n : List.of("radar.db", "fotos")) {
          Files.move(tmp.resolve(n), dir.resolve(n));
          cambios.add(n);
        }
      } catch (IOException e) {
        for (var n : cambios) Files.move(dir.resolve(n), tmp.resolve(n));
        for (var n : lista)
          if (Files.exists(anterior.resolve(n))) Files.move(anterior.resolve(n), dir.resolve(n));
        throw e;
      }
      limpiar(anterior);
    } finally {
      limpiar(tmp);
    }
  }
}
