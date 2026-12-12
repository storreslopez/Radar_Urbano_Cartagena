/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import co.edu.unicartagena.poo.radar.domain.exception.*;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.geo.*;
import co.edu.unicartagena.poo.radar.repository.*;
import co.edu.unicartagena.poo.radar.service.*;
import com.fasterxml.jackson.databind.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.commons.csv.*;

/** Tarjetas sintéticas de ejemplo, sin fotografías de terceros. */
public final class DemoFotos {
  private DemoFotos() {}

  public static void crear(IncidenteService s) throws IOException {
    for (var i : s.repo().findAll()) {
      var d = i.d();
      if (!d.demo() || d.id() % 3 != 0) continue;
      String archivo = d.uuid() + ".jpg";
      var imagen = new BufferedImage(720, 400, BufferedImage.TYPE_INT_RGB);
      var g = imagen.createGraphics();
      g.setColor(new Color(0x103744));
      g.fillRect(0, 0, 720, 400);
      g.setColor(new Color(0x87e5dd));
      g.setFont(new Font("SansSerif", 1, 30));
      g.drawString("SIMULACIÓN   /   " + d.id(), 44, 75);
      g.setColor(Color.WHITE);
      g.setFont(new Font("SansSerif", 1, 48));
      g.drawString(i.tipo().replace('_', ' '), 44, 195);
      g.setFont(new Font("SansSerif", 0, 32));
      g.drawString(d.barrio(), 44, 260);
      g.drawString(d.coord().toString(), 44, 340);
      g.dispose();
      ImageIO.write(imagen, "jpg", s.cfg().home.resolve("data/fotos/" + archivo).toFile());
      s.repo()
          .save(
              i.con(
                  new Datos(
                      d.id(),
                      d.uuid(),
                      d.titulo(),
                      d.descripcion(),
                      d.coord(),
                      d.precision(),
                      d.fuente(),
                      d.barrio(),
                      d.referencia(),
                      d.severidad(),
                      d.estado(),
                      d.area(),
                      d.prioridad(),
                      archivo,
                      d.creado(),
                      d.actualizado(),
                      d.resuelto(),
                      true,
                      d.origen())),
              null);
    }
  }
}
