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
import co.edu.unicartagena.poo.radar.location.*;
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

/** Editor no modal de un incidente, con plantilla dinámica y localización ajustable. */
public final class Formulario extends JDialog {
  private final Escritorio app;
  private final Incidente previo;
  private final MapaPort mini;
  private final String uuid;
  private final JTextField titulo = new JTextField(),
      referencia = new JTextField(),
      lat = new JTextField(),
      lon = new JTextField();
  private final JTextArea descripcion = new JTextArea(3, 20);
  private final JComboBox<String> tipo = new JComboBox<>(), barrio = new JComboBox<>();
  private final JSlider severidad = new JSlider(1, 5, 3);
  private final JPanel campos = new JPanel(new MigLayout("insets 0,wrap 2,fillx", "[][grow,fill]"));
  private final Map<String, JComponent> inputs = new LinkedHashMap<>();
  private final JLabel error = etiqueta(" "), imagen = etiqueta(""), origen = etiqueta("");
  private String fuente;
  private Double precision;
  private Path archivo;
  private Coordenada posicion;
  private final JButton guardar = principal(t("guardar_reporte"), this::guardar);

  public Formulario(
      Escritorio app, Incidente previo, Coordenada c, MapaPort mini, List<String> barrios) {
    super(app.f, previo == null ? t("registrar_incidente") : t("editar_incidente"), false);
    this.app = app;
    this.previo = previo;
    this.mini = mini;
    uuid = previo == null ? UUID.randomUUID().toString() : previo.d().uuid();
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    var iz = new JPanel(new MigLayout("wrap 2,fillx,insets 18,gap 10", "[118:130:150][grow,fill]"));
    var de = new JPanel(new MigLayout("wrap 2,fillx,insets 18,gap 10", "[grow,fill][grow,fill]"));
    iz.add(titulo(getTitle()), "span 2");
    app.s.tipos().claves().forEach(k -> tipo.addItem(nombre(k)));
    tipo.addActionListener(e -> plantilla());
    iz.add(etiqueta(t("tipo")));
    iz.add(tipo);
    iz.add(etiqueta(t("titulo")));
    iz.add(titulo);
    iz.add(etiqueta(t("severidad")));
    severidad.setMajorTickSpacing(1);
    severidad.setPaintLabels(true);
    severidad.setSnapToTicks(true);
    iz.add(severidad);
    iz.add(etiqueta(t("descripcion")));
    descripcion.setLineWrap(true);
    iz.add(new JScrollPane(descripcion));
    iz.add(campos, "span 2,growx");
    iz.add(boton(t("adjuntar_foto"), this::foto));
    iz.add(imagen, "h 96!");
    iz.add(etiqueta(t("evite_fotografiar_rostros_o_placas_de_vehicul")), "span 2");
    de.add(titulo(t("ubicacion")));
    de.add(
        boton(
            t("mi_ubicacion_"),
            () ->
                app.ubicaciones.elegir(
                    (Component) mini, p -> usar(p.coord(), p.fuente(), p.metros()))),
        "right");
    de.add((Component) mini, "span 2,h 220!,growx");
    mini.setModoRegistro(true);
    mini.alColocarPunto(
        p -> {
          usar(p, "MAPA", null);
          mini.setModoRegistro(true);
          mini.marcar(p);
        });
    de.add(
        boton(
            t("usar_punto_del_mapa"),
            () -> {
              if (mini.punto() != null) usar(mini.punto(), "MAPA", null);
            }),
        "span 2");
    de.add(etiqueta(t("latitud")));
    de.add(etiqueta(t("longitud")));
    de.add(lat);
    de.add(lon);
    de.add(origen, "span 2");
    de.add(etiqueta(t("barrio")));
    de.add(etiqueta(t("referencia")));
    barrio.setRenderer(
        new DefaultListCellRenderer() {
          public Component getListCellRendererComponent(
              JList<?> l, Object value, int index, boolean selected, boolean focus) {
            putClientProperty("html.disable", true);
            return super.getListCellRendererComponent(l, value, index, selected, focus);
          }
        });
    barrio.setEditable(true);
    barrio.addItem("");
    barrios.forEach(barrio::addItem);
    de.add(barrio);
    de.add(referencia);
    var cuerpo = new JPanel(new GridLayout(1, 2));
    cuerpo.add(iz);
    cuerpo.add(de);
    add(new JScrollPane(cuerpo));
    var pie = new JPanel(new MigLayout("insets 10 20,fillx", "[grow,fill][][]"));
    error.setForeground(new Color(0xc92d34));
    pie.add(error);
    pie.add(boton(t("cancelar"), this::dispose));
    pie.add(guardar);
    add(pie, BorderLayout.SOUTH);
    if (previo != null) {
      var d = previo.d();
      tipo.setSelectedItem(nombre(previo.tipo()));
      tipo.setEnabled(false);
      titulo.setText(d.titulo());
      descripcion.setText(d.descripcion());
      severidad.setValue(d.severidad());
      referencia.setText(d.referencia());
      barrio.setSelectedItem(d.barrio());
      usar(d.coord(), d.fuente(), d.precision());
      if (!d.foto().isEmpty()) app.tasks.run(() -> app.fotos.miniatura(d.foto()), this::vista);
    } else usar(c, "MAPA", null);
    plantilla();
    tecla(getRootPane(), "control S", this::guardar);
    tecla(getRootPane(), "ESCAPE", this::dispose);
    getRootPane().setDefaultButton(guardar);
    var espacio = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    setSize(Math.min(1000, espacio.width), Math.min(715, espacio.height));
    setLocationRelativeTo(app.f);
  }

