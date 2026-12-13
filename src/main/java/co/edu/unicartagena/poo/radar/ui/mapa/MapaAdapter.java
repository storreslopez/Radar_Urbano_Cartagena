/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui.mapa;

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
import co.edu.unicartagena.poo.radar.ui.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.net.URI;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.swing.*;
import org.jxmapviewer.*;
import org.jxmapviewer.viewer.*;

/** Traduce coordenadas, pinta símbolos y solicita únicamente las teselas en pantalla. */
public final class MapaAdapter extends JXMapViewer implements MapaPort {
  private final TaskRunner tasks;
  private int generacion;
  private final Teselas tiles;
  private final Map<String, Teselas.Imagen> memoria =
      new LinkedHashMap<>() {
        protected boolean removeEldestEntry(Map.Entry<String, Teselas.Imagen> e) {
          return size() > 192;
        }
      };
  private List<Incidente> items = List.of();
  private Point inicio;
  private boolean modo, arrastre;
  private Coordenada punto, cursor;
  private long selected = -1;
  private Consumer<Incidente> seleccionar = i -> {};
  private Consumer<Coordenada> colocar = c -> {};
  private Consumer<String> info = s -> {};
  private final Map<Point, List<Incidente>> grupos = new LinkedHashMap<>();
  private String base = t("sin_mapa_base");

  public MapaAdapter(AppConfig cfg, Teselas tiles, TaskRunner runner) {
    this.cfg = cfg;
    this.tiles = tiles;
    radio = cfg.num("radioZona");
    tasks = runner;
    setTileFactory(new DefaultTileFactory(new OSMTileFactoryInfo()));
    setZoom(19 - (int) cfg.num("zoom"));
    setCenterPosition(new GeoPosition(cfg.num("lat"), cfg.num("lon")));
    setOverlayPainter((g, m, w, h) -> pintar(g));
    setFocusable(true);
    var mouse =
        new MouseAdapter() {
          public void mouseWheelMoved(MouseWheelEvent e) {
            zoom(-e.getWheelRotation());
          }

          public void mousePressed(MouseEvent e) {
            requestFocusInWindow();
            inicio = e.getPoint();
            arrastre = modo && punto != null && pos(punto).distance(inicio) < 20;
          }

          public void mouseDragged(MouseEvent e) {
            if (arrastre) {
              marcar(coord(e.getPoint()));
              return;
            }
            if (inicio != null) {
              var p = getCenter();
              setCenter(
                  new Point2D.Double(
                      p.getX() + inicio.x - e.getX(), p.getY() + inicio.y - e.getY()));
              inicio = e.getPoint();
            }
          }

          public void mouseMoved(MouseEvent e) {
            cursor = coord(e.getPoint());
            actualizar();
            var l = buscar(e.getPoint());
            setToolTipText(
                l == null
                    ? null
                    : "• "
                        + l.getFirst().d().titulo()
                        + " · "
                        + nombre(l.getFirst().tipo())
                        + " · "
                        + l.getFirst().d().estado());
          }

          public void mouseClicked(MouseEvent e) {
            var c = coord(e.getPoint());
            if (SwingUtilities.isRightMouseButton(e)) {
              menu(c, e);
              return;
            }
            if (e.getClickCount() == 2) {
              setCenterPosition(geo(c));
              zoom(1);
              return;
            }
            if (modo) {
              marcar(c);
              return;
            }
            var grupo = buscar(e.getPoint());
            if (grupo == null) return;
            if (grupo.size() > 1 && getZoom() >= 6) {
              setCenterPosition(geo(grupo.getFirst().d().coord()));
              zoom(2);
            } else {
              var i = grupo.getFirst();
              seleccionar(i.d().id());
              seleccionar.accept(i);
            }
          }
        };
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    addMouseWheelListener(mouse);
    tecla(
        this,
        "ENTER",
        () -> {
          if (modo && punto != null) {
            var c = punto;
            setModoRegistro(false);
            colocar.accept(c);
          }
        });
    tecla(this, "ESCAPE", () -> setModoRegistro(false));
    tecla(this, "EQUALS", () -> zoom(1));
    tecla(this, "ADD", () -> zoom(1));
    tecla(this, "PLUS", () -> zoom(1));
    tecla(this, "shift EQUALS", () -> zoom(1));
    tecla(this, "SUBTRACT", () -> zoom(-1));
    tecla(this, "MINUS", () -> zoom(-1));
    tecla(this, "0", () -> ajustarA(items));
  }

