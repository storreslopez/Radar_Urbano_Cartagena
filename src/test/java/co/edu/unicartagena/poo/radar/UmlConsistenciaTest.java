/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import org.junit.jupiter.api.*;

class UmlConsistenciaTest {
  @Test
  void clasesYHerencia() throws Exception {
    var base = Path.of("src/main/java");
    var map = new HashMap<String, Class<?>>();
    try (var paths = Files.walk(base)) {
      for (var p :
          paths
              .filter(f -> f.toString().endsWith(".java") && !f.endsWith("package-info.java"))
              .toList()) {
        String clase = base.relativize(p).toString().replace('\\', '.').replace(".java", "");
        var type = Class.forName(clase, false, getClass().getClassLoader());
        map.put(type.getSimpleName(), type);
      }
    }
    try (var paths = Files.list(Path.of("diagramas/fuente"))) {
      for (var file : paths.filter(f -> f.toString().endsWith(".puml")).toList()) {
        var source = Files.readString(file);
        var clases =
            Pattern.compile("(?m)^(?:abstract )?(class|enum|interface) (\\w+)").matcher(source);
        int n = 0;
        while (clases.find()) {
          var c = map.get(clases.group(2));
          assertNotNull(c, clases.group());
          assertEquals(c.isInterface(), clases.group(1).equals("interface"));
          n++;
        }
        assertTrue(n <= 20);
        var flechas = Pattern.compile("(?m)^(\\w+) <\\|(?:--|\\.\\.) (\\w+)").matcher(source);
        while (flechas.find())
          assertTrue(map.get(flechas.group(1)).isAssignableFrom(map.get(flechas.group(2))));
      }
    }
  }
}
