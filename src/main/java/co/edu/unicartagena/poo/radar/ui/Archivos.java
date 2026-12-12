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

/** Asistente de intercambio con validación previa y confirmación independiente. */
public final class Archivos extends JPanel {
  private final Escritorio app;
  private final Intercambio io;
  private final Respaldos backup;
  private final JTextArea resumen = new JTextArea();
  private final JComboBox<String> formato =
      new JComboBox<>(new String[] {"CSV", "GeoJSON", "JSON"});
  private final JCheckBox filtro = new JCheckBox(t("solo_reportes_visibles"), true);
  private final JButton confirmar = principal(t("confirmar_importacion"), this::insertar);
  private final JButton completar = boton(t("completar_detalles"), this::completar);
  private List<Intercambio.Fila> filas = List.of();

  public Archivos(Escritorio app, Intercambio io, Respaldos backup) {
    super(new MigLayout("wrap 1,fill,insets 24,gap 16", "[grow,fill]", "[][][][grow,fill][][]"));
    this.app = app;
    this.io = io;
    this.backup = backup;
    add(titulo(t("importar_y_exportar")));
    add(etiqueta(t("1_seleccione_el_formato_y_la_operacion")));
    var acciones = new JPanel(new MigLayout("fillx,insets 0", "[][]push[][]"));
    acciones.add(formato);
    acciones.add(filtro);
    acciones.add(boton(t("importar_archivo"), this::abrir));
    acciones.add(principal(t("exportar"), this::exportar));
    add(acciones);
    resumen.setEditable(false);
    resumen.setMargin(new Insets(18, 18, 18, 18));
    resumen.setText(t("2_aqui_apareceran_la_vista_previa_y_el_result"));
    add(new JScrollPane(resumen), "grow");
    var controls = new JPanel(new FlowLayout(2));
    controls.add(completar);
    controls.add(confirmar);
    completar.setEnabled(false);
    confirmar.setEnabled(false);
    add(controls);
    var pie = new JPanel(new MigLayout("fillx,insets 8", "[]push[][]"));
    pie.add(titulo(t("respaldo_local")));
    pie.add(boton(t("crear_zip"), () -> app.tasks.run(backup::crear, this::resultado)));
    pie.add(boton(t("restaurar_zip"), this::restaurar));
    add(pie);
    tecla(app.f.getRootPane(), "control E", this::exportar);
  }

  private void resultado(Object x) {
    filas = List.of();
    resumen.setText(t("operacion_completada") + "\n" + x);
    completar.setEnabled(false);
    confirmar.setEnabled(false);
  }

  private String extension() {
    return formato.getSelectedItem().toString().toLowerCase(Locale.ROOT);
  }

  private void exportar() {
    String ext = extension();
    var items = filtro.isSelected() ? app.visibles : app.items;
    if (items.isEmpty()) {
      resumen.setText(t("sin_resultados"));
      return;
    }
    var fc = new JFileChooser(app.s.cfg().home.resolve("exports").toFile());
    fc.setSelectedFile(new java.io.File("radar." + ext));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    var archivo = fc.getSelectedFile().toPath();
    if (!confirma(
        this,
        t("exportar_")
            + items.size()
            + t("_reportes_a_")
            + archivo.getFileName()
            + t("_se_reemplazara_si_existe_")
            + "\n"
            + items.stream()
                .limit(4)
                .map(i -> i.d().titulo())
                .collect(java.util.stream.Collectors.joining("\n")))) return;
    app.tasks.run(() -> io.exportar(archivo, ext, items), this::resultado);
  }

  private void abrir() {
    String ext = extension();
    if (ext.equals("json")) {
      JOptionPane.showMessageDialog(this, t("json_contiene_el_historial_completo_seleccion"));
      return;
    }
    var fc = new JFileChooser();
    if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
    var p = fc.getSelectedFile().toPath();
    filas = List.of();
    informe();
    app.tasks.run(
        () -> io.validar(p, ext),
        l -> {
          filas = new ArrayList<>(l);
          informe();
        });
  }

  private void informe() {
    long validas = filas.stream().filter(Intercambio.Fila::valida).count(),
        faltan = filas.stream().filter(x -> x.item() != null && !x.valida()).count();
    var sb =
        new StringBuilder(
            t("validas_")
                + validas
                + t("_incompletas_")
                + faltan
                + t("_rechazadas_")
                + (filas.size() - validas - faltan)
                + "\n\n");
    for (var x : filas)
      sb.append(x.numero())
          .append("   ")
          .append(x.item() == null ? "" : x.item().d().titulo())
          .append("   ")
          .append(x.valida() ? t("valida") : x.motivo())
          .append("\n");
    resumen.setText(sb.toString());
    resumen.setCaretPosition(0);
    confirmar.setEnabled(validas > 0);
    completar.setEnabled(faltan > 0);
  }

  private void completar() {
    for (int idx = 0; idx < filas.size(); idx++) {
      var x = filas.get(idx);
      if (x.item() == null || x.valida()) continue;
      var i = x.item();
      var m = new LinkedHashMap<>(i.detalle());
      var controles = new LinkedHashMap<String, JComponent>();
      var p = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
      p.add(etiqueta(i.d().titulo()), "span 2");
      for (var c : app.s.tipos().tipo(i.tipo()).campos()) {
        p.add(etiqueta(Textos.t("campo." + c.clave())));
        JComponent control =
            c.max() < 0
                ? new JComboBox<>(c.opciones())
                : c.max() == 0 ? new JCheckBox() : new JTextField(12);
        p.add(control);
        controles.put(c.clave(), control);
      }
      if (JOptionPane.showConfirmDialog(
              this, p, t("completar_detalles"), JOptionPane.OK_CANCEL_OPTION)
          != 0) break;
      controles.forEach(
          (k, c) ->
              m.put(
                  k,
                  c instanceof JTextField t
                      ? t.getText()
                      : c instanceof JCheckBox b
                          ? b.isSelected() ? "1" : "0"
                          : ((JComboBox<?>) c).getSelectedItem().toString()));
      var listo = app.s.tipos().tipo(i.tipo()).fabrica().apply(i.d(), m);
      try {
        ValidadorIncidente.validar(listo, app.s.tipos());
        filas.set(idx, new Intercambio.Fila(x.numero(), listo, ""));
      } catch (ValidationException ex) {
        app.f.error(ex);
        break;
      }
    }
    informe();
  }

  private void insertar() {
    var copia = List.copyOf(filas);
    boolean fuera =
        copia.stream().anyMatch(x -> x.valida() && !app.s.ciudad().contiene(x.item().d().coord()));
    if (!confirma(
        this,
        fuera
            ? t("hay_puntos_fuera_de_cartagena_incluir_todas_l")
            : t("_insertar_unicamente_las_filas_validas_"))) return;
    app.tasks.run(
        () -> io.confirmar(copia, fuera),
        n -> {
          resultado(n + t("_reportes"));
          app.cargar();
        });
  }

  private void restaurar() {
    var fc = new JFileChooser(app.s.cfg().home.resolve("backups").toFile());
    if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION
        || !confirma(this, t("_reemplazar_la_base_y_las_fotos_por_el_conten"))) return;
    var p = fc.getSelectedFile().toPath();
    app.tasks.run(
        () -> {
          backup.restaurar(p);
          return p;
        },
        x -> {
          resultado(x);
          app.lateral.removeAll();
          app.cargar();
        });
  }
}
