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
import javax.swing.table.*;
import net.miginfocom.swing.MigLayout;

/** Tabla ordenable de reportes y operaciones sobre la selección. */
final class Lista extends JPanel {
  private final JTable tabla = new JTable();
  private final JLabel total = etiqueta("");
  private final Escritorio app;
  private List<Incidente> visibles = List.of();

  Lista(Escritorio a) {
    super(new BorderLayout(0, 12));
    app = a;
    setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
    var top = new JPanel(new MigLayout("insets 0,wrap 1,fillx", "[grow,fill]"));
    var acciones = new JPanel(new MigLayout("fillx,insets 0", "[][]push[][]"));
    acciones.add(titulo(t("reportes_urbanos")));
    acciones.add(total);
    acciones.add(
        boton(
            t("ver_detalle"),
            () -> {
              var seleccion = seleccion();
              if (!seleccion.isEmpty()) app.ventana(seleccion.getFirst());
            }));
    acciones.add(
        principal(
            t("cambiar_estado"),
            () -> {
              var list = seleccion();
              if (!list.isEmpty()) app.cambiar(list);
            }));
    top.add(acciones);
    var filtros = new JPanel(new MigLayout("insets 0", "[][][][]push[]"));
    for (var origen : List.of(a.tipo, a.estado, a.prioridad, a.fechaFiltro)) {
      var copia = new JComboBox<String>(origen.getModel());
      copia.addActionListener(ev -> a.filtrar());
      filtros.add(copia);
    }
    filtros.add(
        boton(
            t("limpiar_filtros"),
            () -> {
              for (var box : List.of(a.tipo, a.estado, a.prioridad, a.fechaFiltro))
                box.setSelectedIndex(0);
              a.f.search.setText("");
              a.filtrar();
            }));
    top.add(filtros);
    add(top, BorderLayout.NORTH);
    add(new JScrollPane(tabla));
    tabla.setRowHeight(38);
    tabla.setAutoCreateRowSorter(true);
    tabla.setFillsViewportHeight(true);
    tabla.setShowHorizontalLines(true);
    tabla.setDefaultRenderer(
        Object.class,
        new DefaultTableCellRenderer() {
          public Component getTableCellRendererComponent(
              JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            putClientProperty("html.disable", true);
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            if (!sel) {
              setForeground(t.getForeground());
              setBackground(t.getBackground());
              if (t.convertColumnIndexToModel(c) == 3) {
                setForeground(Color.WHITE);
                setBackground(
                    new Color(
                        switch (visibles.get(t.convertRowIndexToModel(r)).d().nivel()) {
                          case CRITICA -> 0xa52b42;
                          case ALTA -> 0x925708;
                          case MEDIA -> 0x08677e;
                          default -> 0x386752;
                        }));
              }
            }
            return this;
          }
        });
    tabla.addMouseListener(
        new MouseAdapter() {
          public void mouseClicked(MouseEvent ev) {
            if (ev.getClickCount() == 2) abrir();
          }
        });
  }

  private List<Incidente> seleccion() {
    return Arrays.stream(tabla.getSelectedRows())
        .map(tabla::convertRowIndexToModel)
        .mapToObj(visibles::get)
        .toList();
  }

  private void abrir() {
    var l = seleccion();
    if (!l.isEmpty()) {
      var i = l.getFirst();
      app.f.showPage(0);
      app.mapa.centrarEn(i.d().coord());
      app.detalle(i);
    }
  }

  void mostrar(List<Incidente> data) {
    visibles = data;
    total.setText(data.isEmpty() ? t("sin_resultados") : data.size() + t("_reportes"));
    var model =
        new DefaultTableModel(
            new Object[] {
              t("titulo"), t("tipo"), t("barrio"), t("prioridad"), t("estado"), t("fecha_local")
            },
            0) {
          public boolean isCellEditable(int r, int c) {
            return false;
          }
        };
    for (var i : data) {
      var d = i.d();
      model.addRow(
          new Object[] {
            d.titulo(),
            nombre(i.tipo()),
            d.barrio(),
            d.nivel() + "  " + d.prioridad(),
            d.estado().toString(),
            fecha(d.creado())
          });
    }
    tabla.setModel(model);
    var cols = tabla.getColumnModel();
    int[] widths = {305, 115, 125, 125, 135, 155};
    for (int k = 0; k < widths.length; k++) cols.getColumn(k).setPreferredWidth(widths[k]);
    var sorter = new TableRowSorter<>(model);
    sorter.setComparator(
        3, Comparator.comparingInt(o -> Integer.parseInt(o.toString().split("  ")[1])));
    sorter.setComparator(
        5,
        Comparator.comparing(
            o ->
                LocalDateTime.parse(
                    o.toString(),
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm"))));
    tabla.setRowSorter(sorter);
  }
}
