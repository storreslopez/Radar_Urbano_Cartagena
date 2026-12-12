/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.ui;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import static co.edu.unicartagena.poo.radar.ui.Textos.t;
import java.util.*;import java.time.*;import co.edu.unicartagena.poo.radar.domain.model.*;import co.edu.unicartagena.poo.radar.domain.rules.*;import co.edu.unicartagena.poo.radar.geo.*;import co.edu.unicartagena.poo.radar.repository.*;import co.edu.unicartagena.poo.radar.io.AppConfig;import co.edu.unicartagena.poo.radar.domain.exception.*;import co.edu.unicartagena.poo.radar.service.*;import co.edu.unicartagena.poo.radar.task.*;import co.edu.unicartagena.poo.radar.ui.*;import co.edu.unicartagena.poo.radar.ui.mapa.*;import co.edu.unicartagena.poo.radar.io.*;import javax.swing.*;import java.awt.*;import java.awt.event.*;import java.util.List;import java.util.function.*;import net.miginfocom.swing.MigLayout;import java.nio.file.*;import static co.edu.unicartagena.poo.radar.ui.Controles.*;
/** Espacio de trabajo compartido por mapa y consultas. */
public final class Escritorio{
final Ubicaciones ubicaciones;final FotoService fotos;final Supplier<MapaPort> mini;final MainFrame f;final IncidenteService s;final TaskRunner tasks;final MapaPort mapa;final MapaPresenter presenter;
List<Incidente> items=List.of();final JPanel panel=new JPanel(new BorderLayout()),lateral=new JPanel(new BorderLayout());
final JLabel aviso=etiqueta("");final JComboBox<String> tipo=new JComboBox<>(),estado=new JComboBox<>(),prioridad=new JComboBox<>();
public Escritorio(MainFrame f,IncidenteService s,TaskRunner tasks,MapaPort mapa,FotoService fotos,Supplier<MapaPort> mini,Ubicaciones ubicaciones,co.edu.unicartagena.poo.radar.location.Geocodificador geo,Teselas tiles){this.ubicaciones=ubicaciones;f.locate.addActionListener(e->ubicaciones.elegir(f.locate,p->{if(!s.ciudad().contiene(p.coord())&&!confirma(f,t("_usar_el_punto_fuera_de_cartagena_")))return;f.showPage(0);mapa.centrarEn(p.coord());mapa.marcar(p.coord());f.status.setText(p.toString());tasks.run(s.repo()::barrios,b->{var form=new Formulario(this,null,p.coord(),mini.get(),b);form.usar(p.coord(),p.fuente(),p.metros());form.setVisible(true);});}));this.fotos=fotos;this.mini=mini;
this.f=f;this.s=s;this.tasks=tasks;this.mapa=mapa;presenter=new MapaPresenter(mapa,tasks,s.repo());mapa.estado(f.status::setText);
var bar=new JPanel(new MigLayout("insets 12 16, gap 10","[]push[][][]"));
bar.add(principal(t("_registrar_incidente"),()->mapa.setModoRegistro(true)),"split 2");bar.add(titulo(t("mapa_de_incidentes")));bar.add(boton("−",()->mapa.zoom(-1)));bar.add(boton("+",()->mapa.zoom(1)));bar.add(boton(t("ajustar"),()->mapa.ajustarA(items)));
tipo.addItem(t("todos_los_tipos"));s.tipos().claves().forEach(k->tipo.addItem(nombre(k)));estado.addItem(t("visibles"));for(var e:EstadoIncidente.values())estado.addItem(e.toString());prioridad.addItem(t("prioridad"));for(var e:NivelPrioridad.values())prioridad.addItem(e.name());
bar.add(tipo,"newline,split 3");bar.add(estado);bar.add(prioridad);bar.add(aviso,"span 3,right");
for(var c:List.of(tipo,estado,prioridad))c.addActionListener(e->filtrar());
panel.add(bar,BorderLayout.NORTH);panel.add((Component)mapa);panel.add(lateral,BorderLayout.EAST);
var ley=new JPanel(new FlowLayout(0,18,10));for(String text:new String[]{t("_basurero"),t("_inundacion"),t("_dano_vial")}){var l=etiqueta(text);l.setForeground(new Color(com.formdev.flatlaf.FlatLaf.isLafDark()?0xbcdfe6:text.startsWith("■")?0x815708:text.startsWith("●")?0x1565c0:0xb23a48));ley.add(l);}panel.add(ley,BorderLayout.SOUTH);
mapa.alColocarPunto(c->editar(null,c));tecla(panel,"N",()->mapa.setModoRegistro(true));f.page(0,panel);f.search.addActionListener(e->{filtrar();String q=f.search.getText().strip();if(!q.isEmpty()&&Boolean.parseBoolean(s.cfg().get("geocodificar"))&&items.stream().noneMatch(i->i.d().barrio().equalsIgnoreCase(q)))tasks.run(()->geo.buscar(q,s.cfg(),tiles),c->{mapa.centrarEn(c);mapa.marcar(c);});else items.stream().filter(i->i.d().barrio().equalsIgnoreCase(q)).findFirst().ifPresent(i->mapa.centrarEn(i.d().coord()));});mapa.alSeleccionar(this::detalle);tecla(panel,"F5",this::cargar);tecla(panel,"control F",()->f.search.requestFocusInWindow());cargar();}
void cargar(){presenter.cargar(data->{items=data;filtrar();});}
void filtrar(){String q=f.search.getText().toLowerCase(Locale.ROOT).strip();var data=items.stream().filter(i->(tipo.getSelectedIndex()==0||nombre(i.tipo()).equals(tipo.getSelectedItem()))&&(estado.getSelectedIndex()==0?i.d().estado()!=EstadoIncidente.DESCARTADO:i.d().estado().toString().equals(estado.getSelectedItem()))&&(prioridad.getSelectedIndex()==0||i.d().nivel().name().equals(prioridad.getSelectedItem()))&&(i.d().titulo()+" "+i.d().barrio()+" "+i.d().referencia()).toLowerCase(Locale.ROOT).contains(q)).toList();mapa.setMarcadores(data);aviso.setText(data.isEmpty()?t("sin_resultados"):data.stream().anyMatch(i->i.d().demo())?t("datos_de_demostracion"):"");}
void editar(Incidente i,Coordenada c){tasks.run(s.repo()::barrios,b->new Formulario(this,i,c,mini.get(),b).setVisible(true));}

void detalle(Incidente i){var d=i.d();mapa.seleccionar(d.id());lateral.removeAll();var body=new JPanel(new MigLayout("wrap 1,fillx,insets 16,gap 10","[255!,fill]"));
body.add(boton(t("cerrar_detalle"),()->{lateral.removeAll();panel.revalidate();panel.repaint();}));body.add(titulo(nombre(i.tipo())));var name=new JTextArea(d.titulo(),2,14);name.setLineWrap(true);name.setWrapStyleWord(true);name.setEditable(false);body.add(name);body.add(etiqueta(d.estado()+"   ·   "+d.nivel()+" "+d.prioridad()));body.add(etiqueta(d.coord()));body.add(etiqueta(d.barrio()));body.add(boton(t("editar"),()->editar(i,d.coord())));if(!d.estado().siguientes().isEmpty())body.add(principal(t("cambiar_estado"),()->cambiar(List.of(i))));lateral.add(new JScrollPane(body));panel.revalidate();panel.repaint();}
void cambiar(List<Incidente> reports){var d=reports.getFirst().d();var destinos=new ArrayList<>(d.estado().siguientes());for(var i:reports)destinos.retainAll(i.d().estado().siguientes());if(destinos.isEmpty()){JOptionPane.showMessageDialog(f,t("no_hay_cambios_permitidos_en_comun_"));return;}
tasks.run(s.repo()::areas,areas->{var destino=new JComboBox<>(destinos.toArray(EstadoIncidente[]::new));var area=new JComboBox<String>();area.addItem("");areas.forEach(area::addItem);area.setSelectedItem(d.area());var nota=new JTextField(25);
if(JOptionPane.showConfirmDialog(f,new Object[]{t("nuevo_estado"),destino,t("area_responsable"),area,t("motivo_o_nota"),nota},t("cambiar_estado"),JOptionPane.OK_CANCEL_OPTION)!=0)return;
var fin=(EstadoIncidente)destino.getSelectedItem();String texto=nota.getText(),asignada=(String)area.getSelectedItem();tasks.run(()->s.repo().transaccion(()->{for(var i:reports)s.cambiar(i.d().id(),fin,texto,asignada);return s.repo().findById(d.id()).orElseThrow();}),x->{cargar();detalle(x);});});}
}
