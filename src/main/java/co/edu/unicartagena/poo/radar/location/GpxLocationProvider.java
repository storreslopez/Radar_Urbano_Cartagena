/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;

import co.edu.unicartagena.poo.radar.domain.model.Coordenada;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.xml.stream.*;

/** Extrae puntos, rutas y pistas sin entidades externas. */
public record GpxLocationProvider(Path archivo) implements LocationProvider {
  public List<Posicion> localizar() throws Exception {
    if (Files.size(archivo) > 10000000) throw new IOException("El GPX supera 10 MB.");
    var f = XMLInputFactory.newFactory();
    f.setProperty(XMLInputFactory.SUPPORT_DTD, false);
    f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    var out = new ArrayList<Posicion>();
    try (var in = Files.newInputStream(archivo)) {
      var r = f.createXMLStreamReader(in);
      try {
        while (r.hasNext()) {
          if (r.next() == XMLStreamConstants.START_ELEMENT
              && Set.of("wpt", "trkpt", "rtept").contains(r.getLocalName())) {
            if (out.size() >= 50000) throw new IOException("Demasiados puntos.");
            out.add(
                new Posicion(
                    new Coordenada(
                        Double.parseDouble(
                            Objects.requireNonNullElse(r.getAttributeValue(null, "lat"), "")),
                        Double.parseDouble(
                            Objects.requireNonNullElse(r.getAttributeValue(null, "lon"), ""))),
                    "GPX",
                    null));
          }
        }
      } finally {
        r.close();
      }
    }
    return out;
  }
}
