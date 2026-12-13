/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;

import java.util.*;

/** Recursos compartidos en español de Colombia. */
public final class Textos {
  private Textos() {}

  private static final ResourceBundle B =
      ResourceBundle.getBundle("messages", Locale.forLanguageTag("es-CO"));

  public static String t(String k) {
    if (k.startsWith("campo.") && !B.containsKey(k)) return k.substring(6).replace('_', ' ');
    return B.getString(k);
  }
}
