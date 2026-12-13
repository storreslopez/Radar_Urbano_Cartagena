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
import net.miginfocom.swing.MigLayout;

/** Preferencias del operador y gestión de datos locales. */
public final class Configuracion extends JScrollPane {
  private final Map<String, JTextField> campos = new LinkedHashMap<>();
  private final Escritorio app;
  private final JCheckBox enLinea = new JCheckBox(t("mapaEnLinea"));
  private final AppConfig cfg;
  private final JPanel contenido =
      new JPanel(
          new MigLayout(
              "wrap 4,fillx,insets 22,gap 12",
              "[160:180:210][grow,fill]24[160:180:210][grow,fill]"));

  public Configuracion(
      Escritorio a, Teselas tiles, co.edu.unicartagena.poo.radar.ui.theme.ThemeManager tema) {
    app = a;
    cfg = a.s.cfg();
    setViewportView(contenido);
    getVerticalScrollBar().setUnitIncrement(22);
    contenido.add(titulo(t("configuracion")), "span 2");
    contenido.add(
        boton(
            t("abrir_carpeta"),
            () ->
                app.tasks.run(
                    () -> {
                      Desktop.getDesktop().open(cfg.home.toFile());
                      return true;
                    },
                    x -> {})));
    contenido.add(principal(t("guardar_cambios"), () -> guardar(tema)));
    campo("operador", t("operador_opcional"));
    campo("escala", t("escala_de_fuente"));
    seccion(t("cercania_y_prioridad"));
    campo("BASURERO", t("basurero_m_"));
    campo("INUNDACION", t("inundacion_m_"));
    campo("DANIO_VIAL", t("dano_vial_m_"));
    for (String tipo : a.s.tipos().claves())
      if (!Set.of("BASURERO", "INUNDACION", "DANIO_VIAL").contains(tipo))
        campo(tipo, nombre(tipo) + " (m)");
    campo("radioZona", t("radio_de_zona_m_"));
    campo("minZona", t("minimo_por_zona"));
    campo("peso", t("peso_de_severidad"));
    campo("edad", t("maximo_por_dias"));
    campo("recurrencia", t("peso_por_vecino"));
    campo("bono", t("bono_de_riesgo"));
    campo("cache", t("cache_mb_"));
    seccion(t("limites_de_cartagena"));
    campo("norte", t("norte"));
    campo("sur", t("sur"));
    campo("oeste", t("oeste"));
    campo("este", t("este"));
    seccion(t("ubicacion_y_conexion"));
    enLinea.setSelected(Boolean.parseBoolean(cfg.get("mapaEnLinea")));
    contenido.add(enLinea, "span 4");
    campo("puerto", t("puerto_gps"));
    campo("contacto", t("contacto_publico_osm"));
    campo("teselas", t("servidor_de_teselas"));
    campo("ip", t("servicio_ip_opcional"));
    var geo =
        new JCheckBox(
            t("habilitar_busqueda_de_direcciones_en_linea"),
            Boolean.parseBoolean(cfg.get("geocodificar")));
    contenido.add(geo, "span 2");
    geo.addActionListener(x -> cfg.set("geocodificar", geo.isSelected()));
    contenido.add(
        boton(
            t("limpiar_cache"),
            () -> {
              if (confirma(this, t("_eliminar_todas_las_teselas_almacenadas_")))
                app.tasks.run(
                    () -> {
                      tiles.limpiar(0);
                      return true;
                    },
                    v -> app.mapa.refrescar());
            }),
        "span 2,growx");
    contenido.add(etiqueta(t("ayudaMapaEnLinea")), "span 4");
    contenido.add(boton(t("entidades"), this::editarEntidades), "span 2,growx");
    seccion(t("datos_locales"));
    contenido.add(etiqueta(cfg.home), "span 2");
    contenido.add(
        boton(
            t("eliminar_datos_de_demostracion"),
            () -> {
              if (confirma(this, t("_eliminar_unicamente_los_reportes_de_demostra")))
                app.tasks.run(
                    () -> {
                      app.s.borrarDemo();
                      return true;
                    },
                    v -> {
                      app.lateral.removeAll();
                      app.cargar();
                    });
            }),
        "span 2,growx");
    tecla(app.f.getRootPane(), "control COMMA", () -> app.f.showPage(4));
  }

