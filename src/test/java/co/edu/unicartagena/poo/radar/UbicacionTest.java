/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.unicartagena.poo.radar.location.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;

class UbicacionTest {
  @Test
  void recorrido() throws Exception {
    var list = new GpxLocationProvider(Path.of("demo/recorrido_demo.gpx")).localizar();
    assertEquals(4, list.size());
    var n = new NmeaLocationProvider(new FileNmeaSource(Path.of("demo/nmea_demo.txt"))).localizar();
    assertEquals(2, n.size());
    assertEquals(4.5, n.getFirst().metros());
    assertEquals(-75.5513, n.getFirst().coord().lon(), .00001);
    assertTrue(NmeaLocationProvider.parse("bad").isEmpty());
    assertTrue(
        NmeaLocationProvider.parse(
                "$GNGGA,131500,1025.4160,N,07533.0780,W,1,08,0.9,4.0,M,0.0,M,,*00")
            .isEmpty());
    assertEquals(
        "MAPA", new MapClickProvider(list.getFirst().coord()).localizar().getFirst().fuente());
    assertEquals(
        "MANUAL", new ManualProvider(list.getFirst().coord()).localizar().getFirst().fuente());
  }
}
