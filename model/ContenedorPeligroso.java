
package programada.model;
import java.time.LocalDate;
import programada.util.UtilFecha;
import programada.util.UtilFormato;
/**
 * Representa un contenedor que transporta carga peligrosa.
 */
public class ContenedorPeligroso extends Contenedor {

  private static int consecutivo = 1;

  private int claseImo;
  private String numeroOnu;

  /**
   * Crea un contenedor de carga peligrosa.
   * @param numeroContenedor número internacional del contenedor
   * @param tamanoPies tamaño en pies
   * @param pesoBrutoKg peso bruto en kilogramos
   * @param naviera nombre de la naviera
   * @param descripcionMercancia descripción de la mercancía
   * @param fechaIngreso fecha de ingreso a la terminal
   * @param claseImo clase de riesgo IMO
   * @param numeroOnu número de identificación de la sustancia
   */
  public ContenedorPeligroso(String numeroContenedor, int tamanoPies,
      double pesoBrutoKg, String naviera, String descripcionMercancia,
      LocalDate fechaIngreso, int claseImo, String numeroOnu) {
    super(numeroContenedor, tamanoPies, pesoBrutoKg, naviera,
        descripcionMercancia, fechaIngreso);
    this.claseImo = claseImo;
    this.numeroOnu = numeroOnu;
  }

  /**
   * Devuelve el tipo de contenedor.
   * @return tipo de contenedor
   */
  @Override
  protected String obtenerTipo() {
    return "Contenedor de carga peligrosa";
  }

  /**
   * Genera el código del contenedor peligroso.
   * @return código generado
   */
  @Override
  protected String generarCodigo() {
    return "PEL-" + consecutivo++;
  }

  /**
   * Calcula el cobro diario del contenedor peligroso.
   * @param dia día de permanencia
   * @param almacenaje monto de almacenaje del día
   * @return almacenaje más el recargo del 50 %
   */
  @Override
  protected double calcularCobroDiario(int dia, double almacenaje) {
    return almacenaje * 1.5;
  }

  /**
   * Devuelve el encabezado de la tabla de cobro.
   * @return encabezado de la tabla
   */
  @Override
  protected String obtenerEncabezadoTabla() {
    return "Día | Fecha | Tramo | Almacenaje | Recargo | Total del día | Acumulado";
  }

  /**
   * Genera una fila de la tabla de cobro.
   * @param dia día de permanencia
   * @param fecha fecha correspondiente al día
   * @param tramo tramo de cobro
   * @param almacenaje monto de almacenaje
   * @param acumulado monto acumulado
   * @return fila de la tabla
   */
  @Override
  protected String generarFilaTabla(int dia, LocalDate fecha,
      String tramo, double almacenaje, double acumulado) {
    double recargo = almacenaje * 0.5;
    double totalDia = almacenaje + recargo;

    return dia + " | " + UtilFecha.formatear(fecha)
        + " | " + tramo
        + " | " + UtilFormato.formatearMonto(almacenaje)
        + " | " + UtilFormato.formatearMonto(recargo)
        + " | " + UtilFormato.formatearMonto(totalDia)
        + " | " + UtilFormato.formatearMonto(acumulado);
  }

  /**
   * Devuelve los datos específicos del contenedor peligroso.
   * @return clase IMO y número ONU
   */
  @Override
  protected String obtenerDatosEspecificos() {
    return "Clase IMO: " + claseImo
        + "\nNúmero ONU: " + numeroOnu;
  }

  /**
   * Valida la regla adicional de despacho para carga peligrosa.
   * @return mensaje de error si no existe una inspección física conforme
   */
  @Override
  protected String validarReglaEspecificaDespacho() {
    if (!tieneInspeccionFisicaConforme()) {
      return "5. El contenedor peligroso debe tener al menos una inspección "
          + "física con resultado conforme.\n";
    }

    return "";
  }
}
