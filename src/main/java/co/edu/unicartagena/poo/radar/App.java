/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;

import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import javax.swing.*;import co.edu.unicartagena.poo.radar.service.*;import co.edu.unicartagena.poo.radar.repository.sqlite.*;import co.edu.unicartagena.poo.radar.domain.rules.*;import java.nio.file.*;import co.edu.unicartagena.poo.radar.ui.*;import co.edu.unicartagena.poo.radar.ui.theme.*;import co.edu.unicartagena.poo.radar.task.*;import co.edu.unicartagena.poo.radar.io.*;
/** Raíz de composición de Radar Urbano Cartagena. */
public final class App{
private App(){}
public static void main(String[] args)throws Exception{
Path home=Path.of(System.getProperty("ruc.home",System.getProperty("user.home")+"/.radar-urbano-cartagena"));System.setProperty("ruc.home",home.toAbsolutePath().toString());
Thread.setDefaultUncaughtExceptionHandler((t,e)->{org.slf4j.LoggerFactory.getLogger(App.class).error("Error inesperado",e);if(Boolean.getBoolean("ruc.smoke"))System.exit(2);SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,t("se_produjo_un_error_consulte_el_registro_")));});
var cfg=new AppConfig(home);
var tipos=new TipoIncidenciaRegistry();var db=new ConnectionProvider(cfg.home.resolve("data/radar.db"));boolean nueva=!Files.exists(db.archivo());new MigrationRunner(db).iniciar();var repo=new SqliteIncidenteRepository(db,tipos);var service=new IncidenteService(repo,tipos,cfg,java.time.Clock.systemUTC());if(nueva)new Demo(service).generar();
SwingUtilities.invokeLater(()->{
var theme=new ThemeManager();theme.apply(Boolean.parseBoolean(cfg.get("oscuro")),cfg.num("escala"),false);
var frame=new MainFrame(()->theme.apply(!Boolean.parseBoolean(cfg.get("oscuro")),cfg.num("escala"),true));
var tasks=new SwingTaskRunner(frame::error,frame::busy);
theme.listen(e->{cfg.set("oscuro",e.getNewValue());tasks.run(()->{cfg.save();return true;},ok->{});});
var tiles=new Teselas(cfg);var mapa=new co.edu.unicartagena.poo.radar.ui.mapa.MapaAdapter(cfg,tiles,tasks);var desktop=new Escritorio(frame,service,tasks,mapa,new FotoService(cfg.home.resolve("data/fotos")),()->new co.edu.unicartagena.poo.radar.ui.mapa.MapaAdapter(cfg,tiles,tasks),new Ubicaciones(tasks,cfg),new co.edu.unicartagena.poo.radar.location.Geocodificador(),tiles);frame.page(3,new Archivos(desktop,new Intercambio(service),new RespaldoService(db,cfg.home.resolve("backups"))));frame.showPage(0);frame.setVisible(true);
if(Boolean.getBoolean("ruc.smoke"))new Timer(2000,e->System.exit(frame.isShowing()?0:1)).start();
});}}