  void usar(Coordenada c, String fuente, Double metros) {
    posicion = c;
    this.fuente = fuente;
    precision = metros;
    lat.setText("" + c.lat());
    lon.setText("" + c.lon());
    origen.setText(
        fuente + "  ·  " + (metros == null ? t("precision_sin_informar") : metros + " m"));
    mini.centrarEn(c);
    mini.ubicacion(c, fuente, metros);
  }

  private TipoIncidenciaRegistry.Tipo actual() {
    return app.s.tipos().tipo(new ArrayList<>(app.s.tipos().claves()).get(tipo.getSelectedIndex()));
  }

  private void plantilla() {
    campos.removeAll();
    inputs.clear();
    inputs.put("titulo", titulo);
    inputs.put("descripcion", descripcion);
    inputs.put("coord", lat);
    for (var field : actual().campos()) {
      String k = field.clave(), v = previo == null ? actual().inicial().get(k) : previo.valor(k);
      JComponent fieldUi;
      if (field.max() == 0) {
        var b = new JCheckBox();
        b.setSelected("1".equals(v));
        fieldUi = b;
      } else if (field.max() < 0) {
        var b = new JComboBox<>(field.opciones());
        b.setSelectedItem(v);
        fieldUi = b;
      } else fieldUi = new JTextField(v);
      inputs.put(k, fieldUi);
      campos.add(etiqueta(Textos.t("campo." + k)));
      campos.add(fieldUi);
    }
    campos.revalidate();
    campos.repaint();
  }

  private void vista(java.awt.image.BufferedImage img) {
    imagen.setIcon(
        new ImageIcon(
            img.getScaledInstance(
                -1,
                Math.max(1, Math.min(90, 220 * img.getHeight() / img.getWidth())),
                Image.SCALE_SMOOTH)));
  }

  private void foto() {
    var fc = new JFileChooser();
    if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
    Path p = fc.getSelectedFile().toPath();
    app.tasks.run(
        () -> app.fotos.leer(p, 190),
        img -> {
          archivo = p;
          vista(img);
          app.tasks.run(
              () -> new ExifLocationProvider(p).localizar(),
              l -> {
                if (!l.isEmpty()
                    && confirma(this, t("_usar_la_ubicacion_de_la_foto_") + l.getFirst()))
                  usar(l.getFirst().coord(), "EXIF", l.getFirst().metros());
              });
        });
  }

  private void guardar() {
    if (!guardar.isEnabled()) return;
    inputs.values().forEach(c -> c.putClientProperty("JComponent.outline", null));
    try {
      String[] parts = lat.getText().trim().split(",\\s*");
      if (parts.length == 2) {
        lat.setText(parts[0]);
        lon.setText(parts[1]);
      }
      var c = new Coordenada(Double.parseDouble(lat.getText()), Double.parseDouble(lon.getText()));
      if (!c.equals(posicion)) usar(c, new ManualProvider(c).localizar().getFirst().fuente(), null);
      var m = actual().inicial();
      for (String k : m.keySet())
        m.put(
            k,
            switch (inputs.get(k)) {
              case JCheckBox b -> b.isSelected() ? "1" : "0";
              case JComboBox<?> b -> b.getSelectedItem().toString();
              case JTextField b -> b.getText().trim().replace(',', '.');
              default -> "";
            });
      var factory = actual().fabrica();
      var i = factory.apply(datos(c, previo == null ? "" : previo.d().foto()), m);
      ValidadorIncidente.validar(i, app.s.tipos());
      if (!app.s.ciudad().contiene(c)
          && !confirma(this, t("punto_fuera_de_cartagena_desea_continuar_"))) return;
      guardar.setEnabled(false);
      Path adjunto = archivo;
      app.tasks.run(
          () -> {
            try {
              var d = i.d();
              if (adjunto != null) {
                String foto = app.fotos.guardar(adjunto);
                d =
                    new Datos(
                        d.id(),
                        d.uuid(),
                        d.titulo(),
                        d.descripcion(),
                        c,
                        d.precision(),
                        d.fuente(),
                        d.barrio(),
                        d.referencia(),
                        d.severidad(),
                        d.estado(),
                        d.area(),
                        d.prioridad(),
                        foto,
                        d.creado(),
                        d.actualizado(),
                        d.resuelto(),
                        d.demo(),
                        d.origen());
              }
              return app.s.guardar(i.con(d), true);
            } finally {
              SwingUtilities.invokeLater(() -> guardar.setEnabled(true));
            }
          },
          x -> {
            dispose();
            app.cargar();
            app.mapa.centrarEn(x.d().coord());
            app.mapa.ubicacion(x.d().coord(), x.d().fuente(), x.d().precision());
            app.detalle(x);
          });
    } catch (ValidationException e) {
      fallo(e.campo, e.getMessage());
    } catch (IllegalArgumentException e) {
      fallo("coord", t("revise_la_latitud_y_la_longitud_"));
    }
  }

  private void fallo(String k, String msg) {
    error.setText(msg);
    var ctrl = inputs.getOrDefault(k, lat);
    ctrl.putClientProperty("JComponent.outline", "error");
    ctrl.requestFocusInWindow();
  }

  private Datos datos(Coordenada c, String foto) {
    var d = previo == null ? null : previo.d();
    var now = Instant.now();
    return new Datos(
        d == null ? 0 : d.id(),
        uuid,
        titulo.getText().strip(),
        descripcion.getText(),
        c,
        precision,
        fuente,
        barrio.getEditor().getItem().toString().strip(),
        referencia.getText(),
        severidad.getValue(),
        d == null ? EstadoIncidente.NUEVO : d.estado(),
        d == null ? "" : d.area(),
        0,
        foto,
        d == null ? now : d.creado(),
        now,
        d == null ? null : d.resuelto(),
        d != null && d.demo(),
        d == null ? "LOCAL" : d.origen());
  }
}
