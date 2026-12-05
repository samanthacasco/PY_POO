package programada.model;

/**
 * Resultados posibles de una inspección.
 *
 * @author Bryan
 */
public enum ResultadoInspeccion {

  /** La carga cumple con lo declarado. */
  CONFORME("Conforme"),

  /** La carga no cumple con lo declarado. */
  NO_CONFORME("No conforme");

  private final String texto;

  ResultadoInspeccion(String texto) {
    this.texto = texto;
  }

  /**
   * Devuelve el nombre del resultado para mostrarlo a la persona usuaria.
   *
   * @return nombre del resultado, por ejemplo "No conforme"
   */
  public String getTexto() {
    return texto;
  }
}
