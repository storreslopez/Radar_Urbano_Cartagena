/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import java.util.*;import java.time.*;import co.edu.unicartagena.poo.radar.domain.model.*;import co.edu.unicartagena.poo.radar.domain.rules.*;import co.edu.unicartagena.poo.radar.geo.*;import co.edu.unicartagena.poo.radar.repository.*;import co.edu.unicartagena.poo.radar.io.AppConfig;import co.edu.unicartagena.poo.radar.domain.exception.*;import co.edu.unicartagena.poo.radar.service.*;import co.edu.unicartagena.poo.radar.task.*;import co.edu.unicartagena.poo.radar.ui.*;import co.edu.unicartagena.poo.radar.ui.mapa.*;import co.edu.unicartagena.poo.radar.io.*;import javax.swing.*;import java.awt.*;import java.awt.event.*;import java.util.List;import java.util.function.*;import net.miginfocom.swing.MigLayout;import java.nio.file.*;import static co.edu.unicartagena.poo.radar.ui.Controles.*;
/** Espacio de trabajo compartido por mapa y consultas. */
public final class Escritorio{
final MainFrame f;final IncidenteService s;final TaskRunner tasks;final MapaPort mapa;final MapaPresenter presenter;
List<Incidente> items=List.of();final JPanel panel=new JPanel(new BorderLayout()),lateral=new JPanel(new BorderLayout());
final JLabel aviso=etiqueta("");final JComboBox<String> tipo=new JComboBox<>(),estado=new JComboBox<>(),prioridad=new JComboBox<>();
public Escritorio(MainFrame f,IncidenteService s,TaskRunner tasks,MapaPort mapa){
this.f=f;this.s=s;this.tasks=tasks;this.mapa=mapa;presenter=new MapaPresenter(mapa,tasks,s.repo());mapa.estado(f.status::setText);
var bar=new JPanel(new MigLayout("insets 12 16, gap 10","[]push[][][]"));
bar.add(titulo(t("mapa_de_incidentes")));bar.add(boton("−",()->mapa.zoom(-1)));bar.add(boton("+",()->mapa.zoom(1)));bar.add(boton(t("ajustar"),()->mapa.ajustarA(items)));
tipo.addItem(t("todos_los_tipos"));s.tipos().claves().forEach(k->tipo.addItem(nombre(k)));estado.addItem(t("visibles"));for(var e:EstadoIncidente.values())estado.addItem(e.toString());prioridad.addItem(t("prioridad"));for(var e:NivelPrioridad.values())prioridad.addItem(e.name());
bar.add(tipo,"newline,split 3");bar.add(estado);bar.add(prioridad);bar.add(aviso,"span 3,right");
for(var c:List.of(tipo,estado,prioridad))c.addActionListener(e->filtrar());
panel.add(bar,BorderLayout.NORTH);panel.add((Component)mapa);panel.add(lateral,BorderLayout.EAST);
var ley=new JPanel(new FlowLayout(0,18,10));for(String text:new String[]{t("_basurero"),t("_inundacion"),t("_dano_vial")}){var l=etiqueta(text);l.setForeground(new Color(com.formdev.flatlaf.FlatLaf.isLafDark()?0xbcdfe6:text.startsWith("■")?0x815708:text.startsWith("●")?0x1565c0:0xb23a48));ley.add(l);}panel.add(ley,BorderLayout.SOUTH);
f.page(0,panel);f.search.addActionListener(e->filtrar());mapa.alSeleccionar(this::detalle);tecla(panel,"F5",this::cargar);tecla(panel,"control F",()->f.search.requestFocusInWindow());cargar();}
void cargar(){presenter.cargar(data->{items=data;filtrar();});}
void filtrar(){String q=f.search.getText().toLowerCase(Locale.ROOT).strip();var data=items.stream().filter(i->(tipo.getSelectedIndex()==0||nombre(i.tipo()).equals(tipo.getSelectedItem()))&&(estado.getSelectedIndex()==0?i.d().estado()!=EstadoIncidente.DESCARTADO:i.d().estado().toString().equals(estado.getSelectedItem()))&&(prioridad.getSelectedIndex()==0||i.d().nivel().name().equals(prioridad.getSelectedItem()))&&(i.d().titulo()+" "+i.d().barrio()+" "+i.d().referencia()).toLowerCase(Locale.ROOT).contains(q)).toList();mapa.setMarcadores(data);aviso.setText(data.isEmpty()?t("sin_resultados"):data.stream().anyMatch(i->i.d().demo())?t("datos_de_demostracion"):"");}
void detalle(Incidente i){f.status.setText(i.d().titulo()+"   "+i.d().nivel());}
}
