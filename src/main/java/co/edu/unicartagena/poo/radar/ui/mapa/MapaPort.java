/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui.mapa;

import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import java.time.*;
import java.util.*;
import java.util.function.*;

/** Contrato geográfico independiente de la biblioteca cartográfica. */
public interface MapaPort {
  void centrarEn(Coordenada c);

  void ajustarA(List<Incidente> items);

  void setMarcadores(List<Incidente> items);

  void setModoRegistro(boolean activo);

  void alSeleccionar(Consumer<Incidente> evento);

  void alColocarPunto(Consumer<Coordenada> evento);

  Coordenada coordenadaBajoCursor();

  Coordenada punto();

  void marcar(Coordenada c);

  /** Conserva la procedencia de una lectura confirmada y su margen en metros. */
  void ubicacion(Coordenada c, String fuente, Double metros);

  void zoom(int paso);

  void estado(Consumer<String> evento);

  void seleccionar(long id);

  void refrescar();

  void zonas(List<GeoCluster.Zona> zonas);

  void mostrarZonas(boolean visible);
}
