/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.StringJoiner;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;

class EncabezadosTest {
  @Test
  void autores() throws Exception {
    var factory = DocumentBuilderFactory.newDefaultInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var pom = factory.newDocumentBuilder().parse(Path.of("pom.xml").toFile());
    var equipos = pom.getElementsByTagName("developer");
    assertEquals(3, equipos.getLength());
    var nombres = new StringJoiner(", ");
    for (int i = 0; i < equipos.getLength(); i++) {
      var autor = (org.w3c.dom.Element) equipos.item(i);
      nombres.add(autor.getElementsByTagName("name").item(0).getTextContent().strip());
    }
    String autores = nombres.toString();
    Path lista = Path.of("INTEGRANTES.md");
    if (Files.isRegularFile(lista)) assertEquals(autores, String.join(", ", Files.readAllLines(lista)));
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
