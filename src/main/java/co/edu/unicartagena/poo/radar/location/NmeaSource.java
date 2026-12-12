/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;
import co.edu.unicartagena.poo.radar.domain.model.Coordenada;import java.util.*;import java.nio.file.*;import java.io.*;
/** Origen de sentencias NMEA de duración acotada. */
public interface NmeaSource{List<String> leer()throws IOException;}
