/*
 * Proyecto final de Programación Orientada a Objetos, periodo 2026-2
 * Universidad de Cartagena, Programa de Ingeniería de Sistemas
 * Autores: Santiago Torres, Estiben Yesid, Jeishler Yepes
 */
package ejemplo;
import co.edu.unicartagena.poo.radar.domain.model.*;
import co.edu.unicartagena.poo.radar.domain.rules.*;
import co.edu.unicartagena.poo.radar.domain.rules.TipoIncidenciaRegistry.*;
import java.util.*;

/** Ejemplo opcional para la sustentación. No forma parte de los tres tipos de producción. */
public final class ProveedorAlumbrado implements ProveedorTipo {
  /** Casos de luminarias dañadas. */
  public static final class Alumbrado extends Incidente.Extension {
    public Alumbrado(Datos d, Map<String,String> m) { super("ALUMBRADO",d,m); }
    public Incidente con(Datos d) { return new Alumbrado(d,detalle()); }
  }

  public Tipo definir() {
    return new Tipo("ALUMBRADO",Alumbrado::new,i->i.si("zona_oscura"),
        List.of(new Campo("luminarias",500),new Campo("zona_oscura",0)));
  }
}
