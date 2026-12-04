package programada.model;

/**
 * Excepción que lanza la capa de modelo cuando no se cumple una regla del negocio,
 * por ejemplo un consignatario repetido o un contenedor que no existe.
 *
 * <p>El mensaje ya viene redactado para que cualquier vista (CLI o GUI) solo tenga que
 * mostrarlo con getMessage(), sin usar System.out dentro del modelo.
 *
 * @author Samantha Casco Delgado
 */
public class ReglaNegocioException extends Exception {

  /**
   * Crea la excepción con el mensaje que verá la persona usuaria.
   *
   * @param mensaje explicación clara de la regla que no se cumplió
   */
  public ReglaNegocioException(String mensaje) {
    super(mensaje);
  }
}
