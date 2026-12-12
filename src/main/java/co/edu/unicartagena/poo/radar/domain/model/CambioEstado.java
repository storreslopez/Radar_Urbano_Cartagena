/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.domain.model;

import java.time.Instant;

/** Hecho de auditoría, con estado inicial nulo en el alta. */
public record CambioEstado(
    EstadoIncidente anterior, EstadoIncidente nuevo, String nota, Instant fecha) {}
