/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;
import co.edu.unicartagena.poo.radar.domain.model.Coordenada;import java.util.*;import java.nio.file.*;import java.io.*;
/** Lectura local para recorridos de prueba. */
public record FileNmeaSource(Path archivo) implements NmeaSource{public List<String> leer()throws IOException{if(Files.size(archivo)>2000000)throw new IOException("Archivo demasiado grande.");return Files.readAllLines(archivo);}}
