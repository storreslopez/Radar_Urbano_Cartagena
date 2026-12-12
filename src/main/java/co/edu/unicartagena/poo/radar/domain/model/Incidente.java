/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.util.*;

/** Raíz inmutable del modelo. La rama extensible admite nuevas especialidades. */
public abstract sealed class Incidente
    permits Inundacion, Basurero, DanioVial, Incidente.Extension {
  private final Datos datos;
  private final Map<String, String> detalle;
  private final String tipo;

  protected Incidente(String t, Datos d, Map<String, String> m) {
    tipo = t;
    datos = Objects.requireNonNull(d);
    detalle = Map.copyOf(m);
  }

  public Datos d() {
    return datos;
  }

  public String tipo() {
    return tipo;
  }

  public Map<String, String> detalle() {
    return detalle;
  }

  public String valor(String k) {
    return detalle.getOrDefault(k, "");
  }

  public boolean si(String k) {
    return valor(k).equals("1");
  }

  public abstract Incidente con(Datos d);

  /** Base para proveedores incorporados por registro. */
  public abstract static non-sealed class Extension extends Incidente {
    protected Extension(String t, Datos d, Map<String, String> m) {
      super(t, d, m);
    }
  }
}
