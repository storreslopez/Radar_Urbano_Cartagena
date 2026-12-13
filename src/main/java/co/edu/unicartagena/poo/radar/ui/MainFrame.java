/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;

import static co.edu.unicartagena.poo.radar.ui.Textos.t;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;

/** Contenedor principal con navegación persistente. */
public final class MainFrame extends JFrame {
  private final CardLayout cards = new CardLayout();
  private final JPanel content = new JPanel(cards);
  private final java.util.List<JToggleButton> tabs = new ArrayList<>();
  public final JTextField search = new JTextField(18);
  public final JButton locate = new JButton(t("mi_ubicacion_")), help = new JButton(t("acerca_de"));
  public final JLabel status = new JLabel(t("listo"));
  private final JLabel loading = new JLabel(t("_procesando_"), SwingConstants.CENTER);

  public MainFrame(Runnable theme) {
    super(t("radar_urbano_cartagena"));
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    var espacio = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    setSize(Math.min(1280, espacio.width), Math.min(800, espacio.height));
    setMinimumSize(new Dimension(Math.min(1024, espacio.width), Math.min(680, espacio.height)));
    setLocationRelativeTo(null);
    var top = new JPanel(new MigLayout("insets 14 20, gap 12", "[]push[240!][]16[][]"));
    var title = new JLabel(getTitle(), new FlatSVGIcon("radar.svg"), 0);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
    top.add(title);
    search.putClientProperty("JTextField.placeholderText", t("buscar_incidente_o_barrio"));
    top.add(search, "growx");
    top.add(locate);
    var toggle = new JButton(t("cambiar_tema"));
    toggle.addActionListener(e -> theme.run());
    top.add(toggle);
    top.add(help);
    add(top, BorderLayout.NORTH);
    var nav = new JPanel(new MigLayout("wrap 1,fillx,insets 12 10,gap 8", "[grow,fill]"));
    nav.setBackground(new Color(0x103744));
    var group = new ButtonGroup();
    for (String n :
        new String[] {
          t("mapa"), t("lista"), t("estadisticas"), t("archivos"), t("configuracion")
        }) {
      int i = tabs.size();
      var b = new JToggleButton(n, new FlatSVGIcon("nav" + i + ".svg"));
      b.setMnemonic("MLEAC".charAt(i));
      b.setHorizontalAlignment(2);
      b.setIconTextGap(10);
      b.putClientProperty(
          "FlatLaf.style",
          "background: #103744; foreground: #FFFFFF; selectedBackground: #0B6E8A;"
              + " selectedForeground: #FFFFFF; borderWidth: 0; arc: 12; hoverBackground: #245463");
      group.add(b);
      tabs.add(b);
      nav.add(b, "h 46!,w 165!");
      b.addActionListener(e -> showPage(i));
    }
    add(nav, BorderLayout.WEST);
    add(content);
    status.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
    add(status, BorderLayout.SOUTH);
    loading.setOpaque(true);
    loading.setBackground(new Color(0, 40, 55, 140));
    loading.setForeground(Color.WHITE);
    setGlassPane(loading);
  }

  public void busy(boolean flag) {
    loading.setVisible(flag);
  }

  public void page(int index, Component c) {
    content.add(c, "" + index);
  }

  public void showPage(int i) {
    tabs.get(i).setSelected(true);
    cards.show(content, "" + i);
  }

  public void error(Throwable e) {
    org.slf4j.LoggerFactory.getLogger(MainFrame.class).warn("Operación fallida", e);
    JOptionPane.showMessageDialog(
        this,
        new JTextArea(Objects.toString(e.getMessage(), t("no_se_pudo_completar_la_operacion"))),
        getTitle(),
        JOptionPane.WARNING_MESSAGE);
  }
}
