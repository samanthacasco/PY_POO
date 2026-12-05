package programada.model;

import java.time.LocalDate;

/**
 * Representa cualquier cosa que se le cobra a un consignatario en su estado de cuenta.
 *
 * <p>La implementan Contenedor (almacenaje) e Inspeccion (costo de la inspección).
 * Gracias a esta interfaz, EstadoCuenta trata todos los cargos de la misma forma
 * y un tipo nuevo de cargo no obliga a modificarlo.
 *
 * @author Bryan
 */
public interface Cargo {

  /**
   * Indica si el cargo ya existe a la fecha de corte indicada.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return true si el cargo debe aparecer en el estado de cuenta
   */
  boolean generaCargoA(LocalDate fechaCorte);

  /**
   * Devuelve el texto que describe el cargo en el estado de cuenta.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return descripción del cargo
   */
  String obtenerDescripcion(LocalDate fechaCorte);

  /**
   * Calcula el monto del cargo a la fecha de corte.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return monto del cargo
   */
  double calcularMonto(LocalDate fechaCorte);
}
