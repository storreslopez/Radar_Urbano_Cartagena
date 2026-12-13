/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.repository;

import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import java.time.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/** Consultas compartidas por la persistencia real y el doble en memoria. */
public interface IncidenteRepository {
  default <T> T transaccion(Supplier<T> s) {
    return s.get();
  }

  Incidente save(Incidente i, CambioEstado cambio);

  void deleteById(long id);

  List<Incidente> findAll();

  List<CambioEstado> historial(long id);

  default List<String> barrios() {
    return List.of();
  }

  /** Entidades orientativas que el operador puede corregir sin renombrar las áreas. */
  default Map<String, String> entidades() {
    return Map.of();
  }

  default void actualizarEntidades(Map<String, String> cambios) {
    if (!cambios.isEmpty()) throw new UnsupportedOperationException();
  }

  default List<String> areas() {
    return List.of();
  }

  default Optional<Incidente> findById(long id) {
    return findAll().stream().filter(x -> x.d().id() == id).findFirst();
  }

  default Optional<Incidente> findByUuid(String id) {
    return findAll().stream().filter(x -> x.d().uuid().equals(id)).findFirst();
  }

  default List<Incidente> findAll(Predicate<Incidente> filtro) {
    return findAll().stream().filter(filtro).toList();
  }

  default List<Incidente> findEnCaja(BoundingBox b) {
    return findAll(i -> b.contiene(i.d().coord()));
  }

  default List<Incidente> findCercanos(Coordenada c, double radio, String tipo, long excluir) {
    return findEnCaja(BoundingBox.de(c, radio)).stream()
        .filter(
            i ->
                i.tipo().equals(tipo)
                    && i.d().id() != excluir
                    && i.d().estado().activo()
                    && Haversine.metros(c, i.d().coord()) <= radio)
        .toList();
  }

  default Map<String, Long> contar(Function<Incidente, String> clave) {
    return findAll().stream()
        .collect(Collectors.groupingBy(clave, TreeMap::new, Collectors.counting()));
  }

  default Map<String, Long> contarPorEstado() {
    return contar(i -> i.d().estado().name());
  }

  default Map<String, Long> contarPorTipo() {
    return contar(Incidente::tipo);
  }

  default Map<String, Long> contarPorBarrio() {
    return contar(i -> i.d().barrio());
  }

  default Map<String, Long> serieMensual() {
    return contar(
        i -> YearMonth.from(i.d().creado().atZone(ZoneId.of("America/Bogota"))).toString());
  }
}
