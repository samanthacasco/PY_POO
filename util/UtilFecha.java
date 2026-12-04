package programada.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;

/**
 * Funciones reutilizables para trabajar con fechas en el formato dd/MM/aaaa,
 * que es el único formato aceptado en toda la solución.
 *
 * @author Samantha Casco Delgado
 */
public final class UtilFecha {

  /** Formato de fecha que se le muestra a la persona usuaria. */
  public static final String FORMATO_VISIBLE = "dd/mm/aaaa";

  /**
   * Convertidor estricto: rechaza fechas que no existen, como 31/02/2026.
   * Se usa "uuuu" porque el modo estricto de Java lo necesita para el año.
   */
  private static final DateTimeFormatter CONVERTIDOR =
      DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

  private UtilFecha() {
  }

  /**
   * Convierte un texto con formato dd/MM/aaaa en una fecha.
   *
   * @param textoFecha texto escrito por la persona usuaria, por ejemplo "02/03/2026"
   * @return la fecha que representa el texto
   * @throws java.time.format.DateTimeParseException si el texto no es una fecha válida
   */
  public static LocalDate convertir(String textoFecha) {
    return LocalDate.parse(textoFecha.trim(), CONVERTIDOR);
  }

  /**
   * Convierte una fecha en texto con formato dd/MM/aaaa.
   *
   * @param fecha fecha que se desea mostrar
   * @return la fecha como texto, por ejemplo "02/03/2026"
   */
  public static String formatear(LocalDate fecha) {
    return fecha.format(CONVERTIDOR);
  }

  /**
   * Cuenta cuántos días hay desde una fecha inicial hasta una fecha final.
   * Por ejemplo, del 02/03/2026 al 16/03/2026 hay 14 días.
   *
   * @param fechaInicial fecha desde la que se cuenta
   * @param fechaFinal fecha hasta la que se cuenta
   * @return cantidad de días entre ambas fechas
   */
  public static long contarDiasEntre(LocalDate fechaInicial, LocalDate fechaFinal) {
    return ChronoUnit.DAYS.between(fechaInicial, fechaFinal);
  }
}
