/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.location;
import co.edu.unicartagena.poo.radar.domain.model.Coordenada;import java.util.*;import java.nio.file.*;import java.io.*;import java.net.http.*;import java.net.URI;import com.fasterxml.jackson.databind.ObjectMapper;
/** Consulta opcional iniciada por el operador. La estimación es aproximada. */
public record IpLocationProvider(String servicio) implements LocationProvider{
public List<Posicion> localizar()throws Exception{if(!servicio.startsWith("https://"))throw new IOException("Configure un proveedor HTTPS.");
var req=HttpRequest.newBuilder(URI.create(servicio)).timeout(java.time.Duration.ofSeconds(7)).build();var res=HttpClient.newHttpClient().send(req,HttpResponse.BodyHandlers.ofString());if(res.statusCode()!=200)throw new IOException("Servicio no disponible.");var o=new ObjectMapper().readTree(res.body());return List.of(new Posicion(new Coordenada(o.required("latitude").asDouble(Double.NaN),o.required("longitude").asDouble(Double.NaN)),"IP",null));}}
