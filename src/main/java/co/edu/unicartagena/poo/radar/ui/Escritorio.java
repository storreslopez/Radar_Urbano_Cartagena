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

/** Espacio de trabajo compartido por mapa y consultas. */
public final class Escritorio {
  final Ubicaciones ubicaciones;
  final FotoService fotos;
  final Supplier<MapaPort> mini;
  final Estadisticas stats;
  final Lista lista;
  List<Incidente> visibles = List.of();
  final JComboBox<String> fechaFiltro =
      new JComboBox<>(
          new String[] {
            t("todas_las_fechas"), t("ultimos_7_dias"), t("ultimos_30_dias"), t("ultimos_90_dias")
          });
  final MainFrame f;
  final IncidenteService s;
  final TaskRunner tasks;
  final MapaPort mapa;
  final MapaPresenter presenter;
  List<Incidente> items = List.of();
  final JPanel panel = new JPanel(new BorderLayout()), lateral = new JPanel(new BorderLayout());
  final JCheckBox zonas = new JCheckBox(t("zonas_criticas"));
  final JLabel aviso = etiqueta("");
  final JComboBox<String> tipo = new JComboBox<>(),
      estado = new JComboBox<>(),
      prioridad = new JComboBox<>();

  public Escritorio(
      MainFrame f,
      IncidenteService s,
      TaskRunner tasks,
      MapaPort mapa,
      FotoService fotos,
      Supplier<MapaPort> mini,
      Ubicaciones ubicaciones,
      co.edu.unicartagena.poo.radar.location.Geocodificador geo,
      Teselas tiles) {
    this.ubicaciones = ubicaciones;
    f.locate.addActionListener(
        e ->
            ubicaciones.elegir(
                f.locate,
                p -> {
                  if (!s.ciudad().contiene(p.coord())
                      && !confirma(f, t("_usar_el_punto_fuera_de_cartagena_"))) return;
                  f.showPage(0);
                  mapa.centrarEn(p.coord());
                  mapa.ubicacion(p.coord(), p.fuente(), p.metros());
                  tasks.run(
                      s.repo()::barrios,
                      b -> {
                        var form = new Formulario(this, null, p.coord(), mini.get(), b);
                        form.usar(p.coord(), p.fuente(), p.metros());
                        form.setVisible(true);
                      });
                }));
    this.fotos = fotos;
    this.mini = mini;
    this.f = f;
    this.s = s;
    this.tasks = tasks;
    this.mapa = mapa;
    presenter = new MapaPresenter(mapa, tasks, s.repo());
    mapa.estado(f.status::setText);
    var bar = new JPanel(new MigLayout("insets 12 16, gap 10", "[]push[][][]"));
    bar.add(principal(t("_registrar_incidente"), () -> mapa.setModoRegistro(true)), "split 2");
    bar.add(titulo(t("mapa_de_incidentes")));
    bar.add(boton("−", () -> mapa.zoom(-1)));
    bar.add(boton("+", () -> mapa.zoom(1)));
    bar.add(boton(t("ajustar"), () -> mapa.ajustarA(visibles)));
    tipo.addItem(t("todos_los_tipos"));
    s.tipos().claves().forEach(k -> tipo.addItem(nombre(k)));
    estado.addItem(t("visibles"));
    for (var e : EstadoIncidente.values()) estado.addItem(e.toString());
    prioridad.addItem(t("prioridad"));
    for (var e : NivelPrioridad.values()) prioridad.addItem(e.name());
    bar.add(tipo, "newline,split 3");
    bar.add(estado);
    bar.add(prioridad);
    bar.add(fechaFiltro, "span 3,split 2");
    bar.add(aviso, "right");
    stats = new Estadisticas(this);
    f.page(2, stats);
    lista = new Lista(this);
    f.page(1, lista);
    for (var c : List.of(tipo, estado, prioridad, fechaFiltro)) c.addActionListener(e -> filtrar());
    panel.add(bar, BorderLayout.NORTH);
    panel.add((Component) mapa);
    panel.add(lateral, BorderLayout.EAST);
    var ley = new JPanel(new FlowLayout(0, 18, 10));
    for (String text : new String[] {t("_basurero"), t("_inundacion"), t("_dano_vial")}) {
      var l = etiqueta(text);
      l.setForeground(
          new Color(
              com.formdev.flatlaf.FlatLaf.isLafDark()
                  ? 0xbcdfe6
                  : text.startsWith("■") ? 0x815708 : text.startsWith("●") ? 0x1565c0 : 0xb23a48));
      UIManager.addPropertyChangeListener(
          ev -> {
            if ("lookAndFeel".equals(ev.getPropertyName()))
              l.setForeground(
                  new Color(
                      com.formdev.flatlaf.FlatLaf.isLafDark()
                          ? text.startsWith("■")
                              ? 0xe9c05b
                              : text.startsWith("●") ? 0x80c0ff : 0xff8e9c
                          : text.startsWith("■")
                              ? 0x765208
                              : text.startsWith("●") ? 0x145899 : 0xa12f41));
          });
      ley.add(l);
    }

    zonas.addItemListener(x -> mapa.mostrarZonas(zonas.isSelected()));
    ley.add(zonas);
    panel.add(ley, BorderLayout.SOUTH);
    mapa.alColocarPunto(c -> editar(null, c));
    tecla(
        f.getRootPane(),
        "N",
        () -> {
          f.showPage(0);
          mapa.setModoRegistro(true);
        });
    f.page(0, panel);
    f.search.addActionListener(
        e -> {
          filtrar();
          String q = f.search.getText().strip();
          if (!q.isEmpty()
              && Boolean.parseBoolean(s.cfg().get("geocodificar"))
              && items.stream().noneMatch(i -> i.d().barrio().equalsIgnoreCase(q)))
            tasks.run(
                () -> geo.buscar(q, s.cfg(), tiles),
                c -> {
                  mapa.centrarEn(c);
                  mapa.marcar(c);
                });
          else
            items.stream()
                .filter(i -> i.d().barrio().equalsIgnoreCase(q))
                .findFirst()
                .ifPresent(i -> mapa.centrarEn(i.d().coord()));
        });
    presenter.observar(this::mostrarFiltrados, this::detalle);
    tecla(
        f.getRootPane(),
        "F5",
        () -> {
          mapa.refrescar();
          cargar();
        });
    tecla(panel, "F", () -> f.search.requestFocusInWindow());
    tecla(f.getRootPane(), "control F", () -> f.search.requestFocusInWindow());
    cargar();
  }

