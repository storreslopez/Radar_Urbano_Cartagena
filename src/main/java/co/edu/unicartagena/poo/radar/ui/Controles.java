/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;

import static co.edu.unicartagena.poo.radar.ui.Textos.t;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.io.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import co.edu.unicartagena.poo.radar.task.*;
import co.edu.unicartagena.poo.radar.ui.mapa.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.function.*;
import javax.swing.*;

/** Controles accesibles compartidos por las vistas. */
public final class Controles {
  private Controles() {}

  public static JLabel etiqueta(Object s) {
    var l = new JLabel();
    l.putClientProperty("html.disable", true);
    l.setText(String.valueOf(s));
    return l;
  }

  public static JLabel titulo(String s) {
    var l = etiqueta(s);
    l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
    return l;
  }

  public static JButton boton(String s, Runnable r) {
    var b = new JButton(s);
    b.addActionListener(e -> r.run());
    return b;
  }

  public static JButton principal(String s, Runnable r) {
    var b = boton(s, r);
    b.setBackground(new Color(0x09647D));
    b.setForeground(Color.WHITE);
    return b;
  }

  public static void tecla(JComponent c, String key, Runnable r) {
    c.registerKeyboardAction(
        e -> r.run(), KeyStroke.getKeyStroke(key), JComponent.WHEN_IN_FOCUSED_WINDOW);
  }

  public static boolean confirma(Component p, String s) {
    return JOptionPane.showConfirmDialog(p, s, t("confirmar"), JOptionPane.YES_NO_OPTION) == 0;
  }

  public static String fecha(Instant i) {
    return i == null
        ? "—"
        : java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withZone(ZoneId.of("America/Bogota"))
            .format(i);
  }

  public static String nombre(String k) {
    return switch (k) {
      case "BASURERO" -> t("basurero");
      case "DANIO_VIAL" -> t("dano_vial");
      case "INUNDACION" -> t("inundacion");
      default -> k.replace('_', ' ');
    };
  }
}
