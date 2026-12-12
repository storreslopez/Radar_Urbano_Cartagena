/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ContrasteTest {
  double canal(int rgb) {
    double x = (rgb & 255) / 255d;
    return x <= .04045 ? x / 12.92 : Math.pow((x + .055) / 1.055, 2.4);
  }

  double luz(int rgb) {
    return .2126 * canal(rgb >> 16) + .7152 * canal(rgb >> 8) + .0722 * canal(rgb);
  }

  void cumple(int a, int b, double n) {
    double x = luz(a), y = luz(b);
    assertTrue((Math.max(x, y) + .05) / (Math.min(x, y) + .05) >= n, Integer.toHexString(a));
  }

  @Test
  void paleta() {
    for (int bg : new int[] {0xffffff, 0xf6f4ef}) {
      for (int c : new int[] {0x1d2327, 0x5b656c, 0x0b6e8a, 0x765208, 0x145899, 0xa12f41})
        cumple(c, bg, 4.5);
      for (int c : new int[] {0x956509, 0xb23a48, 0x1565c0}) cumple(c, bg, 3);
    }
    for (int bg : new int[] {0x14191c, 0x1c2328})
      for (int c : new int[] {0xe7eaec, 0x9aa5ac, 0x4db6d0, 0xff8e9c, 0x80c0ff, 0xe9c05b})
        cumple(c, bg, 4.5);
    for (int bg : new int[] {0xa52b42, 0x925708, 0x08677e, 0x386752, 0x103744, 0x09647d})
      cumple(0xffffff, bg, 4.5);
  }
}
