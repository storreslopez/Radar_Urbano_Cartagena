/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.rules;

import co.edu.unicartagena.poo.radar.domain.model.*;
import java.util.*;
import java.util.function.*;

/** Registra fábrica, plantilla de detalle y condición de riesgo de cada tipo. */
public final class TipoIncidenciaRegistry {
  /** Un límite cero indica una bandera y uno negativo, una lista de opciones. */
  public record Campo(String clave, int max, String... opciones) {}

  /** Contrato compartido entre almacenamiento, vista y dominio. */
  public record Tipo(
      String clave,
      BiFunction<Datos, Map<String, String>, Incidente> fabrica,
      PoliticaPrioridad politica,
      List<Campo> campos) {
    public Map<String, String> inicial() {
      var m = new LinkedHashMap<String, String>();
      for (var c : campos) m.put(c.clave, c.max < 0 ? c.opciones[0] : "0");
      return m;
    }
  }

  private final Map<String, Tipo> tipos = new LinkedHashMap<>();

  public TipoIncidenciaRegistry() {
    registrar(
        new Tipo(
            "BASURERO",
            Basurero::new,
            i -> i.si("hay_quema") || i.si("cerca_cuerpo_agua"),
            List.of(
                new Campo(
                    "tipo_residuo",
                    -1,
                    "DOMESTICO",
                    "ESCOMBROS",
                    "MUEBLES",
                    "PODAS",
                    "MIXTO",
                    "OTRO"),
                new Campo("volumen_m3", 500),
                new Campo("hay_quema", 0),
                new Campo("cerca_cuerpo_agua", 0))));
    registrar(
        new Tipo(
            "INUNDACION",
            Inundacion::new,
            i -> i.si("vias_bloqueadas") || Integer.parseInt(i.valor("nivel_agua_cm")) >= 30,
            List.of(
                new Campo("nivel_agua_cm", 300),
                new Campo("vias_bloqueadas", 0),
                new Campo("viviendas_afectadas", 1000000),
                new Campo(
                    "causa",
                    -1,
                    "LLUVIA",
                    "ARROYO_DESBORDADO",
                    "MAREA",
                    "DRENAJE_OBSTRUIDO",
                    "OTRA"))));
    registrar(
        new Tipo(
            "DANIO_VIAL",
            DanioVial::new,
            i -> i.si("es_via_principal") && i.si("hay_riesgo_accidente"),
            List.of(
                new Campo("ancho_cm", 500),
                new Campo("profundidad_cm", 500),
                new Campo("es_via_principal", 0),
                new Campo("hay_riesgo_accidente", 0))));
  }

  public void registrar(Tipo t) {
    tipos.put(t.clave, t);
  }

  public Set<String> claves() {
    return Collections.unmodifiableSet(tipos.keySet());
  }

  public Tipo tipo(String t) {
    if (!tipos.containsKey(t)) throw new IllegalArgumentException("Tipo desconocido");
    return tipos.get(t);
  }
}