  public void cargar() {
    presenter.cargar(
        data -> {
          items = data;
          filtrar();
          stats.cargar(data);
        });
  }

  void filtrar() {
    String q = f.search.getText().toLowerCase(Locale.ROOT).strip();
    var corte =
        Instant.now()
            .minus(Duration.ofDays(new int[] {1000000, 7, 30, 90}[fechaFiltro.getSelectedIndex()]));
    var especialidad =
        tipo.getSelectedIndex() == 0
            ? null
            : new ArrayList<>(s.tipos().claves()).get(tipo.getSelectedIndex() - 1);
    var estadoElegido =
        estado.getSelectedIndex() == 0
            ? null
            : EstadoIncidente.values()[estado.getSelectedIndex() - 1];
    var nivel =
        prioridad.getSelectedIndex() == 0
            ? null
            : NivelPrioridad.values()[prioridad.getSelectedIndex() - 1];
    presenter.filtrar(
        items, new MapaPresenter.Filtro(q, especialidad, estadoElegido, nivel, corte));
  }

  private void mostrarFiltrados(List<Incidente> data) {
    visibles = data;
    lista.mostrar(data);
    aviso.setText(
        data.isEmpty()
            ? t("sin_resultados")
            : data.stream().anyMatch(i -> i.d().demo()) ? t("datos_de_demostracion") : "");
  }

  void editar(Incidente i, Coordenada c) {
    tasks.run(s.repo()::barrios, b -> new Formulario(this, i, c, mini.get(), b).setVisible(true));
  }

  void detalle(Incidente i) {
    presentarDetalle(i, null);
  }

  void ventana(Incidente i) {
    var dialog = new JDialog(f, t("ver_detalle"), false);
    dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    presentarDetalle(i, dialog);
    dialog.setSize(435, Math.min(730, f.getHeight()));
    dialog.setLocationRelativeTo(f);
    dialog.setVisible(true);
  }

