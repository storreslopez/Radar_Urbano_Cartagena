/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import org.junit.jupiter.api.Test;

class EncabezadosTest {
  @Test
  void autores() throws Exception {
    String autores = String.join(", ", Files.readAllLines(Path.of("INTEGRANTES.md")));
    for (String root : new String[] {"pom.xml", "src", "tools", "diagramas/fuente"})
      if (Files.exists(Path.of(root)))
        try (var paths = Files.walk(Path.of(root))) {
          for (var p :
              paths
                  .filter(
                      x -> x.toString().matches(".*[.](java|properties|sql|xml|py|ps1|puml|sh)$"))
                  .toList())
            assertTrue(
                Files.readString(p).lines().limit(6).anyMatch(l -> l.contains(autores)),
                p.toString());
        }
  }
}
