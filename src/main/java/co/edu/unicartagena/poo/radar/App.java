/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import javax.swing.*;import java.nio.file.*;import co.edu.unicartagena.poo.radar.ui.*;import co.edu.unicartagena.poo.radar.ui.theme.*;import co.edu.unicartagena.poo.radar.task.*;import co.edu.unicartagena.poo.radar.io.*;
/** Raíz de composición de Radar Urbano Cartagena. */
public final class App{
private App(){}
public static void main(String[] args)throws Exception{
Path home=Path.of(System.getProperty("ruc.home",System.getProperty("user.home")+"/.radar-urbano-cartagena"));System.setProperty("ruc.home",home.toAbsolutePath().toString());
Thread.setDefaultUncaughtExceptionHandler((t,e)->{org.slf4j.LoggerFactory.getLogger(App.class).error("Error inesperado",e);if(Boolean.getBoolean("ruc.smoke"))System.exit(2);SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,t("se_produjo_un_error_consulte_el_registro_")));});
var cfg=new AppConfig(home);
SwingUtilities.invokeLater(()->{
var theme=new ThemeManager();theme.apply(Boolean.parseBoolean(cfg.get("oscuro")),cfg.num("escala"),false);
var frame=new MainFrame(()->theme.apply(!Boolean.parseBoolean(cfg.get("oscuro")),cfg.num("escala"),true));
var tasks=new SwingTaskRunner(frame::error,frame::busy);
theme.listen(e->{cfg.set("oscuro",e.getNewValue());tasks.run(()->{cfg.save();return true;},ok->{});});
frame.showPage(0);frame.setVisible(true);
if(Boolean.getBoolean("ruc.smoke"))new Timer(2000,e->System.exit(frame.isShowing()?0:1)).start();
});}}