  private void menu(Coordenada c, MouseEvent e) {
    var m = new JPopupMenu();
    m.add(t("registrar_incidente_aqui")).addActionListener(x -> colocar.accept(c));
    m.add(t("copiar_coordenadas"))
        .addActionListener(
            x ->
                Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new StringSelection(c.toString()), null));
    m.add(t("abrir_en_openstreetmap"))
        .addActionListener(
            x ->
                tasks.run(
                    () -> {
                      Desktop.getDesktop()
                          .browse(
                              URI.create(
                                  "https://www.openstreetmap.org/?mlat="
                                      + c.lat()
                                      + "&mlon="
                                      + c.lon()));
                      return true;
                    },
                    a -> {}));
    m.show(this, e.getX(), e.getY());
  }

  private List<Incidente> buscar(Point p) {
    return grupos.entrySet().stream()
        .filter(a -> a.getKey().distance(p) < 17)
        .min(Comparator.comparingDouble(a -> a.getKey().distance(p)))
        .map(Map.Entry::getValue)
        .orElse(null);
  }

  private void actualizar() {
    info.accept(
        (cursor == null ? "" : cursor.toString())
            + "    ·    "
            + t("zoom_")
            + (19 - getZoom())
            + "    ·    "
            + base
            + "    ·    "
            + items.size()
            + t("_reportes")
            + (fuente.isBlank() ? "" : "    ·    " + fuente)
            + (modo ? t("_coloque_el_punto_y_pulse_enter_esc_cancela_") : ""));
  }

  private Coordenada coord(Point p) {
    var g = convertPointToGeoPosition(p);
    return new Coordenada(g.getLatitude(), ((g.getLongitude() + 540) % 360) - 180);
  }

  private GeoPosition geo(Coordenada c) {
    return new GeoPosition(Math.clamp(c.lat(), -85, 85), c.lon());
  }

  private Point pos(Coordenada c) {
    var p = convertGeoPositionToPoint(geo(c));
    return new Point((int) p.getX(), (int) p.getY());
  }

  public void refrescar() {
    radio = cfg.num("radioZona");
    generacion++;
    memoria.clear();
    repaint();
  }

  public void seleccionar(long id) {
    selected = id;
    repaint();
  }

  public void estado(Consumer<String> e) {
    info = e;
  }

  public Coordenada punto() {
    return punto;
  }

  public void marcar(Coordenada c) {
    ubicacion(c, "MAPA", null);
  }

  public void ubicacion(Coordenada c, String origen, Double metros) {
    punto = c;
    fuente = origen;
    precision = metros;
    actualizar();
    repaint();
  }

  public void centrarEn(Coordenada c) {
    setZoom(3);
    setCenterPosition(geo(c));
  }

  public void zoom(int n) {
    setZoom(Math.clamp(getZoom() - n, 0, 17));
    actualizar();
  }

  public void ajustarA(List<Incidente> l) {
    if (l.isEmpty()) return;
    var set = new HashSet<GeoPosition>();
    l.forEach(i -> set.add(geo(i.d().coord())));
    if (set.size() == 1) centrarEn(l.getFirst().d().coord());
    else zoomToBestFit(set, .8);
  }

  public void setMarcadores(List<Incidente> l) {
    items = l;
    actualizar();
    repaint();
  }

  public void alSeleccionar(Consumer<Incidente> e) {
    seleccionar = e;
  }

  public void alColocarPunto(Consumer<Coordenada> e) {
    colocar = e;
  }

  public Coordenada coordenadaBajoCursor() {
    return cursor;
  }

  public void setModoRegistro(boolean b) {
    modo = b;
    punto = null;
    setCursor(Cursor.getPredefinedCursor(b ? Cursor.CROSSHAIR_CURSOR : Cursor.DEFAULT_CURSOR));
    requestFocusInWindow();
    actualizar();
    repaint();
  }

  @Override
  protected void drawMapTiles(Graphics g, int z, Rectangle view) {
    boolean dark = com.formdev.flatlaf.FlatLaf.isLafDark();
    g.setColor(new Color(dark ? 0x192d36 : 0xe1eff0));
    g.fillRect(0, 0, getWidth(), getHeight());
    g.setFont(new Font(Font.MONOSPACED, 0, 11));
    for (int x = (-view.x % 112 + 112) % 112; x < getWidth(); x += 112) {
      g.setColor(new Color(dark ? 0x39515d : 0xc3dbdf));
      g.drawLine(x, 0, x, getHeight());
      g.setColor(new Color(dark ? 0xa8c6d0 : 0x47707b));
      g.drawString(String.format(Locale.ROOT, "%.4f°", coord(new Point(x, 0)).lon()), x + 6, 18);
    }
    for (int y = (-view.y % 112 + 112) % 112; y < getHeight(); y += 112) {
      g.setColor(new Color(dark ? 0x39515d : 0xc3dbdf));
      g.drawLine(0, y, getWidth(), y);
      g.setColor(new Color(dark ? 0xa8c6d0 : 0x47707b));
      g.drawString(String.format(Locale.ROOT, "%.4f°", coord(new Point(0, y)).lat()), 6, y + 15);
    }
    String estado = t("sin_mapa_base");
    for (int x = view.x / 256; x <= (view.x + view.width) / 256; x++)
      for (int y = view.y / 256; y <= (view.y + view.height) / 256; y++) {
        if (x < 0 || y < 0 || x >= 1 << (19 - z) || y >= 1 << (19 - z)) continue;
        String key = (19 - z) + "-" + x + "-" + y;
        if (!memoria.containsKey(key)) {
          int actual = generacion;
          memoria.put(key, null);
          tasks.run(
              () -> tiles.leer(key),
              v -> {
                if (actual != generacion) return;
                memoria.put(key, v);
                repaint();
              });
        }
        var img = memoria.get(key);
        if (img != null && img.img() != null) {
          g.drawImage(img.img(), x * 256 - view.x, y * 256 - view.y, null);
          if (img.red()) estado = t("en_linea");
          else if (estado.equals(t("sin_mapa_base"))) estado = t("cache");
        }
      }
    if (!base.equals(estado)) {
      base = estado;
      SwingUtilities.invokeLater(this::actualizar);
    }
  }

  private List<GeoCluster.Zona> zonas = List.of();
  private boolean visibles;
  private final AppConfig cfg;
  private double radio;
  private String fuente = "";
  private Double precision;
  private final List<Rectangle> usados = new ArrayList<>();

  private void rotulo(Graphics2D g, Point p, String barrio) {
    if (barrio.isBlank()) return;
    g.setFont(getFont().deriveFont(Font.BOLD, 12f));
    int w = g.getFontMetrics().stringWidth(barrio) + 16;
    for (int[] a : new int[][] {{23, -12}, {-w - 23, -12}, {-w / 2, -48}, {-w / 2, 23}}) {
      var caja = new Rectangle(p.x + a[0], p.y + a[1], w, 24);
      if (!getVisibleRect().contains(caja) || usados.stream().anyMatch(caja::intersects)) continue;
      usados.add(caja);
      g.setColor(new Color(255, 255, 255, 232));
      g.fillRoundRect(caja.x, caja.y, w, 24, 8, 8);
      g.setColor(new Color(0x164455));
      g.drawString(barrio, caja.x + 8, caja.y + 16);
      break;
    }
  }

  public void zonas(List<GeoCluster.Zona> z) {
    zonas = z;
    repaint();
  }

  public void mostrarZonas(boolean b) {
    visibles = b;
    repaint();
  }

  private void pintar(Graphics2D g) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    grupos.clear();
    if (visibles)
      for (var z : zonas) {
        Point centro = pos(z.centro());
        int r =
            (int)
                Math.max(
                    22,
                    radio
                        * Math.pow(2, 19 - getZoom())
                        / (156543 * Math.cos(Math.toRadians(z.centro().lat()))));
        g.setColor(new Color(211, 61, 79, 55));
        g.fillOval(centro.x - r, centro.y - r, r * 2, r * 2);
        g.setColor(new Color(0xae2944));
        g.drawOval(centro.x - r, centro.y - r, r * 2, r * 2);
        g.drawString("" + z.cantidad(), centro.x, centro.y - r - 3);
      }
    var cells = new LinkedHashMap<Point, List<Incidente>>();
    for (var i : items) {
      var p = pos(i.d().coord());
      if (!getVisibleRect().contains(p)) continue;
      var key =
          getZoom() >= 6
              ? cells.keySet().stream().filter(v -> p.distance(v) < 43).findFirst().orElse(p)
              : p;
      cells.computeIfAbsent(key, k -> new ArrayList<>()).add(i);
    }
    usados.clear();
    for (var cell : cells.values()) {
      Point pin = pos(cell.getFirst().d().coord());
      usados.add(new Rectangle(pin.x - 19, pin.y - 19, 38, 38));
    }
    var rotulados = new HashSet<String>();
    for (var l : cells.values()) {
      var i = l.getFirst();
      var d = i.d();
      var p = pos(d.coord());
      grupos.put(p, l);
      int x = p.x, y = p.y;
      boolean group = l.size() > 1 && getZoom() >= 6;
      if (base.equals(t("sin_mapa_base")) && rotulados.add(d.barrio())) rotulo(g, p, d.barrio());
      int r = group ? 17 : 7 + d.nivel().ordinal() * 2;
      Color color =
          new Color(
              group
                  ? 0x075a70
                  : switch (i.tipo()) {
                    case "BASURERO" -> 0x956509;
                    case "DANIO_VIAL" -> 0xb23a48;
                    default -> 0x1565c0;
                  });
      Shape shape =
          group || i.tipo().equals("INUNDACION")
              ? new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r)
              : i.tipo().equals("BASURERO")
                  ? new RoundRectangle2D.Double(x - r, y - r, 2 * r, 2 * r, 5, 5)
                  : i.tipo().equals("DANIO_VIAL")
                      ? new Polygon(new int[] {x, x - r, x + r}, new int[] {y - r, y + r, y + r}, 3)
                      : new Polygon(
                          new int[] {x, x + r, x, x - r}, new int[] {y - r, y, y + r, y}, 4);
      if (d.id() == selected) {
        g.setColor(new Color(0x008799));
        g.setStroke(new BasicStroke(3));
        g.drawOval(x - r - 7, y - r - 7, 2 * r + 14, 2 * r + 14);
      }
      g.setStroke(new BasicStroke(6));
      g.setColor(Color.WHITE);
      g.draw(shape);
      g.setColor(d.estado() == EstadoIncidente.DESCARTADO ? Color.GRAY : color);
      g.setStroke(new BasicStroke(d.prioridad() >= 80 ? 4 : 2));
      g.draw(shape);
      if (group || d.estado().activo()) g.fill(shape);
      if (!group && d.estado() == EstadoIncidente.DESCARTADO)
        g.drawLine(x - r, y + r, x + r, y - r);
      if (group) {
        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(Font.BOLD, 14f));
        String s = "" + l.size();
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y + 5);
      }
    }
    if (punto != null) {
      var p = pos(punto);
      if (precision != null && precision > 0) {
        double escala =
            156543.03392
                * Math.cos(Math.toRadians(Math.clamp(punto.lat(), -85, 85)))
                / Math.pow(2, 19 - getZoom());
        double metrosPx = Math.min(1e7, precision / escala);
        var margen =
            new Ellipse2D.Double(p.x - metrosPx, p.y - metrosPx, 2 * metrosPx, 2 * metrosPx);
        g.setColor(new Color(0, 140, 149, 48));
        g.fill(margen);
        g.setColor(new Color(0, 140, 149, 180));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(margen);
      }
      g.setColor(new Color(0x008c95));
      g.setStroke(new BasicStroke(3));
      g.drawOval(p.x - 15, p.y - 15, 30, 30);
      g.fillOval(p.x - 6, p.y - 6, 12, 12);
    }
    g.setColor(new Color(0x103744));
    g.fillRoundRect(12, getHeight() - 41, 160, 29, 10, 10);
    g.setColor(Color.WHITE);
    g.setFont(getFont().deriveFont(Font.BOLD, 13f));
    g.drawString(base, 25, getHeight() - 21);
    String attr = t("_colaboradores_de_openstreetmap");
    int w = g.getFontMetrics().stringWidth(attr) + 20;
    g.setColor(Color.WHITE);
    g.fillRect(getWidth() - w, getHeight() - 23, w, 23);
    g.setColor(new Color(0x103744));
    g.drawString(attr, getWidth() - w + 10, getHeight() - 6);
  }
}
