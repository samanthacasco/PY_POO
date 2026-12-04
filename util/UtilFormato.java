package programada.util;

import java.util.Locale;

/**
 * Funciones reutilizables para presentar montos siempre con dos decimales.
 *
 * @author Samantha Casco Delgado
 */
public final class UtilFormato {

  private UtilFormato() {
  }

  /**
   * Da formato a un monto con separador de miles y dos decimales, sin símbolo de moneda.
   * Sirve para las columnas de las tablas. Ejemplo: 1212.5 se convierte en "1,212.50".
   *
   * @param monto cantidad de dinero que se desea mostrar
   * @return el monto como texto con dos decimales
   */
  public static String formatearNumero(double monto) {
    return String.format(Locale.US, "%,.2f", monto);
  }

  /**
   * Da formato a un monto en dólares. Ejemplo: 25 se convierte en "US$ 25.00".
   *
   * @param monto cantidad de dinero que se desea mostrar
   * @return el monto como texto con el símbolo US$ y dos decimales
   */
  public static String formatearMonto(double monto) {
    return "US$ " + formatearNumero(monto);
  }
}
