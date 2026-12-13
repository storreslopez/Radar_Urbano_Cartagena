/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.io.*;
import co.edu.unicartagena.poo.radar.io.AppConfig;
import co.edu.unicartagena.poo.radar.location.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import com.fasterxml.jackson.databind.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.commons.csv.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class CalidadTest {
  @TempDir Path dir;

  @Test
  void ubicaciones() throws Exception {
    var cfg = new AppConfig(dir);
    var tiles = new Teselas(cfg);
    var geo = new Geocodificador(req -> "[{\"lat\":\"10\",\"lon\":\"-75\"}]");
    assertThrows(IOException.class, () -> geo.buscar("Barrio", cfg, tiles));
    cfg.set("contacto", "demo@example.invalid");
    cfg.save();
    assertEquals(10, geo.buscar("Barrio", cfg, tiles).lat());
    assertEquals(-75, geo.buscar("Barrio", cfg, tiles).lon());
    assertThrows(IOException.class, () -> geo.buscar("Otro", cfg, tiles));
    assertThrows(IOException.class, () -> new IpLocationProvider("").localizar());
    assertEquals(
        "IP",
        new IpLocationProvider(
                "https://example.invalid", r -> "{\"latitude\":10,\"longitude\":-75}")
            .localizar()
            .getFirst()
            .fuente());
    cfg.set("contacto", "");
    cfg.set("mapaEnLinea", false);
    assertNull(tiles.leer("12-10-10").img());
    var ruta =
        dir.resolve(
            "data/cache/teselas/"
                + Integer.toHexString(cfg.get("teselas").hashCode())
                + "-12-10-10.png");
    ImageIO.write(new BufferedImage(20, 20, 1), "png", ruta.toFile());
    assertNotNull(tiles.leer("12-10-10").img());
    tiles.limpiar(0);
    assertFalse(Files.exists(ruta));
    var mal = Files.writeString(dir.resolve("mal.gpx"), "<gpx><wpt lat='0' lon='2'>");
    assertThrows(Exception.class, () -> new GpxLocationProvider(mal).localizar());
    for (var cuerpo :
        List.of(
            "GPGGA,120000,1000.000,S,07500.000,W,0,05,3.0",
            "GNRMC,120000,A,1000.000,S,07500.000,W,0,0")) {
      int xor = 0;
      for (char c : cuerpo.toCharArray()) xor ^= c;
      var loc = NmeaLocationProvider.parse("$" + cuerpo + "*" + String.format("%02X", xor));
      if (cuerpo.startsWith("GPGGA")) assertTrue(loc.isEmpty());
      else assertEquals(-10, loc.orElseThrow().coord().lat());
    }
  }

  @Test
  void mapaAutomaticoConCacheYRespaldoLocal() throws Exception {
    var cfg = new AppConfig(dir);
    assertTrue(cfg.get("contacto").isBlank());
    var consultas = new java.util.ArrayList<java.net.http.HttpRequest>();
    var bytes = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB), "png", bytes);
    var tiles =
        new Teselas(
            cfg,
            req -> {
              consultas.add(req);
              return switch (consultas.size()) {
                case 1 -> new Teselas.Respuesta(200, bytes.toByteArray());
                case 2 -> new Teselas.Respuesta(304, new byte[0]);
                default -> throw new IOException("Sin conexión simulada");
              };
            });
    String clave = "12-1188-1928";
    assertTrue(tiles.leer(clave).red());
    var primera = consultas.getFirst();
    assertEquals("https://tile.openstreetmap.org/12/1188/1928.png", primera.uri().toString());
    assertEquals(
        "RadarUrbanoCartagena/1.0", primera.headers().firstValue("User-Agent").orElseThrow());
    var cache = tiles.leer(clave);
    assertFalse(cache.red());
    assertEquals(256, cache.img().getWidth());
    assertEquals(1, consultas.size());
    Path ruta;
    try (var archivos = Files.list(dir.resolve("data/cache/teselas"))) {
      ruta = archivos.findFirst().orElseThrow();
    }
    var antes = java.nio.file.attribute.FileTime.from(Instant.now().minus(Duration.ofDays(8)));
    Files.setLastModifiedTime(ruta, antes);
    assertNotNull(tiles.leer(clave).img());
    assertTrue(consultas.getLast().headers().firstValue("If-Modified-Since").isPresent());
    assertTrue(Files.getLastModifiedTime(ruta).compareTo(antes) > 0);
    Files.setLastModifiedTime(ruta, antes);
    assertNotNull(tiles.leer(clave).img());
    assertNull(tiles.leer("12-1189-1928").img());
    cfg.set("mapaEnLinea", false);
    assertNotNull(tiles.leer(clave).img());
    assertNull(tiles.leer("12-1190-1928").img());
    assertEquals(4, consultas.size());
    cfg.set("contacto", "contacto@example.invalid");
    assertTrue(tiles.agente().contains("contacto@example.invalid"));
  }

  @Test
  void exif() throws Exception {
    var cfg = new AppConfig(dir);
    var fotos = new FotoService(dir.resolve("data/fotos"));
    var src = dir.resolve("foto.jpg");
    var tmp = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(80, 60, 1), "jpg", tmp);
    var b = ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN);
    b.putShort((short) 0x4949).putShort((short) 42).putInt(8).putShort((short) 1);
    tag(b, 0x8825, 4, 1, 26);
    b.putInt(0).putShort((short) 4);
    tag(b, 1, 2, 2, 78);
    tag(b, 2, 5, 3, 80);
    tag(b, 3, 2, 2, 87);
    tag(b, 4, 5, 3, 104);
    b.putInt(0);
    for (int v : new int[] {10, 24, 0, 75, 30, 0}) b.putInt(v).putInt(1);
    try (var out = new DataOutputStream(Files.newOutputStream(src))) {
      out.writeShort(0xffd8);
      out.writeShort(0xffe1);
      out.writeShort(136);
      out.writeBytes("Exif");
      out.writeShort(0);
      out.write(b.array());
      out.write(tmp.toByteArray(), 2, tmp.size() - 2);
    }
    var ubic = new ExifLocationProvider(src).localizar().getFirst();
    assertEquals(10.4, ubic.coord().lat());
    assertEquals(-75.5, ubic.coord().lon());
    var nueva = fotos.guardar(src);
    assertTrue(new ExifLocationProvider(fotos.dir().resolve(nueva)).localizar().isEmpty());
    try (var archivo = new RandomAccessFile(src.toFile(), "rw")) {
      archivo.setLength(10485761);
    }
    assertThrows(IOException.class, () -> fotos.guardar(src));
  }

  private void tag(ByteBuffer b, int n, int t, int c, int v) {
    b.putShort((short) n).putShort((short) t).putInt(c).putInt(v);
  }

  @Test
  void transiciones() throws Exception {
    var cfg = new AppConfig(dir);
    var s =
        new IncidenteService(
            new InMemoryIncidenteRepository(),
            new TipoIncidenciaRegistry(),
            cfg,
            Clock.systemUTC());
    new Demo(s).generar();
    DemoFotos.crear(s);
    var i = s.repo().findById(1).orElseThrow();
    var d = i.d();
    String permitidas = "01 04 12 14 23 21 32";
    for (var a : EstadoIncidente.values())
      for (var z : EstadoIncidente.values()) {
        var datos = d.con(1, 0, a, "Aseo", Instant.now());
        if (permitidas.contains("" + a.ordinal() + z.ordinal()))
          ValidadorIncidente.cambio(datos, z, "motivo", "Aseo");
        else
          assertThrows(
              TransicionInvalidaException.class,
              () -> ValidadorIncidente.cambio(datos, z, "motivo", "Aseo"));
      }
    var p = s.tipos().tipo("BASURERO").politica();
    assertEquals(22, p.calcular(i, 0, 0, 12, 15, 5, 10));
    assertEquals(52, p.calcular(i, 90, 8, 12, 15, 5, 10));
    assertEquals(100, p.calcular(i, 90, 8, 90, 15, 5, 10));
    for (int n : new int[] {34, 35, 59, 60, 79, 80})
      assertEquals(n < 35 ? 0 : n < 60 ? 1 : n < 80 ? 2 : 3, NivelPrioridad.de(n).ordinal());
  }
}
