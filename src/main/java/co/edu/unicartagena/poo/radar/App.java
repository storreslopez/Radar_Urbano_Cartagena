/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;

import static co.edu.unicartagena.poo.radar.ui.Textos.t;

import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.io.*;
import co.edu.unicartagena.poo.radar.repository.sqlite.*;
import co.edu.unicartagena.poo.radar.service.*;
import co.edu.unicartagena.poo.radar.task.*;
import co.edu.unicartagena.poo.radar.ui.*;
import co.edu.unicartagena.poo.radar.ui.theme.*;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import javax.swing.*;

/** Raíz de composición de Radar Urbano Cartagena. */
public final class App {

  private App() {}

  public static void main(String[] args) throws Exception {

    Path home =
        Path.of(
            System.getProperty(
                "ruc.home", System.getProperty("user.home") + "/.radar-urbano-cartagena"));
    System.setProperty("ruc.home", home.toAbsolutePath().toString());

    Thread.setDefaultUncaughtExceptionHandler(
        (t, e) -> {
          org.slf4j.LoggerFactory.getLogger(App.class).error("Error inesperado", e);
          if (Boolean.getBoolean("ruc.smoke")) System.exit(2);
          SwingUtilities.invokeLater(
              () ->
                  JOptionPane.showMessageDialog(
                      null, t("se_produjo_un_error_consulte_el_registro_")));
        });

    var cfg = new AppConfig(home);
    if (Boolean.getBoolean("ruc.smoke")) cfg.set("mapaEnLinea", false);

    var tipos = new TipoIncidenciaRegistry();
    for (var proveedor : java.util.ServiceLoader.load(ProveedorTipo.class)) {
      var tipo = proveedor.definir();
      tipos.registrar(tipo);
      if (cfg.get(tipo.clave()).isBlank()) cfg.set(tipo.clave(), 30);
    }
    var db = new ConnectionProvider(cfg.home.resolve("data/radar.db"));
    boolean nueva = !Files.exists(db.archivo());
    new MigrationRunner(db).iniciar();
    var repo = new SqliteIncidenteRepository(db, tipos);
    var service = new IncidenteService(repo, tipos, cfg, java.time.Clock.systemUTC());
    if (nueva) {
      new Demo(service).generar();
      DemoFotos.crear(service);
    } else service.recalcular();
    SwingUtilities.invokeLater(
        () -> {
          var theme = new ThemeManager();
          theme.apply(Boolean.parseBoolean(cfg.get("oscuro")), cfg.num("escala"), false);

          var frame =
              new MainFrame(
                  () ->
                      theme.apply(
                          !Boolean.parseBoolean(cfg.get("oscuro")), cfg.num("escala"), true));

          var tasks = new SwingTaskRunner(frame::error, frame::busy);
          var cartografia = new SwingTaskRunner(frame::error, ocupado -> {});

          theme.listen(
              e -> {
                cfg.set("oscuro", e.getNewValue());
                tasks.run(
                    () -> {
                      cfg.save();
                      return true;
                    },
                    ok -> {});
              });

          var tiles = new Teselas(cfg);
          var mapa = new co.edu.unicartagena.poo.radar.ui.mapa.MapaAdapter(cfg, tiles, cartografia);
          var desktop =
              new Escritorio(
                  frame,
                  service,
                  tasks,
                  mapa,
                  new FotoService(cfg.home.resolve("data/fotos")),
                  () ->
                      new co.edu.unicartagena.poo.radar.ui.mapa.MapaAdapter(
                          cfg, tiles, cartografia),
                  new Ubicaciones(tasks, cfg),
                  new co.edu.unicartagena.poo.radar.location.Geocodificador(),
                  tiles);
          frame.page(
              3,
              new Archivos(
                  desktop,
                  new Intercambio(service),
                  new RespaldoService(db, cfg.home.resolve("backups"))));
          frame.page(4, new Configuracion(desktop, tiles, theme));
          frame.help.addActionListener(
              x -> {
                int opcion =
                    JOptionPane.showOptionDialog(
                        frame,
                        new Object[] {
                          frame.getTitle() + " 1.0.0",
                          t("santiago_torres_estiben_yesid_y_jeishler_yepe"),
                          t("universidad_de_cartagena_poo_2026_2"),
                          t("los_datos_de_demostracion_son_ficticios_"),
                          t("n_registra_ctrl_s_guarda_ctrl_f_busca_ctrl_e_"),
                          t("flatlaf_apache_2_0_sqlite_jdbc_apache_2_0_jxm"),
                          t("_colaboradores_de_openstreetmap")
                        },
                        t("acerca_de"),
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        new Object[] {t("cerrar_acerca"), t("abrir_guia_web")},
                        t("cerrar_acerca"));
                if (opcion == 1) abrirGuia(frame, tasks);
              });
          theme.listen(x -> desktop.cargar());
          frame.showPage(0);
          frame.setVisible(true);

          if (Boolean.getBoolean("ruc.smoke"))
            new Timer(2000, e -> System.exit(frame.isShowing() ? 0 : 1)).start();
        });
  }

  /** Abre la guía solo a petición del usuario y ofrece la URL si falta un navegador. */
  private static void abrirGuia(MainFrame frame, TaskRunner tasks) {
    String url = t("guia_url");
    tasks.run(
        () -> {
          try {
            Desktop.getDesktop().browse(URI.create(url));
            return true;
          } catch (IOException | UnsupportedOperationException | SecurityException ex) {
            return false;
          }
        },
        abierto -> {
          if (!abierto) JOptionPane.showInputDialog(frame, t("guia_copiar"), url);
        });
  }
}
