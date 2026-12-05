package programada.model;

/**
 * Tipos de inspección que se le pueden realizar a un contenedor.
 *
 * <p>Cada tipo conoce su propio costo, por eso agregar un tipo nuevo solo requiere
 * agregar un valor a este enum.
 *
 * @author Bryan
 */
public enum TipoInspeccion {

  /** Revisión de los documentos de la carga. */
  DOCUMENTAL("Documental", 25.00),

  /** Apertura y revisión física de la mercancía. */
  FISICA("Física", 120.00),

  /** Revisión del contenedor con escáner, sin abrirlo. */
  ESCANER("Con escáner", 60.00);

  private final String texto;
  private final double costo;

  TipoInspeccion(String texto, double costo) {
    this.texto = texto;
    this.costo = costo;
  }

  /**
   * Devuelve el costo de este tipo de inspección.
   *
   * @return costo de la inspección
   */
  public double getCosto() {
    return costo;
  }

  /**
   * Devuelve el nombre del tipo de inspección para mostrarlo a la persona usuaria.
   *
   * @return nombre del tipo de inspección, por ejemplo "Física"
   */
  public String getTexto() {
    return texto;
  }
}
