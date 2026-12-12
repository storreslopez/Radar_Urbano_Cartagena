/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;
import co.edu.unicartagena.poo.radar.domain.model.Coordenada;import java.util.*;import java.nio.file.*;import java.io.*;import java.net.*;import java.net.http.*;import com.fasterxml.jackson.databind.ObjectMapper;import co.edu.unicartagena.poo.radar.io.*;
/** Búsqueda manual con memoria de resultados y límite de solicitudes. */
public final class Geocodificador{
private final Map<String,Coordenada> cache=new HashMap<>();private long siguiente;
public synchronized Coordenada buscar(String texto,AppConfig cfg,Teselas t)throws Exception{
if(cache.containsKey(texto))return cache.get(texto);String url=cfg.get("nominatim");if(!url.startsWith("https://")||cfg.get("contacto").isBlank())throw new IOException("Configure un contacto y un servicio HTTPS.");
if(System.currentTimeMillis()<siguiente)throw new IOException("Espere un segundo.");siguiente=System.currentTimeMillis()+1000;
var req=HttpRequest.newBuilder(URI.create(url+"?format=jsonv2&limit=1&viewbox="+String.join(",",cfg.get("oeste"),cfg.get("norte"),cfg.get("este"),cfg.get("sur"))+"&q="+URLEncoder.encode(texto+", Cartagena, Colombia",java.nio.charset.StandardCharsets.UTF_8))).timeout(java.time.Duration.ofSeconds(6)).header("User-Agent",t.agente()).build();
var r=HttpClient.newHttpClient().send(req,HttpResponse.BodyHandlers.ofString());var a=new ObjectMapper().readTree(r.body());if(!a.isArray()||a.isEmpty())throw new IOException("No se encontró la dirección.");var c=new Coordenada(Double.parseDouble(a.get(0).required("lat").asText()),Double.parseDouble(a.get(0).required("lon").asText()));cache.put(texto,c);return c;}}
