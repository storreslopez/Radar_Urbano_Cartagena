/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.service;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import java.time.*;
import java.util.*;

/** Simulación reproducible. Coordenadas aproximadas pendientes de comprobar sobre el terreno. */
public record Demo(IncidenteService servicio) {
  public void generar() {
    var repo = servicio.repo();
    var tipos = servicio.tipos();
    var now = servicio.reloj().instant();
    String[] barrios = {
      "Centro",
      "Getsemaní",
      "Bocagrande",
      "Manga",
      "Pie de la Popa",
      "Crespo",
      "La Boquilla",
      "Bazurto"
    };
    double[][] anclas = {
      {10.4236, -75.5513},
      {10.4215, -75.5450},
      {10.4010, -75.5550},
      {10.4125, -75.5390},
      {10.4167, -75.5262},
      {10.4424, -75.5130},
      {10.4767, -75.4936},
      {10.403, -75.517}
    };
    String[] titulos = {
      "Residuos junto al andén", "Agua acumulada en el cruce", "Hueco sobre la calzada"
    };
    var azar = new Random(2026);
    repo.transaccion(
        () -> {
          for (int n = 0; n < 50; n++) {
            int a = n % 8, t = n < 24 ? a % 3 : n % 3;
            double r = n < 24 ? .00012 : .00165;
            var c =
                new Coordenada(
                    anclas[a][0] + (azar.nextDouble() - .5) * 2 * r,
                    anclas[a][1] + (azar.nextDouble() - .5) * 2 * r);
            var tipo = tipos.tipo(new ArrayList<>(tipos.claves()).get(t));
            var m = tipo.inicial();
            if (t == 0) {
              m.put("volumen_m3", "" + (n % 7 + 1));
              m.put("hay_quema", n % 2 == 0 ? "1" : "0");
            }
            if (t == 1) m.put("nivel_agua_cm", "" + (n + 10));
            if (t == 2) {
              m.put("ancho_cm", "65");
              m.put("profundidad_cm", "12");
              m.put("es_via_principal", "1");
              m.put("hay_riesgo_accidente", "1");
            }
            Instant inicio = now.minus(Duration.ofHours(10 + n * 41L));
            var d =
                new Datos(
                    0,
                    UUID.nameUUIDFromBytes(
                            ("RUC-DEMO-" + n).getBytes(java.nio.charset.StandardCharsets.UTF_8))
                        .toString(),
                    titulos[t] + " · " + barrios[a],
                    "Caso ficticio de demostración " + (n + 1),
                    c,
                    null,
                    "MAPA",
                    barrios[a],
                    "Sector de ejemplo " + (n + 1),
                    n % 5 + 1,
                    EstadoIncidente.NUEVO,
                    "",
                    0,
                    "",
                    inicio,
                    inicio,
                    null,
                    true,
                    "DEMO");
            var i =
                repo.save(
                    tipo.fabrica().apply(d, m),
                    new CambioEstado(null, d.estado(), "Simulación", inicio));
            var estados =
                List.of(
                    EstadoIncidente.VERIFICADO,
                    EstadoIncidente.EN_GESTION,
                    EstadoIncidente.RESUELTO);
            int paso = n < 24 ? n % 3 : n % 5;
            for (int k = 0; k < (paso == 4 ? 1 : paso); k++) {
              var e = paso == 4 ? EstadoIncidente.DESCARTADO : estados.get(k);
              var fecha = inicio.plusSeconds(7200L * (k + 1));
              var anterior = i.d();
              i =
                  repo.save(
                      i.con(
                          anterior.con(
                              anterior.id(),
                              0,
                              e,
                              k > 0
                                  ? new String[] {
                                        "Aseo", "Gestión del riesgo", "Obras e infraestructura"
                                      }
                                      [t]
                                  : "",
                              fecha)),
                      new CambioEstado(anterior.estado(), e, "Cambio simulado", fecha));
            }
          }
          servicio.recalcular();
          return true;
        });
  }
}
