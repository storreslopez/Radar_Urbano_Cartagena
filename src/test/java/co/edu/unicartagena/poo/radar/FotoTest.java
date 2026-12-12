/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.unicartagena.poo.radar.io.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class FotoTest {
  @Test
  void jpeg(@TempDir Path dir) throws Exception {
    new AppConfig(dir);
    var p = dir.resolve("entrada.png");
    ImageIO.write(new BufferedImage(1800, 200, 1), "png", p.toFile());
    var f = new FotoService(dir.resolve("data/fotos"));
    var n = f.guardar(p);
    assertEquals(1600, ImageIO.read(f.dir().resolve(n).toFile()).getWidth());
    assertEquals(230, f.miniatura(n).getWidth());
    Files.writeString(p, "texto");
    assertThrows(java.io.IOException.class, () -> f.guardar(p));
  }
}
