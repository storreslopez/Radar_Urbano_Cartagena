/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import org.junit.jupiter.api.Test;

class ArquitecturaTest {
  @Test
  void dependencias() throws Exception {
    try (var paths = Files.walk(Path.of("src/main/java"))) {
      for (var p : paths.filter(x -> x.toString().endsWith(".java")).toList()) {
        String path = p.toString().replace('\\', '/'), s = Files.readString(p);
        if (path.matches(".*/(domain|geo)/.*"))
          assertFalse(
              s.matches("(?s).*(javax.swing|java.sql|java.net.http|com.fasterxml.jackson).*"),
              path);
        if (path.matches(".*/(service|ui)/.*"))
          assertFalse(s.contains("java.sql") || s.contains("repository.sqlite"), path);
        if (path.endsWith("Presenter.java")) assertFalse(s.contains("javax.swing"), path);
      }
    }
  }
}
