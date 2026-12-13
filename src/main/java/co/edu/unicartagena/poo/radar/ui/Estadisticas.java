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
import net.miginfocom.swing.MigLayout;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.*;

/** Resumen, tendencias y concentraciones geográficas. */
final class Estadisticas extends JPanel {
  private final Escritorio app;
  private final EstadisticasService servicio;
  private int version;

  Estadisticas(Escritorio app) {
    super(new BorderLayout());
    this.app = app;
    servicio = new EstadisticasService(app.s);
  }

  void cargar(List<Incidente> l) {
    int v = ++version;
    app.tasks.run(
        () -> servicio.consultar(l),
        r -> {
          if (version == v) mostrar(r);
        });
  }

  private void mostrar(EstadisticasService.Informe r) {
    removeAll();
    app.mapa.zonas(r.zonas());
    var todo = new JPanel(new MigLayout("wrap 1,fillx,insets 16,gap 12", "[grow,fill]"));
    var bar = new JPanel(new MigLayout("fillx,insets 0", "[]push[]"));
    bar.add(titulo(t("estadisticas")));
    bar.add(boton(t("exportar_informe_csv"), () -> exportar(r)));
    todo.add(bar);
    var cards = new JPanel(new GridLayout(1, 5, 10, 0));
    String[] labels = {
      t("abiertos"),
      t("criticos_activos"),
      t("resueltos_este_mes"),
      t("resolucion_media"),
      t("puntos_activos")
    };
    Object[] valores = {
      r.abiertos(),
      r.criticos(),
      r.resueltos(),
      r.horas().isPresent() ? String.format("%.1f h", r.horas().getAsDouble()) : "—",
      r.puntos().values().stream().mapToLong(n -> n).sum()
    };
    for (int n = 0; n < labels.length; n++) {
      var card = new JPanel(new MigLayout("wrap 1,insets 12"));
      card.setBackground(UIManager.getColor("TextField.background"));
      card.add(etiqueta(labels[n]));
      card.add(titulo(valores[n].toString()));
      cards.add(card);
    }
    todo.add(cards);
    var plots = new JPanel(new GridLayout(2, 2, 12, 12));
    plots.add(grafica(t("reportes_por_tipo"), r.tipos(), false, 0x0b6e8a));
    plots.add(grafica(t("barrios_con_mas_reportes"), r.barrios(), true, 0x337964));
    plots.add(grafica(t("reportes_por_mes"), r.meses(), false, 0x4269a1));
    plots.add(grafica(t("distribucion_de_prioridad"), r.prioridades(), false, 0x9c475a));
    todo.add(plots, "h 334!");
    todo.add(titulo(t("zonas_criticas") + "  (" + r.zonas().size() + ")"));
    if (r.zonas().isEmpty()) todo.add(etiqueta(t("no_hay_concentraciones_con_el_radio_actual_")));
    for (var z : r.zonas()) {
      var row = new JPanel(new MigLayout("fillx,insets 0", "[140!][160!][][]push[]"));
      row.add(etiqueta(nombre(z.tipo())));
      row.add(etiqueta(z.barrio()));
      row.add(etiqueta(z.cantidad() + t("_reportes")));
      row.add(etiqueta(t("maxima_") + z.maxima()));
      row.add(
          boton(
              t("ver_en_el_mapa"),
              () -> {
                app.f.showPage(0);
                app.zonas.setSelected(true);
                app.mapa.centrarEn(z.centro());
              }));
      todo.add(row);
    }
    todo.add(titulo(t("puntos_activos_por_barrio")));
    var tabla = new JPanel(new MigLayout("wrap 4,fillx", "[grow,fill]24[right]24[right]24[right]"));
    for (var nombre : List.of(t("barrio"), t("abiertos"), t("puntos_activos"), t("reincidencias")))
      tabla.add(etiqueta(nombre));
    r.puntos()
        .forEach(
            (k, v) -> {
              var rep = r.reincidencias().get(k);
              tabla.add(etiqueta(k.isBlank() ? t("sinBarrio") : k));
              tabla.add(etiqueta(v + rep));
              tabla.add(etiqueta(v));
              tabla.add(etiqueta(rep));
            });
    todo.add(tabla);
    todo.add(etiqueta(t("explicarReincidencias")));
    var scroll = new JScrollPane(todo);
    scroll.getVerticalScrollBar().setUnitIncrement(20);
    add(scroll);
    revalidate();
    repaint();
  }

