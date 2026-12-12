/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;

import co.edu.unicartagena.poo.radar.domain.model.Coordenada;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.exif.GpsDirectory;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Extrae la posición del original antes de retirar los metadatos. */
public record ExifLocationProvider(Path archivo) implements LocationProvider {
  public List<Posicion> localizar() throws Exception {
    if (Files.size(archivo) > 10485760) throw new IOException("La foto supera 10 MB.");
    var gps =
        ImageMetadataReader.readMetadata(archivo.toFile())
            .getFirstDirectoryOfType(GpsDirectory.class);
    if (gps == null || gps.getGeoLocation() == null) return List.of();
    var c = gps.getGeoLocation();
    return List.of(
        new Posicion(
            new Coordenada(c.getLatitude(), c.getLongitude()), "EXIF", gps.getDoubleObject(31)));
  }
}
