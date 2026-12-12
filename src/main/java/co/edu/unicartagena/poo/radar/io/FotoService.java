/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package co.edu.unicartagena.poo.radar.io;

import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.*;

/** Comprueba dimensiones antes de decodificar y crea copias JPEG sin metadatos. */
public record FotoService(Path dir) {
  public BufferedImage leer(Path p, int max) throws IOException {
    if (Files.size(p) > 10 * 1024 * 1024) throw new IOException("La imagen supera 10 MB.");
    try (var in = ImageIO.createImageInputStream(p.toFile())) {
      var lectores = ImageIO.getImageReaders(in);
      if (!lectores.hasNext()) throw new IOException("Seleccione JPEG o PNG.");
      var l = lectores.next();
      try {
        if (!java.util.Set.of("JPEG", "PNG")
            .contains(l.getFormatName().toUpperCase(java.util.Locale.ROOT)))
          throw new IOException("Formato no admitido.");
        l.setInput(in);
        int w = l.getWidth(0), h = l.getHeight(0);
        if (w > 8000 || h > 8000) throw new IOException("La imagen supera 8000 píxeles por lado.");
        double k = Math.min(1d, (double) max / Math.max(w, h));
        var img =
            new BufferedImage(
                Math.max(1, (int) Math.round(w * k)),
                Math.max(1, (int) Math.round(h * k)),
                BufferedImage.TYPE_INT_RGB);
        var g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(l.read(0), 0, 0, img.getWidth(), img.getHeight(), null);
        g.dispose();
        return img;
      } finally {
        l.dispose();
      }
    }
  }

  public String guardar(Path p) throws IOException {
    var img = leer(p, 1600);
    String nombre = UUID.randomUUID() + ".jpg";
    var w = ImageIO.getImageWritersByFormatName("jpeg").next();
    try (var out = ImageIO.createImageOutputStream(dir.resolve(nombre).toFile())) {
      var param = w.getDefaultWriteParam();
      param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
      param.setCompressionQuality(.85f);
      w.setOutput(out);
      w.write(null, new IIOImage(img, null, null), param);
    } finally {
      w.dispose();
    }
    return nombre;
  }

  public BufferedImage miniatura(String nombre) throws IOException {
    if (!nombre.matches("[0-9a-f-]{36}[.]jpg"))
      throw new IOException("Nombre de evidencia inválido");
    var p = dir.resolve("thumbs").resolve(nombre);
    if (!Files.isRegularFile(p)) ImageIO.write(leer(dir.resolve(nombre), 230), "jpg", p.toFile());
    return ImageIO.read(p.toFile());
  }
}