  private ChartPanel grafica(String nombre, Map<String, Long> datos, boolean ranking, int color) {
    var dataset = new DefaultCategoryDataset();
    var stream = datos.entrySet().stream();
    if (ranking)
      stream = stream.sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(10);
    stream.forEach(x -> dataset.addValue(x.getValue(), "", nombre(x.getKey())));
    var ch =
        ChartFactory.createBarChart(
            nombre,
            "",
            "",
            dataset,
            ranking ? PlotOrientation.HORIZONTAL : PlotOrientation.VERTICAL,
            false,
            true,
            false);
    var p = ch.getCategoryPlot();
    var barras = (BarRenderer) p.getRenderer();
    barras.setBarPainter(new StandardBarPainter());
    barras.setShadowVisible(false);
    barras.setMaximumBarWidth(.25);
    barras.setSeriesPaint(0, new Color(color));
    var fg = getForeground();
    ch.setBackgroundPaint(UIManager.getColor("TextField.background"));
    ch.getTitle().setPaint(fg);
    ch.getTitle().setFont(getFont().deriveFont(Font.BOLD, 16f));
    p.setBackgroundPaint(ch.getBackgroundPaint());
    p.setOutlineVisible(false);
    p.getDomainAxis().setTickLabelPaint(fg);
    p.getRangeAxis().setTickLabelPaint(fg);
    p.getDomainAxis().setTickLabelFont(getFont().deriveFont(12f));
    p.getRangeAxis().setStandardTickUnits(org.jfree.chart.axis.NumberAxis.createIntegerTickUnits());
    var cp = new ChartPanel(ch);
    cp.setMinimumDrawHeight(105);
    cp.setPreferredSize(new Dimension(390, 200));
    return cp;
  }

  private void exportar(EstadisticasService.Informe r) {
    var fc = new JFileChooser(app.s.cfg().home.resolve("exports").toFile());
    fc.setSelectedFile(new java.io.File("informe.csv"));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    Path p = fc.getSelectedFile().toPath();
    if (!confirma(this, t("_guardar_informe_y_reemplazar_el_archivo_si_e"))) return;
    app.tasks.run(
        () -> {
          var tmp = Files.createTempFile(p.getParent(), "informe", ".tmp");
          try (var w = Files.newBufferedWriter(tmp)) {
            w.write('\ufeff');
            var csv =
                new org.apache.commons.csv.CSVPrinter(
                    w, org.apache.commons.csv.CSVFormat.RFC4180.builder().setDelimiter(';').get());
            csv.printRecord("Indicador", "Grupo", "Cantidad");
            csv.printRecord("Abiertos", "Total", r.abiertos());
            csv.printRecord("Críticos activos", "Total", r.criticos());
            csv.printRecord("Resueltos este mes", "Total", r.resueltos());
            if (r.horas().isPresent())
              csv.printRecord("Resolución media en horas", "Total", r.horas().getAsDouble());
            csv.printRecord("Zonas críticas", "Total", r.zonas().size());
            var grupos =
                List.of("Puntos activos", "Reincidencias", "Tipo", "Barrio", "Mes", "Prioridad");
            int n = 0;
            for (var m :
                List.of(
                    r.puntos(),
                    r.reincidencias(),
                    r.tipos(),
                    r.barrios(),
                    r.meses(),
                    r.prioridades())) {
              for (var x : m.entrySet())
                csv.printRecord(grupos.get(n), Intercambio.seguro(x.getKey()), x.getValue());
              n++;
            }
            csv.flush();
          }
          return Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
        },
        x -> JOptionPane.showMessageDialog(this, x.toString()));
  }
}
