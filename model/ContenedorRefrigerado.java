package programada.model;
import java.time.LocalDate;
import programada.util.UtilFecha;
import programada.util.UtilFormato;
/**
 * Representa un contenedor que transporta mercancía refrigerada.
 */
public class ContenedorRefrigerado extends Contenedor {

  private static int consecutivo = 1;

  private double temperaturaConsigna;

  /**
   * Crea un contenedor refrigerado.
   * @param numeroContenedor número internacional del contenedor
   * @param tamanoPies tamaño en pies
   * @param pesoBrutoKg peso bruto en kilogramos
   * @param naviera nombre de la naviera
   * @param descripcionMercancia descripción de la mercancía
   * @param fechaIngreso fecha de ingreso a la terminal
   * @param temperaturaConsigna temperatura que debe mantener el contenedor
   */
  public ContenedorRefrigerado(String numeroContenedor, int tamanoPies,
      double pesoBrutoKg, String naviera, String descripcionMercancia,
      LocalDate fechaIngreso, double temperaturaConsigna) {
    super(numeroContenedor, tamanoPies, pesoBrutoKg, naviera,
        descripcionMercancia, fechaIngreso);
    this.temperaturaConsigna = temperaturaConsigna;
  }

  /**
   * Devuelve el tipo de contenedor.
   * @return tipo de contenedor
   */
  @Override
  protected String obtenerTipo() {
    return "Contenedor refrigerado";
  }

  /**
   * Genera el código del contenedor refrigerado.
   * @return código generado
   */
  @Override
  protected String generarCodigo() {
    return "REF-" + consecutivo++;
  }

  /**
   * Calcula el cobro diario del contenedor refrigerado.
   * @param dia día de permanencia
   * @param almacenaje monto de almacenaje del día
   * @return almacenaje más el costo de energía
   */
  @Override
  protected double calcularCobroDiario(int dia, double almacenaje) {
    return almacenaje + 40.00;
  }

  /**
   * Devuelve el encabezado de la tabla de cobro.
   * @return encabezado de la tabla
   */
  @Override
  protected String obtenerEncabezadoTabla() {
    return "Día | Fecha | Tramo | Almacenaje | Energía | Total del día | Acumulado";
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
    double energia = 40.00;
    double totalDia = almacenaje + energia;

    return dia + " | " + UtilFecha.formatear(fecha)
        + " | " + tramo
        + " | " + UtilFormato.formatearMonto(almacenaje)
        + " | " + UtilFormato.formatearMonto(energia)
        + " | " + UtilFormato.formatearMonto(totalDia)
        + " | " + UtilFormato.formatearMonto(acumulado);
  }

  /**
   * Devuelve los datos específicos del contenedor refrigerado.
   * @return temperatura de consigna
   */
  @Override
  protected String obtenerDatosEspecificos() {
    return "Temperatura de consigna: " + temperaturaConsigna + " °C";
  }
}