  private void editarEntidades() {
    app.tasks.run(
        app.s.repo()::entidades,
        datos -> {
          var form = new JPanel(new MigLayout("wrap 2,fillx", "[][grow,fill]"));
          var entradas = new LinkedHashMap<String, JTextField>();
          datos.forEach(
              (area, entidad) -> {
                form.add(etiqueta(area));
                var campo = new JTextField(entidad, 26);
                entradas.put(area, campo);
                form.add(campo);
              });
          if (JOptionPane.showConfirmDialog(
                  this, form, t("entidades"), JOptionPane.OK_CANCEL_OPTION)
              != JOptionPane.OK_OPTION) return;
          var cambios = new LinkedHashMap<String, String>();
          entradas.forEach((area, campo) -> cambios.put(area, campo.getText().strip()));
          app.tasks.run(
              () -> {
                app.s.repo().actualizarEntidades(cambios);
                return true;
              },
              ok -> JOptionPane.showMessageDialog(this, t("configuracion_guardada_")));
        });
  }

  private void seccion(String s) {
    contenido.add(titulo(s), "span 4,gaptop 12");
  }

  private void campo(String k, String label) {
    var input = new JTextField(cfg.get(k), 12);
    campos.put(k, input);
    contenido.add(etiqueta(label));
    contenido.add(input);
  }

  private void guardar(co.edu.unicartagena.poo.radar.ui.theme.ThemeManager tema) {
    try {
      for (var pair : campos.entrySet()) {
        var k = pair.getKey();
        var v = pair.getValue().getText().strip();
        if (Set.of("operador", "puerto", "contacto").contains(k)) continue;
        if (k.equals("ip") || k.equals("teselas")) {
          if (!(k.equals("ip") && v.isBlank()) && !v.startsWith("https://"))
            throw new IllegalArgumentException(t("use_una_url_https_"));
          continue;
        }
        double x = Double.parseDouble(v);
        if (!Double.isFinite(x)
            || Math.abs(x) > 10000
            || Set.of("minZona", "peso", "edad", "bono", "recurrencia").contains(k)
                && x != Math.rint(x)
            || k.equals("minZona") && x < 2
            || k.equals("escala") && (x < .8 || x > 1.5)
            || !Set.of("norte", "sur", "este", "oeste").contains(k) && x <= 0)
          throw new IllegalArgumentException(t("valor_fuera_de_rango_en_") + k);
      }
      var b = new BoundingBox(num("sur"), num("norte"), num("oeste"), num("este"));
      new Coordenada(b.sur(), b.oeste());
      new Coordenada(b.norte(), b.este());
      if (b.sur() >= b.norte() || b.oeste() >= b.este())
        throw new IllegalArgumentException(t("revise_los_limites_de_la_ciudad_"));
      cfg.set("mapaEnLinea", enLinea.isSelected());
      campos.forEach((k, v) -> cfg.set(k, v.getText().strip()));
      tema.apply(Boolean.parseBoolean(cfg.get("oscuro")), cfg.num("escala"), false);
      app.tasks.run(
          () -> {
            cfg.save();
            app.s.recalcular();
            return true;
          },
          v -> {
            app.mapa.refrescar();
            app.cargar();
            JOptionPane.showMessageDialog(this, t("configuracion_guardada_"));
          });
    } catch (IllegalArgumentException ex) {
      app.f.error(ex);
    }
  }

  private double num(String k) {
    return Double.parseDouble(campos.get(k).getText());
  }
}
