/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui.theme;

import com.formdev.flatlaf.*;
import com.formdev.flatlaf.extras.*;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import java.awt.Font;
import java.beans.*;
import javax.swing.*;

/** Estilo y notificación de cambios de apariencia. */
public final class ThemeManager {
  private final PropertyChangeSupport events = new PropertyChangeSupport(this);
  private boolean dark;

  public ThemeManager() {
    FlatInterFont.install();
    FlatLaf.registerCustomDefaultsSource("theme");
  }

  public void listen(PropertyChangeListener l) {
    events.addPropertyChangeListener(l);
  }

  public void apply(boolean night, double scale, boolean animate) {
    if (animate) FlatAnimatedLafChange.showSnapshot();
    if (night) FlatDarkLaf.setup();
    else FlatLightLaf.setup();
    UIManager.put("defaultFont", new Font("Inter", Font.PLAIN, (int) Math.round(14 * scale)));
    FlatLaf.updateUI();
    if (animate) FlatAnimatedLafChange.hideSnapshotWithAnimation();
    boolean old = dark;
    dark = night;
    events.firePropertyChange("tema", old, dark);
  }
}
