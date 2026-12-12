/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;

import com.fazecast.jSerialComm.SerialPort;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Captura una muestra de cinco segundos sin exigir hardware al iniciar. */
public record SerialNmeaSource(String puerto) implements NmeaSource {
  public List<String> leer() throws IOException {
    var p = SerialPort.getCommPort(puerto);
    p.setBaudRate(4800);
    p.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 500, 0);
    if (!p.openPort()) throw new IOException("No se pudo abrir el GPS.");
    try {
      byte[] b = new byte[8192];
      int size = 0;
      long fin = System.nanoTime() + 5000000000L;
      while (size < b.length && System.nanoTime() < fin) {
        int n = p.readBytes(b, b.length - size, size);
        if (n < 0) break;
        size += n;
      }
      return new String(b, 0, size, java.nio.charset.StandardCharsets.US_ASCII).lines().toList();
    } finally {
      p.closePort();
    }
  }
}
