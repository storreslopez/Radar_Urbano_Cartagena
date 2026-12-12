/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;

import static co.edu.unicartagena.poo.radar.ui.Controles.*;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.io.*;
import co.edu.unicartagena.poo.radar.io.AppConfig;
import co.edu.unicartagena.poo.radar.location.*;
import co.edu.unicartagena.poo.radar.location.LocationProvider.Posicion;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import co.edu.unicartagena.poo.radar.task.*;
import co.edu.unicartagena.poo.radar.ui.mapa.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.swing.*;

/** Ofrece ubicaciones verificables y pide confirmación antes de usarlas. */
public record Ubicaciones(TaskRunner tasks, AppConfig cfg) {
  public void elegir(Component boton, Consumer<Posicion> usar) {
    JPopupMenu menu = new JPopupMenu();
    var serial = menu.add(t("gps_del_equipo"));
    serial.setEnabled(!cfg.get("puerto").isBlank());
    serial.setToolTipText(t("configure_primero_el_puerto_serie_en_configur"));
    serial.addActionListener(
        e -> leer(boton, new NmeaLocationProvider(new SerialNmeaSource(cfg.get("puerto"))), usar));
    for (String tipo : List.of("GPX", "NMEA", "EXIF"))
      menu.add(
              switch (tipo) {
                case "EXIF" -> t("de_la_foto");
                case "NMEA" -> t("cargar_nmea_de_demostracion");
                default -> t("cargar_archivo_gpx");
              })
          .addActionListener(
              e -> {
                var fc = new JFileChooser();
                if (fc.showOpenDialog(boton) == JFileChooser.APPROVE_OPTION) {
                  var p = fc.getSelectedFile().toPath();
                  leer(
                      boton,
                      switch (tipo) {
                        case "EXIF" -> new ExifLocationProvider(p);
                        case "GPX" -> new GpxLocationProvider(p);
                        default -> new NmeaLocationProvider(new FileNmeaSource(p));
                      },
                      usar);
                }
              });
    var ip = menu.add(t("aproximada_por_ip"));
    ip.setEnabled(!cfg.get("ip").isBlank());
    ip.addActionListener(
        e -> {
          if (confirma(boton, t("el_servicio_externo_recibira_su_ip_la_ubicaci")))
            leer(boton, new IpLocationProvider(cfg.get("ip")), usar);
        });
    menu.show(boton, 0, boton.getHeight());
  }

  void leer(Component c, LocationProvider fuente, Consumer<Posicion> usar) {
    tasks.run(
        fuente::localizar,
        list -> {
          if (list.isEmpty()) {
            JOptionPane.showMessageDialog(c, t("no_hay_coordenadas_validas_en_esta_fuente_"));
            return;
          }
          var combo = new JComboBox<>(list.toArray(Posicion[]::new));
          if (JOptionPane.showOptionDialog(
                  c,
                  new Object[] {
                    t("fuente_coordenadas_y_precision_estimada"),
                    combo,
                    t("el_guion_indica_precision_desconocida_")
                  },
                  t("mi_ubicacion"),
                  JOptionPane.DEFAULT_OPTION,
                  JOptionPane.PLAIN_MESSAGE,
                  null,
                  new String[] {t("usar_esta_ubicacion"), t("cancelar")},
                  null)
              == 0) usar.accept((Posicion) combo.getSelectedItem());
        });
  }
}
