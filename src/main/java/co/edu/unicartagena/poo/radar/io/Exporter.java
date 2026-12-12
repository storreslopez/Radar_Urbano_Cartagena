/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;
import java.util.*;import java.time.*;import co.edu.unicartagena.poo.radar.domain.model.*;import co.edu.unicartagena.poo.radar.domain.rules.*;import co.edu.unicartagena.poo.radar.geo.*;import co.edu.unicartagena.poo.radar.repository.*;import co.edu.unicartagena.poo.radar.io.AppConfig;import co.edu.unicartagena.poo.radar.domain.exception.*;import co.edu.unicartagena.poo.radar.service.*;import java.nio.file.*;import java.io.*;import org.apache.commons.csv.*;import com.fasterxml.jackson.databind.*;import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
/** Serialización de reportes en un formato de intercambio. */
@FunctionalInterface public interface Exporter {void escribir(Writer out,List<Incidente> lista)throws IOException;}