  private void presentarDetalle(Incidente i, JDialog dialog) {
    var d = i.d();
    if (dialog == null) {
      mapa.seleccionar(d.id());
      lateral.removeAll();
    }
    var body = new JPanel(new MigLayout("wrap 1,fillx,insets 16,gap 10", "[205!,fill]"));
    body.add(
        boton(
            t("cerrar_detalle"),
            () -> {
              if (dialog != null) {
                dialog.dispose();
                return;
              }
              lateral.removeAll();
              panel.revalidate();
              panel.repaint();
            }));
    body.add(titulo(nombre(i.tipo())));
    var name = new JTextArea(d.titulo(), 2, 14);
    name.setLineWrap(true);
    name.setWrapStyleWord(true);
    name.setEditable(false);
    body.add(name);
    body.add(etiqueta(d.estado() + "   ·   " + d.nivel() + " " + d.prioridad()));
    body.add(etiqueta(d.coord()));
    body.add(etiqueta(d.barrio() + "  ·  " + fecha(d.creado())));
    body.add(
        etiqueta(
            d.fuente()
                + "   ± "
                + (d.precision() == null ? "—" : d.precision() + " m")
                + "   ·   "
                + d.origen()));
    if (!d.foto().isBlank()) {
      var img = etiqueta("");
      body.add(img);
      tasks.run(() -> fotos.miniatura(d.foto()), v -> img.setIcon(new ImageIcon(v)));
    }
    body.add(
        boton(
            t("centrar_en_el_mapa"),
            () -> {
              if (dialog != null) {
                dialog.dispose();
                f.showPage(0);
                detalle(i);
              }
              mapa.centrarEn(d.coord());
            }));
    body.add(
        boton(
            t("editar"),
            () -> {
              if (dialog != null) dialog.dispose();
              editar(i, d.coord());
            }));
    if (!d.estado().siguientes().isEmpty())
      body.add(
          principal(
              t("cambiar_estado"),
              () -> {
                if (dialog != null) dialog.dispose();
                cambiar(List.of(i));
              }));
    var texto = new JTextArea(4, 15);
    texto.setEditable(false);
    texto.setLineWrap(true);
    texto.setWrapStyleWord(true);
    texto.setOpaque(false);
    texto.setText(d.descripcion() + "\n" + d.referencia() + "\n" + d.area());
    body.add(texto);
    body.add(etiqueta(t("severidad") + "   " + d.severidad() + " / 5"));
    body.add(etiqueta(t("ultimaEdicion") + "   " + fecha(d.actualizado())));
    if (d.resuelto() != null)
      body.add(etiqueta(t("fechaResolucion") + "   " + fecha(d.resuelto())));
    var uuid = new JTextField(d.uuid());
    uuid.setEditable(false);
    uuid.setCaretPosition(0);
    body.add(etiqueta("UUID"));
    body.add(uuid);
    for (var field : s.tipos().tipo(i.tipo()).campos())
      body.add(
          etiqueta(
              Textos.t("campo." + field.clave())
                  + "   "
                  + (field.max() == 0
                      ? (i.si(field.clave()) ? t("si") : t("no"))
                      : i.valor(field.clave()))));
    body.add(
        boton(
            t("abrir_en_openstreetmap"),
            () ->
                tasks.run(
                    () -> {
                      Desktop.getDesktop()
                          .browse(
                              java.net.URI.create(
                                  "https://www.openstreetmap.org/?mlat="
                                      + d.coord().lat()
                                      + "&mlon="
                                      + d.coord().lon()));
                      return true;
                    },
                    v -> {})));
    tasks.run(
        () -> s.cerca(i),
        l -> {
          body.add(titulo(t("cercanos") + " (" + l.size() + ")"));
          for (var x : l)
            body.add(
                boton(
                    "#"
                        + x.d().id()
                        + "  ·  "
                        + Math.round(Haversine.metros(x.d().coord(), d.coord()))
                        + " m",
                    () -> {
                      if (dialog != null) {
                        dialog.dispose();
                        ventana(x);
                      } else detalle(x);
                    }));
          body.revalidate();
        });
    tasks.run(
        () -> s.repo().historial(d.id()),
        l -> {
          body.add(titulo(t("historial")));
          for (var x : l) {
            body.add(etiqueta(fecha(x.fecha()) + "  " + x.nuevo()));
            var note = new JTextArea(x.nota());
            note.setEditable(false);
            note.setCaretPosition(0);
            note.setOpaque(false);
            note.setLineWrap(true);
            note.setWrapStyleWord(true);
            body.add(note);
          }
          body.revalidate();
          SwingUtilities.invokeLater(() -> body.scrollRectToVisible(new Rectangle(0, 0, 1, 1)));
        });
    var scroll = new JScrollPane(body);
    scroll.setPreferredSize(new Dimension(310, 450));
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    if (dialog != null) {
      dialog.add(scroll);
      return;
    }
    lateral.add(scroll);
    panel.revalidate();
    panel.repaint();
  }

  void cambiar(List<Incidente> reports) {
    var d = reports.getFirst().d();
    var destinos = new ArrayList<>(d.estado().siguientes());
    for (var i : reports) destinos.retainAll(i.d().estado().siguientes());
    if (destinos.isEmpty()) {
      JOptionPane.showMessageDialog(f, t("no_hay_cambios_permitidos_en_comun_"));
      return;
    }
    tasks.run(
        s.repo()::entidades,
        areas -> {
          var destino = new JComboBox<>(destinos.toArray(EstadoIncidente[]::new));
          var area = new JComboBox<String>();
          area.addItem("");
          areas.keySet().forEach(area::addItem);
          var entidad = etiqueta("");
          area.addActionListener(
              e -> entidad.setText(areas.getOrDefault(area.getSelectedItem(), "")));
          area.setSelectedItem(d.area());
          var nota = new JTextField(25);
          if (JOptionPane.showConfirmDialog(
                  f,
                  new Object[] {
                    t("nuevo_estado"),
                    destino,
                    t("area_responsable"),
                    area,
                    entidad,
                    t("motivo_o_nota"),
                    nota
                  },
                  t("cambiar_estado"),
                  JOptionPane.OK_CANCEL_OPTION)
              != 0) return;
          var fin = (EstadoIncidente) destino.getSelectedItem();
          String texto = nota.getText(), asignada = (String) area.getSelectedItem();
          tasks.run(
              () ->
                  s.repo()
                      .transaccion(
                          () -> {
                            for (var i : reports) s.cambiar(i.d().id(), fin, texto, asignada);
                            return s.repo().findById(d.id()).orElseThrow();
                          }),
              x -> {
                cargar();
                detalle(x);
              });
        });
  }
}
